package com.africinvest.erp.dto.document;

import com.africinvest.erp.domain.document.AiStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object representing a document for AI/QuestAI processing.
 *
 * <p>This DTO is used to manage document metadata, content, AI upload status,
 * and QuestAI reference without loading the full Document entity into memory.
 * It is designed for batch upload, status tracking, and bulk updates.</p>
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AiDocumentDTO {

    /** Database ID of the document. */
    private Long id;

    /** Reference ID assigned by QuestAI after successful upload. */
    private String documentReference;

    /** Name or filename of the document. */
    private String name;

    /** Content of the document as a byte array for upload. */
    private byte[] data;

    /** Current AI processing status of the document. */
    private AiStatus aiStatus;
}