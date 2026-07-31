package com.africinvest.erp.service.impl.document;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.ai.chatbot.conversation.IdReferenceDTO;
import com.africinvest.erp.domain.chat.MessageDocument;
import com.africinvest.erp.domain.document.AiStatus;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.ai.AiProvider;
import com.africinvest.erp.dto.ai.openAi.OpenAiResponseEdmFieldsDto;
import com.africinvest.erp.dto.ai.openAi.OpenAiTextRequestDto;
import com.africinvest.erp.dto.ai.openAi.SimplifiedCategory;
import com.africinvest.erp.dto.ai.questAi.AiMode;
import com.africinvest.erp.dto.ai.questAi.Prompt;
import com.africinvest.erp.dto.ai.questAi.QuestAiRequest;
import com.africinvest.erp.dto.ai.questAi.QuestAiResponse;
import com.africinvest.erp.dto.document.AiDocumentDTO;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.document.EdmCategoryDto;
import com.africinvest.erp.dto.document.EdmFieldsDto;
import com.africinvest.erp.enumerations.Language;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.exception.ExcessFileSize;
import com.africinvest.erp.exception.NotAllowedFileContentType;
import com.africinvest.erp.exception.custom.ResourceNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.erp.repository.parameter.EdmCategoryRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.ai.client.IQuestAiClient;
import com.africinvest.erp.service.api.IAiChatService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.edm.IEdmInvestorPortalService;
import com.africinvest.erp.service.edm.IEdmService;
import com.africinvest.erp.service.impl.ai.events.UploadDocumentEvent;
import com.africinvest.erp.service.prompt.IPromptBuilderService;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.prompt.OpenAiPrompt;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Principal;
import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.parameter.EdmCategory;

