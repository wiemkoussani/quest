package com.africinvest.erp.service.impl.ai.cleanUp;

import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.dto.ai.AiProvider;
import com.africinvest.erp.service.ai.client.IQuestAiClient;
import com.africinvest.erp.service.document.IDocumentService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CleanUpServiceImp implements CleanUpService {
    private final AiClientProperties aiClientProperties;
    private final IQuestAiClient questAiClient;
    private final IDocumentService documentService;

    public CleanUpServiceImp(AiClientProperties aiClientProperties, IQuestAiClient questAiClient, IDocumentService documentService) {
        this.aiClientProperties = aiClientProperties;
        this.questAiClient = questAiClient;
        this.documentService = documentService;
    }

    @Scheduled(cron = "${document.cleanup-schedule}", zone = "UTC")
    @Transactional
    @Override
    public void cleanUpQuestAi() {
        if (aiClientProperties.getAiProvider()== AiProvider.QUEST_AI){
            List<String> ids = documentService.getDocumentReferencesByStagingIsFalseAndPrivateIsFalse();
            questAiClient.cleanUpVectorStore(aiClientProperties.getQuestai().getVectorStoreId(), ids);
        }
    }
}
