package com.africinvest.erp.service.impl.ai.document;

import autovalue.shaded.org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import com.africinvest.erp.agentic.rag.IRagDocumentIndexService;
import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.domain.ai.chatbot.conversation.IdReferenceDTO;
import com.africinvest.erp.domain.document.AiStatus;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.document.AiDocumentDTO;
import com.africinvest.erp.exception.custom.AiDocumentProcessingException;
import com.africinvest.erp.exception.custom.AiServiceException;
import com.africinvest.erp.service.ai.client.IQuestAiClient;
import com.africinvest.erp.service.ai.docment.IAiDocumentService;
import com.africinvest.erp.service.document.IDocumentService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

@Slf4j
@Service
public class AiDocumentServiceImp implements IAiDocumentService {

  private final IDocumentService documentService;
  private final IQuestAiClient questAiClient;
  private final AiClientProperties aiClientProperties;
  private final IRagDocumentIndexService ragDocumentIndexService;

  public AiDocumentServiceImp(IDocumentService documentService,
                              IQuestAiClient questAiClient,
                              AiClientProperties aiClientProperties,
                              @org.springframework.beans.factory.annotation.Autowired(required = false)
                              IRagDocumentIndexService ragDocumentIndexService) {
    this.documentService = documentService;
    this.questAiClient = questAiClient;
    this.aiClientProperties = aiClientProperties;
    this.ragDocumentIndexService = ragDocumentIndexService;
  }

  private boolean useInternalRag() {
    return ragDocumentIndexService != null;
  }

  /**
   * Asynchronously uploads all non-staged documents into QuestAI.
   * <p>
   * Documents are processed in pages to avoid memory overload.
   */
  @Async
  @Override
  public void uploadAllDocumentsIntoQuestAi() {
    if (useInternalRag()) {
      ragDocumentIndexService.indexAllPublicDocuments();
      return;
    }
    int page = 0;
    Page<AiDocumentDTO> documentPage;

    do {
      documentPage = documentService.getDocumentsByStagingIsFalseAndPrivateIsFalse(PageRequest.of(page, 100));

      if (!documentPage.isEmpty()) {
        validateAndUploadIntoQuestAiByBatch(documentPage.getContent());
      }

      page++;
    } while (!documentPage.isLast());
  }

  @Override
  public void uploadSingleDocumentIntoQuestAi(Long id) {
    uploadDocumentIntoQuestAi(id);
  }

  @Override
  public List<String> validateAndUploadIntoQuestAi(List<Long> documentIds) {
    if (useInternalRag()) {
      return ragDocumentIndexService.ensureIndexed(documentIds);
    }
    Map<Long, String> idToReference = new HashMap<>();
    List<Long> documentIdsToUploadIntoQuestAi = new ArrayList<>();
    Set<String> referencesToTest = new HashSet<>();
    List<String> allReferences = new ArrayList<>();
    //  Get references for existing documents
    for (Long documentId : documentIds) {
      String reference = documentService.getDocumentReferenceById(documentId);
      if (reference != null && !reference.startsWith("file-")) {
        idToReference.put(documentId, reference);
        referencesToTest.add(reference);
      } else {
        documentIdsToUploadIntoQuestAi.add(documentId);
      }
    }
    if (!referencesToTest.isEmpty()) {
      //  Check which references already exist in QuestAI
      List<String> nonExistingReferences = questAiClient.getNonExistingDocumentsBatch(referencesToTest).block();
      //  Add documentIds whose references are missing in QuestAI
      for (Map.Entry<Long, String> entry : idToReference.entrySet()) {
        assert nonExistingReferences != null;
        if (nonExistingReferences.contains(entry.getValue())) {
          documentIdsToUploadIntoQuestAi.add(entry.getKey());
        } else {
          allReferences.add(entry.getValue());
        }
      }
    }
    //  Upload missing documents
    for (Long documentId : documentIdsToUploadIntoQuestAi) {
      try {
        String uploadedReference = uploadDocumentIntoQuestAi(documentId);
        allReferences.add(uploadedReference);
      } catch (Exception ignored) {
      }
    }
    return allReferences;
  }

