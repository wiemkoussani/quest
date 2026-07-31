package com.africinvest.erp.agentic.rag.embedding;

import com.africinvest.erp.agentic.rag.config.RagProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Hugging Face embeddings via Inference API ({@code /models/...}).
 * <p>
 * Note: {@code BAAI/bge-m3} is exposed only as sentence-similarity on HF serverless and
 * cannot produce embeddings there. Default model is {@code intfloat/multilingual-e5-large}
 * (1024-dim, multilingual).
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "ai.rag.enabled", havingValue = "true")
public class HuggingFaceEmbeddingModel implements EmbeddingModel {

    private static final String DEFAULT_MODEL = "intfloat/multilingual-e5-large";
    private static final String DEFAULT_BASE = "https://router.huggingface.co/hf-inference";

    private final RagProperties ragProperties;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String resolvedModel;

    public HuggingFaceEmbeddingModel(RagProperties ragProperties) {
        this.ragProperties = ragProperties;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        this.resolvedModel = resolveModel(ragProperties.getHuggingface().getModel());
        log.info("RAG embeddings using Hugging Face model {}", resolvedModel);
    }

    @Override
    public EmbeddingResponse call(EmbeddingRequest request) {
        List<Embedding> embeddings = new ArrayList<>();
        List<String> texts = request.getInstructions();
        for (int i = 0; i < texts.size(); i++) {
            embeddings.add(new Embedding(embed(texts.get(i)), i));
        }
        return new EmbeddingResponse(embeddings);
    }

    @Override
    public float[] embed(Document document) {
        return embed(document.getText());
    }

    @Override
    public int dimensions() {
        return ragProperties.getDimensions();
    }

    @Override
    public float[] embed(String text) {
        try {
            String prepared = prepareInput(text);
            ObjectNode body = objectMapper.createObjectNode();
            body.put("inputs", prepared);
            body.putObject("options").put("wait_for_model", true);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(buildEmbedUrl(resolvedModel)))
                    .timeout(Duration.ofSeconds(120))
                    .header("Authorization", "Bearer " + ragProperties.getHuggingface().getApiKey())
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException(
                        "Hugging Face HTTP " + response.statusCode() + ": " + truncate(response.body())
                );
            }
            float[] vector = parseEmbedding(response.body());
            if (vector.length != ragProperties.getDimensions()) {
                throw new IllegalStateException(
                        "Embedding dim " + vector.length + " != configured ai.rag.dimensions="
                                + ragProperties.getDimensions()
                );
            }
            return vector;
        } catch (Exception e) {
            log.error("Hugging Face embedding failed for model {}: {}", resolvedModel, e.getMessage());
            throw new IllegalStateException("Failed to generate embedding from Hugging Face", e);
        }
    }

    private String prepareInput(String text) {
        String value = text == null ? "" : text;
        // e5 models expect a task prefix; use passage for both index+query for consistency
        if (resolvedModel.toLowerCase(Locale.ROOT).contains("e5")
                && !value.toLowerCase(Locale.ROOT).startsWith("query:")
                && !value.toLowerCase(Locale.ROOT).startsWith("passage:")) {
            return "passage: " + value;
        }
        return value;
    }

    private String buildEmbedUrl(String model) {
        String base = ragProperties.getHuggingface().getBaseUrl();
        if (!StringUtils.hasText(base)) {
            base = DEFAULT_BASE;
        }
        base = base.replaceAll("/+$", "");
        if (base.contains("api-inference.huggingface.co")) {
            base = DEFAULT_BASE;
        }
        if (base.endsWith("/models")) {
            base = base.substring(0, base.length() - "/models".length());
        }
        if (base.contains("/pipeline/")) {
            base = DEFAULT_BASE;
        }
        return base + "/models/" + encodeModelPath(model);
    }

    private static String resolveModel(String configured) {
        if (!StringUtils.hasText(configured)) {
            return DEFAULT_MODEL;
        }
        String model = configured.trim();
        // HF serverless maps bge-m3 to sentence-similarity only — cannot embed
        if ("baai/bge-m3".equalsIgnoreCase(model)) {
            log.warn(
                    "Model BAAI/bge-m3 is not available for embeddings on Hugging Face serverless "
                            + "(sentence-similarity only). Using {} instead (1024-dim, multilingual).",
                    DEFAULT_MODEL
            );
            return DEFAULT_MODEL;
        }
        return model;
    }

    private static String encodeModelPath(String model) {
        String[] parts = model.split("/");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append('/');
            }
            sb.append(URLEncoder.encode(parts[i], StandardCharsets.UTF_8).replace("+", "%20"));
        }
        return sb.toString();
    }

    private float[] parseEmbedding(String response) throws Exception {
        JsonNode root = objectMapper.readTree(response);
        if (root.has("error")) {
            throw new IllegalStateException(root.get("error").asText());
        }
        if (root.isArray() && root.size() > 0 && root.get(0).isNumber()) {
            return toFloatArray(root);
        }
        if (root.isArray() && root.size() > 0 && root.get(0).isArray()) {
            JsonNode first = root.get(0);
            if (first.size() > 0 && first.get(0).isArray()) {
                return meanPool(first);
            }
            if (first.size() > 0 && first.get(0).isNumber()) {
                return toFloatArray(first);
            }
            return toFloatArray(first);
        }
        throw new IllegalStateException("Unexpected Hugging Face embedding response format: " + truncate(response));
    }

    private float[] meanPool(JsonNode tokenEmbeddings) {
        int dims = tokenEmbeddings.get(0).size();
        float[] pooled = new float[dims];
        for (JsonNode token : tokenEmbeddings) {
            for (int i = 0; i < dims; i++) {
                pooled[i] += token.get(i).floatValue();
            }
        }
        for (int i = 0; i < dims; i++) {
            pooled[i] /= tokenEmbeddings.size();
        }
        return pooled;
    }

    private float[] toFloatArray(JsonNode arrayNode) {
        float[] values = new float[arrayNode.size()];
        for (int i = 0; i < arrayNode.size(); i++) {
            values[i] = arrayNode.get(i).floatValue();
        }
        return values;
    }

    private static String truncate(String value) {
        if (value == null) {
            return "";
        }
        return value.length() <= 300 ? value : value.substring(0, 300) + "...";
    }
}
