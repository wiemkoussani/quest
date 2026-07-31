package com.africinvest.erp.service.impl.ai.cleanUp;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

public interface CleanUpService {
    @Scheduled(cron = "${document.cleanup-schedule}", zone = "UTC")
    @Transactional
    void cleanUpQuestAi();
}
