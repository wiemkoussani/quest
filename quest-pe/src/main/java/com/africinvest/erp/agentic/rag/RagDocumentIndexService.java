package com.africinvest.erp.agentic.rag;

import com.africinvest.erp.domain.document.AiStatus;
import com.africinvest.erp.dto.document.AiDocumentDTO;
import com.africinvest.erp.service.document.IDocumentService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@ConditionalOnProperty(name = "ai.rag.enabled", havingValue = "true")
public class RagDocumentIndexService implements IRagDocumentIndexService {

    /** Marker for empty / scanned / image-only files so bulk index does not retry them forever. */
    static final String UNREADABLE_REFERENCE = "UNREADABLE";

    private final IDocumentService documentService;
    private final VectorStore ragVectorStore;
    private final TokenTextSplitter tokenTextSplitter;
    private final RagDocumentTextExtractor textExtractor;

    public RagDocumentIndexService(
            IDocumentService documentService,
            @Qualifier("ragVectorStore") VectorStore ragVectorStore,
            @Qualifier("ragTokenTextSplitter") TokenTextSplitter tokenTextSplitter,
            RagDocumentTextExtractor textExtractor) {
        this.documentService = documentService;
        this.ragVectorStore = ragVectorStore;
        this.tokenTextSplitter = tokenTextSplitter;
        this.textExtractor = textExtractor;
    }

    @Override
    @Transactional
    public String indexDocument(com.africinvest.erp.domain.document.Document document) {
        if (document == null || document.getData() == null || document.getData().length == 0) {
            throw new IllegalArgumentException("Document content is empty");
        }

        deleteDocumentIndex(document.getId());

        List<Document> chunks = readAndSplit(document);
        if (chunks.isEmpty()) {
            // Empty dummy PDFs, QR-only PDFs, blank DOCX, etc. — not a transient failure.
            documentService.updateDocumentReferenceAndStatus(
                    document.getId(), UNREADABLE_REFERENCE, AiStatus.ERROR);
            log.debug(
                    "No readable text in document {} ({}) — marked unreadable, skipped",
                    document.getId(),
                    document.getName());
            return null;
        }

        ragVectorStore.add(chunks);
        String reference = String.valueOf(document.getId());
        documentService.updateDocumentReferenceAndStatus(document.getId(), reference, AiStatus.SUCCESS);
        log.info("Indexed document {} ({}) with {} chunk(s)", document.getId(), document.getName(), chunks.size());
        return reference;
    }

    @Override
    public void indexDocumentById(Long documentId) {
        indexDocument(documentService.getDocumentById(documentId));
    }

    @Override
    public void indexAllPublicDocuments() {
        int page = 0;
        Page<AiDocumentDTO> documentPage;
        int indexed = 0;
        int alreadyIndexed = 0;
        int skippedImages = 0;
        int skippedEmpty = 0;
        int skippedUnreadable = 0;
        int failed = 0;
        do {
            documentPage = documentService.getDocumentsByStagingIsFalseAndPrivateIsFalse(PageRequest.of(page, 100));
            for (AiDocumentDTO dto : documentPage.getContent()) {
                try {
                    // Same idea as QuestAI: do not re-upload docs that already succeeded
                    if (isAlreadyIndexed(dto)) {
                        alreadyIndexed++;
                        continue;
                    }
                    if (isUnreadable(dto)) {
                        skippedUnreadable++;
                        continue;
                    }
                    if (dto.getData() == null || dto.getData().length == 0) {
                        markUnreadable(dto.getId());
                        skippedEmpty++;
                        continue;
                    }
                    String name = dto.getName() != null ? dto.getName() : "";
                    if (isNonTextFile(name)) {
                        log.debug("Skipping image/binary document {} ({})", dto.getId(), name);
                        skippedImages++;
                        continue;
                    }
                    String reference = indexDocument(documentService.getDocumentById(dto.getId()));
                    if (reference == null) {
                        skippedUnreadable++;
                    } else {
                        indexed++;
                    }
                } catch (Throwable e) {
                    failed++;
                    log.warn("Failed to index document {}: {}", dto.getId(), e.getMessage());
                    try {
                        documentService.updateAiStatus(dto.getId(), AiStatus.ERROR);
                    } catch (Exception updateError) {
                        log.warn("Could not mark document {} as ERROR: {}", dto.getId(), updateError.getMessage());
                    }
                }
            }
            page++;
        } while (!documentPage.isLast());
        int skipped = skippedImages + skippedEmpty + skippedUnreadable;
        log.info(
                "RAG bulk index finished: newlyIndexed={}, alreadyIndexed={}, skipped={} "
                        + "(images/binary={}, empty={}, noText={}), failed={}",
                indexed, alreadyIndexed, skipped,
                skippedImages, skippedEmpty, skippedUnreadable, failed
        );
    }