  @Override
  public String uploadDocumentIntoQuestAi(Long documentId) {
    if (useInternalRag()) {
      try {
        ragDocumentIndexService.indexDocumentById(documentId);
        return documentService.getDocumentReferenceById(documentId);
      } catch (Exception e) {
        documentService.updateAiStatus(documentId, AiStatus.ERROR);
        throw new AiDocumentProcessingException("Failed to index document for internal RAG", e);
      }
    }

    String vectorStoreId = aiClientProperties.getQuestai().getVectorStoreId();
    Document document = documentService.getDocumentById(documentId);
    Resource resource = new ByteArrayResource(document.getData()) {
      @Override
      public String getFilename() {
        return document.getName();
      }
    };

    try {
      // Attempt to upload to QuestAI
      String documentReference = questAiClient.uploadAndAttachDocument(vectorStoreId, resource).block();
      return documentService.updateDocumentReferenceAndStatus(documentId, documentReference, AiStatus.SUCCESS).getDocumentReference();

    } catch (AiDocumentProcessingException e) {
      Document savedDocument = documentService.updateAiStatus(document.getId(), AiStatus.ERROR);
      log.info("Saved doc with status: {}", savedDocument.getAiStatus());
      Document refreshedDocument = documentService.getDocumentById(document.getId());
      log.info("Saved doc with status: {}", refreshedDocument.getAiStatus());
      log.error("QuestAi Failed To Process Document : ", e);
      throw new AiDocumentProcessingException("QuestAi Failed to process document");

    } catch (Exception e) {
      Document savedDocument = documentService.updateAiStatus(document.getId(), AiStatus.ERROR);
      log.info("Saved doc with status: {}", savedDocument.getAiStatus());
      Document refreshedDocument = documentService.getDocumentById(document.getId());
      log.info("Saved doc with status: {}", refreshedDocument.getAiStatus());
      throw new AiServiceException("QuestAi unavailable", e);
    }
  }


  /**
   * Validates documents and uploads the required ones to QuestAI in a single batch.
   *
   * @param documents list of documents to validate and upload
   */
  private void validateAndUploadIntoQuestAiByBatch(List<AiDocumentDTO> documents) {
      if (documents == null || documents.isEmpty()) {
          return;
      }

    if (useInternalRag()) {
      for (AiDocumentDTO document : documents) {
        try {
          if (document.getData() != null && document.getData().length > 0) {
            ragDocumentIndexService.indexDocumentById(document.getId());
          }
        } catch (Exception e) {
          log.warn("Failed to index document {} in batch: {}", document.getId(), e.getMessage());
          documentService.updateAiStatus(document.getId(), AiStatus.ERROR);
        }
      }
      return;
    }

    Set<Long> docsToUploadIds = getDocsToUploadIds(documents);

    // exclude documents has no data
    MultiValueMap<String, Resource> docsToUploadIdResourceMap = prepareResources(documents, docsToUploadIds);
      if (docsToUploadIdResourceMap.isEmpty()) {
          return;
      }

    List<IdReferenceDTO> uploadedIdRef = uploadBatchToQuestAi(aiClientProperties.getQuestai().getVectorStoreId(),
        docsToUploadIdResourceMap);

    updateReferenceAndStatus(docsToUploadIds, uploadedIdRef);
  }

  /**
   * Extracts existing valid QuestAI references from documents.
   *
   * @param documents list of documents
   * @return map of document ID to existing reference
   */
  private Map<Long, String> getExistingReferences(@MonotonicNonNull List<AiDocumentDTO> documents) {
    Map<Long, String> existingIdRefMap = new HashMap<>(documents.size());
    for (AiDocumentDTO doc : documents) {
      String ref = doc.getDocumentReference();
      if (ref != null && !ref.startsWith("file-")) {
        existingIdRefMap.put(doc.getId(), ref);
      }
    }
    return existingIdRefMap;
  }

