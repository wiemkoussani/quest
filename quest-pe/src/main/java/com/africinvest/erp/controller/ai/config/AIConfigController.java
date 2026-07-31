package com.africinvest.erp.controller.ai.config;

import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.service.impl.ai.cleanUp.CleanUpService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/ai/config")
public class AIConfigController {
    private final AiClientProperties aiClientProperties;
    private final CleanUpService cleanUpService;

    public AIConfigController(AiClientProperties aiClientProperties, CleanUpService cleanUpService) {
        this.aiClientProperties = aiClientProperties;
        this.cleanUpService = cleanUpService;
    }

    @GetMapping("/visibility")
    public ResponseEntity<Boolean> sendAiVisibilityFlag() {
        return ResponseEntity.ok(aiClientProperties.isFeaturesEnabled());
    }

    @GetMapping("/test")
    void cleanup(){
        cleanUpService.cleanUpQuestAi();
    }
}