import java.util.function.Function;
import java.util.Set;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements IDocumentService {

  private static final long MAX_FILE_SIZE = 51L * 1024 * 1024;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final DocumentsUtilsService documentsUtilsService;
  private final DocumentRepository documentRepository;
  private final AIUserRepository aiuserRepository;
  private final SessionBean sessionBean;
  private final DocumentMapper documentMapper;
  @Lazy
  private final IEdmService edmService;
  private final IQuestAiClient aiClient;
  private final IEdmInvestorPortalService portalService;
  private final AiClientProperties aiClientProperties;
  private final IAiChatService<OpenAiTextRequestDto> aiChatService;
  private final AIUserService userService;
  private final IPromptBuilderService promptBuilderService;
  private final ApplicationEventPublisher applicationEventPublisher;
  private final EdmCategoryRepository edmCategoryRepository;
  private final DocumentSourceRepository documentSourceRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  @Value("${application.fileUploadPath}")
  private String uploadPath;

  @Override
  public InputStream getInputStreamFromDocument(Document document) {
    byte[] data = document.getData();
    return new ByteArrayInputStream(data);
  }

  @Override
  public DocumentDto uploadDocument(MultipartHttpServletRequest request, HttpServletResponse response, Boolean isPrivate)
      throws IOException, NotAllowedFileContentType, ExcessFileSize {
    return uploadDocument(request, response, isPrivate, true);
  }

  @Override
  public DocumentDto uploadDocument(MultipartHttpServletRequest request, HttpServletResponse response, Boolean isPrivate, boolean isAsync)
      throws IOException, NotAllowedFileContentType, ExcessFileSize {
    Iterator<String> itr = request.getFileNames();
    MultipartFile mpf = null;
    DocumentDto documentDto = null;
    if (!itr.hasNext()) {
      throw new IllegalArgumentException("No files provided");
    }
    while (itr.hasNext()) {
      mpf = request.getFile(itr.next());
      if (mpf != null) {
        if (mpf.getSize() > MAX_FILE_SIZE) {
          throw new ExcessFileSize();
        }
        documentDto = uploadDocument(mpf, isPrivate);
      }
    }
    if (documentDto == null) {
      throw new IllegalArgumentException("No valid files were processed");
    }
    return documentDto;
  }

  public DocumentDto uploadDocumentAsync(MultipartFile file, boolean isPrivate) throws NotAllowedFileContentType, IOException {
    return uploadDocument(file, isPrivate);
  }

  public DocumentDto uploadDocument(MultipartFile file, boolean isPrivate)
      throws NotAllowedFileContentType, IOException {

    // Process and save the document
    Document document = this.processUploadedDocument(file, isPrivate);
    Document savedDocument = documentRepository.save(document);

    return documentMapper.documentToDocumentDto(savedDocument);
  }


  @Override
  public List<DocumentDto> uploadMultipleDocuments(MultipartHttpServletRequest request,
      HttpServletResponse response, Boolean isPrivate) throws IOException, NotAllowedFileContentType {
    LinkedList<DocumentDto> documents = new LinkedList<>();
    Iterator<String> itr = request.getFileNames();
    MultipartFile mpf = null;
    while (itr.hasNext()) {
      mpf = request.getFile(itr.next());
      if (mpf != null) {
        DocumentDto documentDto = uploadDocumentAsync(mpf, isPrivate);
        documents.add(documentDto);
      }
    }
    return documents;
  }

  @Override
  public Document processUploadedDocument(MultipartFile mpf, Boolean isPrivate) throws NotAllowedFileContentType, IOException {
    if (mpf.getSize() > MAX_FILE_SIZE) {
      throw new IOException("FILE_TOO_LARGE");
    }
    String fileExtension = this.generateFileExtension(mpf);
    String uniqueName = FileUtils.generateUniqueFileName();
    if (!isValidMimeType(mpf.getContentType())) {
      throw new NotAllowedFileContentType();
    }
    String filePath = uploadPath + uniqueName + fileExtension;
    String fileName = mpf.getOriginalFilename();
    Document document = this.createDocument(mpf.getOriginalFilename(), uniqueName + fileExtension, fileName,
        filePath, mpf, null, sessionBean.getUser(), isPrivate, true);
    document.setOwner(sessionBean.getUser());
    return document;
  }

  public Document createDocument(String name, String uniqueName, String documentName, String filePath,
      MultipartFile mpf, Workbook workbook, AIUser owner, boolean isPrivate, boolean staging) throws IOException {
    DocumentDataAndMimeTypeDto documentDataAndMimeType = getDocumentDataAndMimeType(mpf, workbook, filePath);
    List<AIUser> users = aiuserRepository.findAllActive();
    return new Document(name, uniqueName, documentName, documentDataAndMimeType.getMimeType(), users, owner, filePath,
        documentDataAndMimeType.getData(), isPrivate, staging);
  }

  public Document updateDocument(Document document, MultipartFile file) throws IOException {
    if (document != null) {
      document.setData(file.getBytes());
      document = documentRepository.save(document);
    }
    return document;
  }

  public DocumentDataAndMimeTypeDto getDocumentDataAndMimeType(MultipartFile mpf, Workbook workbook, String filePath) throws IOException {
    byte[] data = null;
    String mimeType = null;
    if (mpf != null) {
      data = mpf.getBytes();
      mimeType = mpf.getContentType();
    } else if (workbook != null) {
      ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
      workbook.write(outputStream);
      workbook.close();
      data = outputStream.toByteArray();
    } else if (filePath != null && !filePath.isEmpty()) {
      Path path = Path.of(filePath);
      try (InputStream is = new FileInputStream(filePath)) {
        data = is.readAllBytes();
        mimeType = Files.probeContentType(path);
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    }
    return new DocumentDataAndMimeTypeDto(data, mimeType);
  }

  private String generateFileExtension(MultipartFile mpf) {
    return "." + FilenameUtils.getExtension(mpf.getOriginalFilename());
  }

  @Override
  @Transactional
  public List<Document> saveDocuments(List<Document> documents) {
    return StreamSupport.stream(documentRepository.saveAll(documents).spliterator(), false).toList();
  }

  //Does both data and filePath
  public void downloadDocument(HttpServletRequest request, HttpServletResponse response,
      @PathVariable Long documentId) throws DocumentNotFoundException {

    Document document = documentRepository.findById(documentId).orElse(null);
    if (document == null || (document.getData() == null && document.getPath() == null)) {
      throw new DocumentNotFoundException();
    }

    ServletContext context = request.getServletContext();
    FileInputStream inputStream = null;
    OutputStream outStream = null;
    try {
      if (document.getData() != null) {
        byte[] fileData = document.getData();
        response.setContentLength(fileData.length);
        response.setContentType(
            document.getMimeType() != null ? document.getMimeType() : documentsUtilsService.getMimeType(document.getName()));
        // Response header
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=\"%s\"".formatted(document.getName());
        response.setHeader(headerKey, headerValue);
        // Write response
        outStream = response.getOutputStream();
        outStream.write(fileData);
      } else {
        //Path To be removed
        File downloadFile = new File(document.getPath());
        inputStream = new FileInputStream(downloadFile);
        response.setContentLength((int) downloadFile.length());
        response.setContentType(context.getMimeType(document.getPath()));
        // Response header
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=\"%s\"".formatted(document.getName());
        response.setHeader(headerKey, headerValue);
        // Write response
        outStream = response.getOutputStream();
        IOUtils.copy(inputStream, outStream);
      }
    } catch (Exception e) {
      logger.error("An error occurred", e);
    } finally {
      try {
        if (outStream != null) {
          outStream.close();
        }
      } catch (IOException e) {
        logger.error("An error occurred", e);
      }
    }
  }

  //Does both data and filePath
  @Override
  public void downloadDocuments(HttpServletRequest request, HttpServletResponse response, ArrayList<Long> ids)
      throws IOException {
    response.setContentType("application/zip");
    response.setHeader("Content-Disposition", "attachment; filename=Documents.zip");
    HashMap<String, Object> mapFiles = new HashMap<>();
    for (Long id : ids) {
      Document document = documentRepository.findById(id).orElse(null);
      if (document != null) {
        if (document.getData() != null) {
          mapFiles.put(document.getName(), document.getData());
        } else if (document.getPath() != null) {
          //Path To be removed
          mapFiles.put(document.getName(), new File(document.getPath()));
        }
      }
    }
    try (ServletOutputStream out = response.getOutputStream();
        ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(out))) {
      for (Entry<String, Object> entry : mapFiles.entrySet()) {
        zos.putNextEntry(new ZipEntry(entry.getKey()));
        if (entry.getValue() instanceof byte[]) {
          try (BufferedInputStream fif = new BufferedInputStream(new ByteArrayInputStream((byte[]) entry.getValue()))) {
            int data;
            while ((data = fif.read()) != -1) {
              zos.write(data);
            }
          }
        } else if (entry.getValue() instanceof File) {
          //Path To be removed
          File file = (File) entry.getValue();
          try (FileInputStream fis = new FileInputStream(file);
              BufferedInputStream fif = new BufferedInputStream(fis)) {
            int data;
            while ((data = fif.read()) != -1) {
              zos.write(data);
            }
          } catch (FileNotFoundException fnfe) {
            System.out.println("Could not find file " + file.getAbsolutePath());
          }
        }
        zos.closeEntry();
      }
    }
  }

  @Override
  public void removeDocument(Long documentId) throws DocumentNotFoundException {
    Document document = documentRepository.findById(documentId).orElse(null);
    if (document == null) {
      throw new DocumentNotFoundException();
    }
    documentRepository.deleteById(documentId);

  }

  public DocumentDto addVersionToDocument(Long documentId, Long versionId) {
    Document document;
    document = documentRepository.findById(documentId).orElse(null);
    Document version;
    version = documentRepository.findById(versionId).orElse(null);
    List<Document> versions;
    DocumentDto documentDto = new DocumentDto();
    if (document != null && version != null) {
      versions = document.getVersions();
      versions.add(version);
      this.removeStagingTagFromDocument(version);
      document.setVersions(versions);
      documentDto = documentMapper.documentToDocumentDto(document);
      documentRepository.save(document);
    }
    return documentDto;
  }

  public List<DocumentDto> getDocumentVersionList(Long documentId) {
    Document document;
    document = documentRepository.findById(documentId).orElse(null);
    List<Document> versions;
    versions = documentRepository.findVersionsByDocumentId(document.getId());
    List<DocumentDto> versionsDtos = new ArrayList<>();
    for (Document ver : versions) {
      versionsDtos.add(documentMapper.documentToDocumentDto(ver));
    }
    return versionsDtos;
  }

  public boolean isValidMimeType(String mimeType) {
    boolean valid = false;
    String[] allowedContentTypes = {"application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.oasis.opendocument.presentation",
        "application/vnd.oasis.opendocument.spreadsheet",
        "application/vnd.oasis.opendocument.text", "application/pdf",
        "application/vnd.ms-powerpoint",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "application/rtf",
        "application/vnd.ms-excel", "application/vnd.ms-outlook	",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"};
    List<String> allowedContentTypesList = Arrays.asList(allowedContentTypes);
    if (mimeType.startsWith("text/") || mimeType.startsWith("audio/") || mimeType.startsWith(
        "video/")
        || mimeType.startsWith("image/") || allowedContentTypesList.contains(mimeType)) {
      valid = true;
    }
    return valid;
  }

  @Transactional
  @Override
  public void removeStagingTagFromDocument(Long id) {
    int updated = documentRepository.removeStaging(id);

    if (updated == 1) {
      Document updatedDocument = getDocumentById(id);
      uploadIntoQuestAi(updatedDocument);
    }
  }


  private void uploadIntoQuestAi(Document document) {
    if (aiClientProperties.getAiProvider() == AiProvider.QUEST_AI && document.getStaging() == false && document.getIsPrivate() == false) {
      UploadDocumentEvent uploadDocumentEvent = new UploadDocumentEvent(this, document.getId());
      applicationEventPublisher.publishEvent(uploadDocumentEvent);
    }
  }

  @Override
  public void setDocumentSource(Long id, DocumentSource source) {
    Document document = documentRepository.findById(id).orElse(null);
    if (document != null && source != null) {
      document.setDocumentSource(source);
      documentRepository.save(document);
    }
  }

  // Updates document data
  public Document removeStagingTagFromDocument(DocumentDto documentDto) {
    Document document = null;
    if (documentDto != null && documentDto.getId() != null) {
      document = this.updateDocumentData(documentDto);
    }
    return document;
  }

  // Updates document data
  public Document removeStagingTagFromDocument(Document document) {
    if (document != null && document.getId() != null && (document.getStaging() == null || document.getStaging())) {
      document = this.updateDocumentData(documentMapper.documentToDocumentDto(document));

    }
    return document;
  }

  public void removeStagingTagFromDocumentNoSave(Document document) {
    if (document.getStaging() == null || document.getStaging()) {
      document.setStaging(false);
      uploadIntoQuestAi(document);
    }
  }

  public void removeStagingTagFromDocuments(List<Document> documents) {
    if (documents != null) {
      documents.forEach(this::removeStagingTagFromDocument);
    }
  }

  public void removeStagingTagFromDocumentDtos(List<DocumentDto> documentDtos) {
    if (documentDtos != null) {
      documentDtos.forEach(this::removeStagingTagFromDocument);
    }
  }

  public Document updateDocumentData(DocumentDto documentDto) {
    Document document = null;
    if (documentDto != null) {
      document = documentRepository.findById(documentDto.getId()).orElse(null);
      if (document != null) {
        document = edmService.updateDocumentData(document, documentDto);
        if (document.getStaging() == null || document.getStaging()) {
          document.setStaging(false);
          uploadIntoQuestAi(document);
        }
        documentRepository.save(document);
      }
    }
    return document;
  }

  public Document cloneDtoDocument(DocumentDto documentDto) {
    Document document = null;
    if (documentDto != null) {
      document = documentRepository.findById(documentDto.getId()).orElse(null);
      if (document != null) {
        document = edmService.updateDocumentData(document, documentDto);
        document.setStaging(false);
        document.setId(null);
        documentRepository.save(document);
      }
    }
    return document;
  }

  @Override
  public void updateDocumentSource(Long documentId, DocumentSource documentSource) {
    Document document = documentRepository.findById(documentId).orElse(null);
    if (document != null) {
      document.setStaging(false);
      document.setDocumentSource(documentSource);
      documentRepository.save(document);
    }
  }

  public void removeStagingTagFromMessageDocuments(Set<MessageDocument> messageDocuments) {
    if (messageDocuments != null) {
      messageDocuments.forEach(messageDoc -> {
        if (messageDoc != null) {
          this.removeStagingTagFromDocument(messageDoc.getDocument());
        }
      });
    }
  }

  @Override
  public EdmFieldsDto autoFillEdmFields(Long documentId, Principal principal) {
    AiProvider aiProvider = aiClientProperties.getAiProvider();
    Document document = getDocumentById(documentId);
    Language language = userService.getLanguageByPrincipal(principal);
    String reference = document.getDocumentReference();
    byte[] data = document.getData();
    String name = document.getName();
    if (data == null || data.length == 0) {
      throw new RuntimeException("Document data is empty");
    }
    String gptResponse = switch (aiProvider != null ? aiProvider : AiProvider.OPEN_AI) {
      case QUEST_AI -> getResponseFromQuestAi(data, name, document, reference, language);
      case GEMINI -> getResponseFromGemini(data, name, documentId, reference, language);
      case OPEN_AI -> getResponseFromOpenAi(data, name, document, reference, language);
    };

    gptResponse = promptBuilderService.extractJsonObject(gptResponse);
    return parseResponseToEdmFieldDto(gptResponse);

  }

  private String getResponseFromGemini(byte[] data, String name, Long documentId, String reference, Language language) {
    return null;
  }


  @Override
  public String getDocumentReferenceById(Long documentId) {
    return documentRepository.findDocumentReferenceById(documentId);
  }

  @Override
  public Document getDocumentById(Long documentId) {
    return documentRepository.findById(documentId)
        .orElseThrow(() -> new ResourceNotFoundException("Document not found with id " + documentId));
  }

  @Override
  public String updateDocumentReference(Document document, String documentReference) {
    document.setDocumentReference(documentReference);
    documentRepository.save(document);
    return document.getDocumentReference();
  }

  @Override
  public Page<AiDocumentDTO> getDocumentsByStagingIsFalseAndPrivateIsFalse(PageRequest pageRequest) {
    Page<Document> documentPage = documentRepository.getDocumentsByStagingIsFalseAnsIsPrivateFalse(pageRequest);
    return documentPage.map(documentMapper::documentToAiDocumentDTO);
  }

  @Override
  public List<String> getDocumentReferencesByStagingIsFalseAndPrivateIsFalse() {
    List<String> references = documentRepository.getDocumentReferencesByStagingIsFalseAnsIsPrivateFalse();
    return references;
  }

  @Override
  @Transactional
  public void updateAllRefAndStatusByIds(List<IdReferenceDTO> uploadedIdToRef, AiStatus success) {

    if (uploadedIdToRef != null) {
      uploadedIdToRef.forEach(dto ->
          documentRepository.updateReferenceAndStatusById(dto.getId(), dto.getReference(), AiStatus.SUCCESS)
      );
    }
  }

  @Override
  public void updateAllStatusByIds(Set<Long> ids, AiStatus aiStatus) {
    if (ids != null && !ids.isEmpty()) {
      ids.forEach(id ->
          documentRepository.updateStatusById(id, aiStatus)
      );
    }

  }

  private Document saveDocument(Document document) {
    return documentRepository.save(document);
  }

  @Override
  public Document updateAiStatus(Long id, AiStatus aiStatus) {
    updateStatus(id, aiStatus);
    return getDocumentById(id);
  }

  private void updateStatus(Long id, AiStatus aiStatus) {
    documentRepository.updateStatusById(id, aiStatus);
  }

  @Override
  public Document updateDocumentReferenceAndStatus(Long id, String reference, AiStatus aiStatus) {
    documentRepository.updateReferenceAndStatusById(id, reference, aiStatus);
    return getDocumentById(id);
  }

  @Override
  public List<String> getDocumentReferencesByIds(List<Long> documentIds) {
    return documentRepository.getDocumentReferencesByIds(documentIds);
  }


  private EdmFieldsDto parseResponseToEdmFieldDto(String gptResponse) {
    OpenAiResponseEdmFieldsDto gptResponseEdmFieldsDto;
    EdmFieldsDto edmFieldsDto = new EdmFieldsDto();
    ObjectMapper mapper = new ObjectMapper();
    try {
      gptResponseEdmFieldsDto = mapper.readValue(gptResponse, OpenAiResponseEdmFieldsDto.class);
    } catch (Exception e) {
      throw new JsonParseException(e);
    }
    List<EdmCategoryDto> checkedCategories = extractCheckedCategories(gptResponseEdmFieldsDto.getCategories());

    if (gptResponseEdmFieldsDto.getSummary() != null && !gptResponseEdmFieldsDto.getSummary().isEmpty()) {
      edmFieldsDto.setSummary(gptResponseEdmFieldsDto.getSummary());
    } else {
      edmFieldsDto.setSummary("");
    }
    if (gptResponseEdmFieldsDto.getYear() != null && !gptResponseEdmFieldsDto.getYear().isEmpty()) {
      try {
        edmFieldsDto.setYear(Integer.parseInt(gptResponseEdmFieldsDto.getYear()));
      } catch (NumberFormatException e) {
        edmFieldsDto.setYear(0);
      }
    }
    edmFieldsDto.setCategories(checkedCategories);
    return edmFieldsDto;
  }

  public String getResponseFromOpenAi(byte[] data, String name, Document document, String reference, Language language) {

    String systemPrompt = OpenAiPrompt.documentAutofillPrompt;
    systemPrompt = promptBuilderService.addLanguageToSystemPrompt(systemPrompt, language);

    String categoriesJson = getUserCategories();

    String userPrompt = "\nJSON Categories:\n" + categoriesJson + "\n";

    if (reference == null || !aiChatService.existsInAiProviderStorage(reference)) {
      String openaiReference = aiChatService.uploadFile(data, name);
      String newReference = updateDocumentReference(document, openaiReference);
      return aiChatService.analyzeFileByFileId(newReference, name, systemPrompt, userPrompt);
    } else {
      return aiChatService.analyzeFileByFileId(reference, name, systemPrompt, userPrompt);
    }
  }

// still using quest ai application upload- read content- processDocument(id)
  public String getResponseFromQuestAi(byte[] data, String name, Document document, String reference, Language language) {

    ByteArrayResource fileResource = new ByteArrayResource(data) {
      @Override
      public String getFilename() {
        return name;
      }
    };
    /// /////////////////////
    if (reference == null || reference.startsWith("file-") || !aiClient.existsInQuestAi(reference).block()) {
      //upload in questai storage and get ref
      String questaiReference = aiClient.uploadFileIntoQuestAi(fileResource).block();
      reference = updateDocumentReference(document, questaiReference);
    }

    String systemPrompt = promptBuilderService.addLanguageToSystemPrompt(OpenAiPrompt.documentAutofillPrompt, language);
    String categoriesJson = getUserCategories();
    String userPrompt = "\nJSON Categories:\n" + categoriesJson + "\n";
    Prompt prompt = new Prompt(systemPrompt, userPrompt);
    QuestAiRequest request = new QuestAiRequest(prompt, null, AiMode.FAST);

    QuestAiResponse response = aiClient.processDocument(reference, request).block();
    if (response != null && response.content() != null) {
      return response.content();
    } else {
      return "";
    }
  }


  public String getUserCategories() {
    List<EdmCategoryDto> categories = portalService.getCategories();
    List<SimplifiedCategory> simplifiedCategories = simplifyCategories(categories);
    Gson gson = new GsonBuilder().setPrettyPrinting().create();
    return gson.toJson(simplifiedCategories);
  }

  public List<SimplifiedCategory> simplifyCategories(List<EdmCategoryDto> categories) {
    return categories.stream()
        .map(category -> new SimplifiedCategory(
            category.getName(),
            simplifyCategories(category.getFolders()),
            false
        ))
        .collect(Collectors.toList());
  }

  public List<EdmCategoryDto> extractCheckedCategories(List<SimplifiedCategory> simplifiedCategories) {
    List<EdmCategoryDto> edmCategories = portalService.getCategories();
    List<EdmCategoryDto> checkedCategories = new ArrayList<>();

    for (SimplifiedCategory simplifiedCategory : simplifiedCategories) {
      addCheckedCategories(simplifiedCategory, checkedCategories, edmCategories);
    }
    return checkedCategories;
  }

  //it adds only thechecked category so it could be just replaced by a parser ???
  private void addCheckedCategories(SimplifiedCategory category, List<EdmCategoryDto> checkedCategories,
      List<EdmCategoryDto> edmCategories) {
    if (category.checked) {
      EdmCategoryDto matchingCategory = findEdmCategoryByName(category.name, edmCategories);
      if (matchingCategory != null) {
        checkedCategories.add(matchingCategory);
      }
    }
    if (category.subcategories != null) {
      for (SimplifiedCategory subcategory : category.subcategories) {
        addCheckedCategories(subcategory, checkedCategories, edmCategories);
      }
    }
  }

  private EdmCategoryDto findEdmCategoryByName(String name, List<EdmCategoryDto> edmCategories) {
    for (EdmCategoryDto edmCategoryDto : edmCategories) {
      if (edmCategoryDto.getName().equals(name)) {
        return edmCategoryDto;
      }
      if (edmCategoryDto.getFolders() != null) {
        EdmCategoryDto foundCategory = findEdmCategoryByName(name, edmCategoryDto.getFolders());
        if (foundCategory != null) {
          return foundCategory;
        }
      }
    }
    // No matching category found
    return null;
  }

  public Boolean isSheet(String format) {
    return format.equals("xlsx") || format.equals("xls") || format.equals("csv");
  }

  @Override
  @Transactional
  public void finalizeCustomFieldDocuments(List<DocumentDto> documentDtos, String moduleName, String sectionName) {
    if (documentDtos == null || documentDtos.isEmpty()) {
      return;
    }

    Map<Long, DocumentDto> documentDtoById = documentDtos.stream()
            .filter(documentDto -> documentDto != null && documentDto.getId() != null)
            .collect(Collectors.toMap(
                    DocumentDto::getId,
                    Function.identity(),
                    (existing, replacement) -> replacement
            ));

    if (documentDtoById.isEmpty()) {
      return;
    }

    List<Document> documents = documentRepository.findByIdIn(new ArrayList<>(documentDtoById.keySet()));

    if (documents.isEmpty()) {
      return;
    }

    DocumentSource documentSource =
            documentSourceRepository.findDocumentSourceByModuleNameAndSectionName(moduleName, sectionName);

    Map<Long, EdmCategory> categoriesById = getCategoriesById(documentDtos);
    Map<Long, AfricinvestEntitySummary> relatedToById = getRelatedToById(documentDtos);

    List<Document> documentsToSave = new ArrayList<>();

    for (Document document : documents) {
      DocumentDto documentDto = documentDtoById.get(document.getId());

      if (documentDto != null && applyCustomFieldDocumentData(
              document,
              documentDto,
              documentSource,
              categoriesById,
              relatedToById
      )) {
        documentsToSave.add(document);
      }
    }

    if (!documentsToSave.isEmpty()) {
      documentRepository.saveAll(documentsToSave);
    }
  }

  private boolean applyCustomFieldDocumentData(
          Document document,
          DocumentDto documentDto,
          DocumentSource documentSource,
          Map<Long, EdmCategory> categoriesById,
          Map<Long, AfricinvestEntitySummary> relatedToById
  ) {
    boolean changed = false;

    if (!Boolean.FALSE.equals(document.getStaging())) {
      document.setStaging(false);
      changed = true;
    }

    if (documentSource != null
            && (document.getDocumentSource() == null
            || !documentSource.getId().equals(document.getDocumentSource().getId()))) {
      document.setDocumentSource(documentSource);
      changed = true;
    }

    if (documentDto.getDescription() != null) {
      document.setDescription(documentDto.getDescription());
      changed = true;
    }

    if (documentDto.getSummary() != null) {
      document.setSummary(documentDto.getSummary());
      changed = true;
    }
    if (documentDto.getDocumentName() != null
            && !Objects.equals(document.getDocumentName(), documentDto.getDocumentName())) {
      document.setDocumentName(documentDto.getDocumentName());
      changed = true;
    }

    if (documentDto.getYear() != null) {
      document.setYear(documentDto.getYear());
      changed = true;
    }

    if (documentDto.getCategories() != null) {
      document.setCategories(resolveCategories(documentDto, categoriesById));
      changed = true;
    }

    if (documentDto.getRelatedTo() != null) {
      document.setRelatedTo(resolveRelatedTo(documentDto, relatedToById));
      changed = true;
    }

    return changed;
  }

  private Map<Long, EdmCategory> getCategoriesById(List<DocumentDto> documentDtos) {
    Set<Long> categoryIds = documentDtos.stream()
            .filter(documentDto -> documentDto != null && documentDto.getCategories() != null)
            .flatMap(documentDto -> documentDto.getCategories().stream())
            .filter(categoryDto -> categoryDto != null && categoryDto.getId() != null)
            .map(categoryDto -> categoryDto.getId())
            .collect(Collectors.toSet());

    Map<Long, EdmCategory> categoriesById = new HashMap<>();

    if (!categoryIds.isEmpty()) {
      edmCategoryRepository.findAllById(categoryIds)
              .forEach(category -> categoriesById.put(category.getId(), category));
    }

    return categoriesById;
  }

  private Map<Long, AfricinvestEntitySummary> getRelatedToById(List<DocumentDto> documentDtos) {
    List<Long> relatedToIds = documentDtos.stream()
            .filter(documentDto -> documentDto != null && documentDto.getRelatedTo() != null)
            .flatMap(documentDto -> documentDto.getRelatedTo().stream())
            .filter(relatedToDto -> relatedToDto != null && relatedToDto.getId() != null)
            .map(relatedToDto -> relatedToDto.getId())
            .distinct()
            .collect(Collectors.toList());

    if (relatedToIds.isEmpty()) {
      return new HashMap<>();
    }

    return africinvestEntitySummaryRepository.findAllByIdIn(relatedToIds)
            .stream()
            .collect(Collectors.toMap(AfricinvestEntitySummary::getId, Function.identity()));
  }

  private Set<EdmCategory> resolveCategories(
          DocumentDto documentDto,
          Map<Long, EdmCategory> categoriesById
  ) {
    return documentDto.getCategories().stream()
            .filter(categoryDto -> categoryDto != null && categoryDto.getId() != null)
            .map(categoryDto -> categoriesById.get(categoryDto.getId()))
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
  }

  private Set<AfricinvestEntitySummary> resolveRelatedTo(
          DocumentDto documentDto,
          Map<Long, AfricinvestEntitySummary> relatedToById
  ) {
    return documentDto.getRelatedTo().stream()
            .filter(relatedToDto -> relatedToDto != null && relatedToDto.getId() != null)
            .map(relatedToDto -> relatedToById.get(relatedToDto.getId()))
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
  }
}