  /**
   * Determines which documents need to be uploaded to QuestAI.
   * <p>
   * A document is uploaded if it has no reference or if its reference does not exist in QuestAI.
   *
   * @param documents documents to check
   * @return set of document IDs to upload
   */
  private Set<Long> getDocsToUploadIds(List<AiDocumentDTO> documents) {

    Set<Long> docsToUploadIds = new HashSet<>();
    Set<Long> successIds = new HashSet<>();
    Set<String> refsToCheck = new HashSet<>();

    // Single pass: classify documents
    for (AiDocumentDTO doc : documents) {
      String ref = doc.getDocumentReference();

      if (ref == null || ref.startsWith("file-")) {
        docsToUploadIds.add(doc.getId());
      } else {
        refsToCheck.add(ref);
      }
    }

    // Ask QuestAI only if needed
    if (!refsToCheck.isEmpty()) {
      Set<String> missingRefsInQuestAi = new HashSet<>(
          Optional.ofNullable(
              questAiClient.getNonExistingDocumentsBatch(refsToCheck).block()
          ).orElse(Collections.emptyList())
      );

      for (AiDocumentDTO doc : documents) {
        String ref = doc.getDocumentReference();
          if (ref == null || ref.startsWith("file-")) {
              continue;
          }

        if (missingRefsInQuestAi.contains(ref)) {
          docsToUploadIds.add(doc.getId());
        } else {
          successIds.add(doc.getId());
        }
      }
    }

    // Mark existing & valid refs as SUCCESS
    if (!successIds.isEmpty()) {
      documentService.updateAllStatusByIds(successIds, AiStatus.SUCCESS);
    }

    return docsToUploadIds;
  }

  /**
   * Prepares document binary data as resources for batch upload.
   *
   * @param documents       documents containing data
   * @param docsToUploadIds IDs of documents to upload
   * @return multipart map of resources ready for upload
   */
  private MultiValueMap<String, Resource> prepareResources(@MonotonicNonNull List<AiDocumentDTO> documents, Set<Long> docsToUploadIds) {
    MultiValueMap<String, Resource> multiValueMap = new LinkedMultiValueMap<>();
    for (AiDocumentDTO doc : documents) {
        if (!docsToUploadIds.contains(doc.getId()) || doc.getData() == null) {
            continue;
        }

      multiValueMap.add(doc.getId().toString(), new ByteArrayResource(doc.getData()) {
        @Override
        public String getFilename() {
          return doc.getName();
        }
      });
    }
    return multiValueMap;
  }

  /**
   * Updates document references after a successful upload and logs the result.
   *
   * @param uploadedIdRef list of uploaded document references
   */
  //  Update references and log success
  private void updateReferenceAndStatus(Set<Long> docsToUploadIds,
      List<IdReferenceDTO> uploadedIdRef) {

    // SUCCESS
    if (uploadedIdRef != null && !uploadedIdRef.isEmpty()) {
      documentService.updateAllRefAndStatusByIds(uploadedIdRef, AiStatus.SUCCESS);
    }

    // Extract uploaded IDs ONCE (effectively final)
    final Set<Long> uploadedIds = uploadedIdRef == null
        ? Collections.emptySet()
        : uploadedIdRef.stream()
            .map(IdReferenceDTO::getId)
            .collect(Collectors.toSet());

    // ERROR = docsToUploadIds - uploadedIds
    Set<Long> failedIds = docsToUploadIds.stream()
        .filter(id -> !uploadedIds.contains(id))
        .collect(Collectors.toSet());

    if (!failedIds.isEmpty()) {
      documentService.updateAllStatusByIds(failedIds, AiStatus.ERROR);
    }
  }

  /**
   * Uploads a batch of documents to QuestAI and attaches them to a vector store.
   *
   * @param vectorStoreId QuestAI vector store identifier
   * @param files         files to upload
   * @return list of uploaded document ID-reference mappings
   */
  private List<IdReferenceDTO> uploadBatchToQuestAi(String vectorStoreId, MultiValueMap<String, Resource> files) {
    return questAiClient.uploadAndAttachBatch(vectorStoreId, files).block();
  }
}
