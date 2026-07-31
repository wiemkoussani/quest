package com.africinvest.erp.config.propertiesConfig;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * Configuration properties for the OpenAI client.
 * <p>
 * Contains API keys, endpoint paths, model names, and vector store identifiers.
 * Provides convenience methods to get full endpoint URLs.
 * </p>
 */
@Data
public class OpenAiProperties {

    /** API key for authenticating requests to OpenAI. */
    private String apiKey;

    /** Base URL for OpenAI API. Required. */
    @NotNull
    private String apiUrl;

    /** Path for file uploads. Required. */
    @NotNull
    private String filePath;

    /** Path for chat completions. Required. */
    @NotNull
    private String chatPath;

    /** Path for response requests. Required. */
    @NotNull
    private String responsePath;

    /** Path for audio transcription requests. Required. */
    @NotNull
    private String transcriptPath;

    /** Path for vector store operations. Required. */
    @NotNull
    private String vectorStorePath;

    /** Default text model to use for AI requests. Required. */
    @NotNull
    private String textModel;

    /** Default transcription model. Required. */
    @NotNull
    private String transcriptModel;

    /** Default vector store ID. */
    private String vectorStoreId;

    @NotNull
    private int maxNumResults = 30;


    /**
     * Returns the full URL for chat completions.
     *
     * @return full chat endpoint URL
     */
    public String getChatEndpoint() {
        return apiUrl + chatPath;
    }

    /**
     * Returns the full URL for AI responses.
     *
     * @return full response endpoint URL
     */
    public String getResponseEndpoint() {
        return apiUrl + responsePath;
    }

    /**
     * Returns the full URL for file uploads.
     *
     * @return full upload endpoint URL
     */
    public String getFileEndpoint() {
        return apiUrl + filePath;
    }

    /**
     * Returns the full URL for audio transcription.
     *
     * @return full transcript endpoint URL
     */
    public String getTranscriptEndpoint() {
        return apiUrl + transcriptPath;
    }

    /**
     * Returns the full URL for vector store operations.
     *
     * @return full vector store endpoint URL
     */
    public String getVectorStoreEndpoint() {
        return apiUrl + vectorStorePath;
    }
}
