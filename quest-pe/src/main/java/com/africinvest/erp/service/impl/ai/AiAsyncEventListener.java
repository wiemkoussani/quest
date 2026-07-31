package com.africinvest.erp.service.impl.ai;

import com.africinvest.erp.service.ai.docment.IAiDocumentService;
import com.africinvest.erp.service.impl.ai.events.UploadDocumentEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Listener component that handles asynchronous AI-related events in the system.
 */
@Component
public class AiAsyncEventListener {
    private final IAiDocumentService aiDocumentService;

    public AiAsyncEventListener(IAiDocumentService aiDocumentService) {
        this.aiDocumentService = aiDocumentService;
    }

    /**
     * Handles asynchronous document upload events.
     *
     * <p>This method is invoked when a {@link UploadDocumentEvent} is published.
     * The document contained in the event is uploaded to QuestAI asynchronously
     * using the {@code mvcTaskExecutor}. This ensures that the upload process
     * does not block the main application flow.
     *
     * @param event the event containing the document to be uploaded
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAsyncUploadDocumentEvent(UploadDocumentEvent event) {
        aiDocumentService.uploadSingleDocumentIntoQuestAi(event.getDocumentId());
    }
}
