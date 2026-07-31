package com.africinvest.erp.service.impl.ai.events;

import com.africinvest.erp.domain.document.Document;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Event triggered when a document is uploaded and needs to be processed asynchronously
 * by AI services (e.g., uploading to QuestAI).
 *
 * <p>This event carries the {@link Document} that should be uploaded. It is typically
 * published by the document service after a successful save.
 */
@Getter
public class UploadDocumentEvent extends ApplicationEvent {

    /** The document to be uploaded to QuestAI. */
    private final Long documentId;

    /**
     * Constructs a new UploadDocumentEvent.
     *
     * @param source   the object that published the event
     * @param documentId the document to upload
     */
    public UploadDocumentEvent(Object source, Long documentId) {
        super(source);
        this.documentId = documentId;
    }
}
