package com.africinvest.erp.config.propertiesConfig;

import com.africinvest.erp.dto.ai.AiProvider;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for AI clients used in the application.
 * <p>
 * Supports multiple AI providers (OpenAI, Gemini, QuestAI) and
 * allows configuration via application properties with the prefix {@code ai}.
 * </p>
 * <p>
 * Validation is enabled to ensure required properties are set.
 * </p>
 */
@Data
@Component
@ConfigurationProperties(prefix = "ai")
@Validated
public class AiClientProperties {

    /**
     * Default AI provider for this client.
     * Must match one of the values defined in {@link AiProvider}.
     */
    private AiProvider aiProvider;

    /**
     * Configuration properties specific to OpenAI.
     */
    private OpenAiProperties openai = new OpenAiProperties();

    /**
     * Configuration properties specific to Gemini AI provider.
     */
    private GeminiProperties gemini = new GeminiProperties();

    /**
     * Configuration properties specific to QuestAI provider.
     */
    private QuestAiProperties questai = new QuestAiProperties();
    /**
     * Maximum number of retries for failed requests.
     */
    private int retryMax = 3;

    /**
     * Delay between retries in milliseconds.
     */
    private int retryDelay = 2000;

    /**
     * Enables or disables the entire AI features layer (insight, chart, chatbot, autofill, etc).
     */
    private boolean featuresEnabled = false;
}