    /**
     * Document was successfully indexed before — keep existing vectors, do not re-embed.
     */
    private static boolean isAlreadyIndexed(AiDocumentDTO dto) {
        return dto != null
                && AiStatus.SUCCESS.equals(dto.getAiStatus())
                && StringUtils.hasText(dto.getDocumentReference())
                && !UNREADABLE_REFERENCE.equals(dto.getDocumentReference());
    }

    private static boolean isUnreadable(AiDocumentDTO dto) {
        return dto != null && UNREADABLE_REFERENCE.equals(dto.getDocumentReference());
    }

    private void markUnreadable(Long documentId) {
        documentService.updateDocumentReferenceAndStatus(documentId, UNREADABLE_REFERENCE, AiStatus.ERROR);
    }

    private static boolean isNonTextFile(String fileName) {
        String lower = fileName.toLowerCase();
        return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                || lower.endsWith(".gif") || lower.endsWith(".bmp") || lower.endsWith(".webp")
                || lower.endsWith(".tif") || lower.endsWith(".tiff") || lower.endsWith(".svg")
                || lower.endsWith(".ico");
    }

    @Override
    public void deleteDocumentIndex(Long documentId) {
        Filter.Expression filter = new FilterExpressionBuilder()
                .eq("documentId", String.valueOf(documentId))
                .build();
        ragVectorStore.delete(filter);
    }

    @Override
    public boolean isIndexed(Long documentId) {
        String reference = documentService.getDocumentReferenceById(documentId);
        return reference != null
                && AiStatus.SUCCESS.equals(documentService.getDocumentById(documentId).getAiStatus());
    }

    @Override
    public List<String> ensureIndexed(List<Long> documentIds) {
        List<String> references = new ArrayList<>();
        for (Long documentId : documentIds) {
            try {
                String existing = documentService.getDocumentReferenceById(documentId);
                if (UNREADABLE_REFERENCE.equals(existing)) {
                    continue;
                }
                if (!isIndexed(documentId)) {
                    String reference = indexDocument(documentService.getDocumentById(documentId));
                    if (StringUtils.hasText(reference)) {
                        references.add(reference);
                    }
                } else {
                    references.add(existing);
                }
            } catch (Exception e) {
                log.warn("Could not index document {}: {}", documentId, e.getMessage());
            }
        }
        return references;
    }

    private List<Document> readAndSplit(com.africinvest.erp.domain.document.Document document) {
        String text = textExtractor.extractText(document.getName(), document.getData());
        if (!StringUtils.hasText(text)) {
            return List.of();
        }

        Document source = Document.builder()
                .text(text)
                .metadata(Map.of(
                        "documentId", String.valueOf(document.getId()),
                        "documentName", document.getName() != null ? document.getName() : ""
                ))
                .build();

        List<Document> chunks = tokenTextSplitter.apply(List.of(source));
        for (int i = 0; i < chunks.size(); i++) {
            Document chunk = chunks.get(i);
            Map<String, Object> metadata = new LinkedHashMap<>(chunk.getMetadata());
            metadata.put("documentId", String.valueOf(document.getId()));
            metadata.put("documentName", document.getName() != null ? document.getName() : "");
            metadata.put("chunkIndex", i);
            chunks.set(i, Document.builder()
                    .text(chunk.getText())
                    .metadata(metadata)
                    .build());
        }
        return chunks;
    }
}
