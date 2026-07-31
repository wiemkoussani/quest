package com.africinvest.erp.config.propertiesConfig;

import lombok.Data;

/**
 * Configuration properties for the Gemini AI provider.
 * <p>
 * For development purposes, default values are provided.
 * Override them in {@code application.properties} or environment variables for production.
 * </p>
 */
@Data
public class GeminiProperties {

    /**
     * API key for authenticating with Gemini.
     * Should be provided via properties in production.
     */
    private String apiKey;

    /**
     * Base URL for the Gemini API.
     * Default points to the beta models endpoint for development.
     */
    private String url = "https://generativelanguage.googleapis.com/v1beta/models/";

    /**
     * Default model name to use.
     */
    private String model = "gemini-2.5-flash";

}
