package com.africinvest.erp.service.monitoring;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.reactive.function.client.WebClient;

public class NimModelFactory {

    private static final String EXTRACTION_MODEL = "mistral-small-2603";
    private static final String ANALYSIS_MODEL   = "mistral-small-2603";

    // correctly caught C6 snapshot-leverage gap and C11 misattribution via correct-and-flag).
    private static final String JUDGE_MODEL = "z-ai/glm-5.2";

    private static final double TEMPERATURE = 0.1;

    private final WebClient nimWebClient;
    private final WebClient mistralWebClient;
    private final ObjectMapper objectMapper;

    public NimModelFactory(WebClient nimWebClient, WebClient mistralWebClient, ObjectMapper objectMapper) {
        this.nimWebClient = nimWebClient;
        this.mistralWebClient = mistralWebClient;
        this.objectMapper = objectMapper;
    }

    public NimChatModelAdapter extractionModel() {
        return new NimChatModelAdapter(mistralWebClient, objectMapper, EXTRACTION_MODEL, 6000, TEMPERATURE);
    }

    public NimChatModelAdapter analysisModel() {
        return new NimChatModelAdapter(mistralWebClient, objectMapper, ANALYSIS_MODEL, 8000, TEMPERATURE);
    }

    public NimChatModelAdapter judgeModel() {
        return new NimChatModelAdapter(nimWebClient, objectMapper, JUDGE_MODEL, 8000, TEMPERATURE, 0);
    }

    /** Fallback judge model — uses the extraction/analysis model (mistral-small-2603) when the primary judge fails. */
    public NimChatModelAdapter judgeFallbackModel() {
        return new NimChatModelAdapter(mistralWebClient, objectMapper, EXTRACTION_MODEL, 8000, TEMPERATURE, 0);
    }
}
