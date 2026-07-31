package com.africinvest.erp.service.impl.ai;

import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.dto.ai.AiProvider;
import com.africinvest.erp.service.ai.docment.IAiDocumentService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Component that performs AI-related startup tasks when the application is ready.
 */
@Component
public class AiStartUpTask {
    private final IAiDocumentService aiDocumentService;
    private final AiClientProperties aiClientProperties;

    public AiStartUpTask(IAiDocumentService aiDocumentService, AiClientProperties aiClientProperties) {
        this.aiDocumentService = aiDocumentService;
        this.aiClientProperties = aiClientProperties;
    }

    /**
     * Handles the {@link ApplicationReadyEvent} to run AI startup tasks.
     *
     * <p>Invokes the method to upload all documents to QuestAI asynchronously.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void runAfterStartup() {
        if(aiClientProperties.getAiProvider() == AiProvider.QUEST_AI){
            aiDocumentService.uploadAllDocumentsIntoQuestAi();
        }
    }
}
