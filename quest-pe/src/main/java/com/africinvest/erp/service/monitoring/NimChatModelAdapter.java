package com.africinvest.erp.service.monitoring;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.json.JsonArraySchema;
import dev.langchain4j.model.chat.request.json.JsonBooleanSchema;
import dev.langchain4j.model.chat.request.json.JsonEnumSchema;
import dev.langchain4j.model.chat.request.json.JsonIntegerSchema;
import dev.langchain4j.model.chat.request.json.JsonNumberSchema;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.chat.request.json.JsonSchemaElement;
import dev.langchain4j.model.chat.request.json.JsonStringSchema;
import dev.langchain4j.model.chat.response.ChatResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class NimChatModelAdapter implements ChatModel {

    private static final int TIMEOUT_SECONDS = 600;

    private final WebClient nimWebClient;
    private final ObjectMapper objectMapper;
    private final String model;
    private final int maxTokens;
    private final double temperature;
    private final int maxRetries;

    public NimChatModelAdapter(
            WebClient nimWebClient,
            ObjectMapper objectMapper,
            String model,
            int maxTokens,
            double temperature) {
        this(nimWebClient, objectMapper, model, maxTokens, temperature, 1);
    }

    public NimChatModelAdapter(
            WebClient nimWebClient,
            ObjectMapper objectMapper,
            String model,
            int maxTokens,
            double temperature,
            int maxRetries) {
        this.nimWebClient = nimWebClient;
        this.objectMapper = objectMapper;
        this.model = model;
        this.maxTokens = maxTokens;
        this.temperature = temperature;
        this.maxRetries = Math.max(0, maxRetries);
    }

    @Override
    public ChatResponse chat(ChatRequest chatRequest) {
        return doChat(chatRequest);
    }

    @Override
    public ChatResponse doChat(ChatRequest chatRequest) {
        List<Map<String, Object>> messages = chatRequest.messages().stream()
                .map(this::toNimMessage)
                .toList();

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", messages);
        requestBody.put("max_tokens", maxTokens);
        requestBody.put("temperature", temperature);

        List<ToolSpecification> toolSpecifications = chatRequest.toolSpecifications();
        if (toolSpecifications != null && !toolSpecifications.isEmpty()) {
            requestBody.put("tools", toolSpecifications.stream().map(this::toNimTool).toList());
            requestBody.put("tool_choice", "auto");
        }

        try {
            String rawResponse = nimWebClient.post()
                    .uri("/chat/completions")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                    .retryWhen(maxRetries > 0
                        ? Retry.fixedDelay(maxRetries, Duration.ofSeconds(5))
                        .filter(ex -> !(ex instanceof WebClientResponseException we
                            && we.getStatusCode().is4xxClientError()))
                        .doBeforeRetry(sig -> {
                        log.warn("[NimAdapter] Retrying — model={} attempt={} error={}",
                            model, sig.totalRetries() + 1, sig.failure().getMessage());
                        })
                        : Retry.max(0))
                    .block();

            if (rawResponse == null || rawResponse.isBlank()) {
                throw new RuntimeException("Empty response from NIM — model=" + model);
            }

            JsonNode message = objectMapper.readTree(rawResponse).path("choices").get(0).path("message");

            List<ToolExecutionRequest> toolExecutionRequests = extractToolCalls(message);
            if (!toolExecutionRequests.isEmpty()) {
                log.info("[NimAdapter] chat DONE — model={} toolCalls={}", model, toolExecutionRequests.size());
                return ChatResponse.builder()
                        .aiMessage(AiMessage.from(toolExecutionRequests))
                        .build();
            }

            String content = extractContent(message);

            // Strip markdown code fences (```json ... ```) that some models wrap around JSON
            content = content.strip();
            if (content.startsWith("```")) {
                content = content.replaceAll("(?s)^```(?:json)?\\s*", "")
                                 .replaceAll("(?s)```\\s*$", "")
                                 .strip();
            }

            if (content.isBlank()) {
                log.warn("[NimAdapter] Both content and reasoning_content are blank — model={}", model);
            }

            log.info("[NimAdapter] chat DONE — model={} contentLen={}", model, content.length());

            return ChatResponse.builder()
                    .aiMessage(AiMessage.from(content))
                    .build();

        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            if (cause instanceof WebClientResponseException we) {
                if (we.getStatusCode().is5xxServerError() || we.getStatusCode().value() == 429) {
                    log.warn("[NimAdapter] FAILED permanently — model={} status={} body={}",
                            model,
                            we.getStatusCode().value(),
                            we.getResponseBodyAsString());
                } else {
                    log.error("[NimAdapter] FAILED permanently — model={} status={} body={}",
                            model,
                            we.getStatusCode().value(),
                            we.getResponseBodyAsString());
                }
            } else {
                log.error("[NimAdapter] FAILED permanently — model={} error={}", model, e.getMessage());
            }
            throw new RuntimeException("NIM call failed — model=" + model, e);
        }
    }

    private String extractContent(JsonNode message) {
        JsonNode contentNode = message.get("content");
        if (contentNode != null && !contentNode.isNull()) {
            String content = contentNode.asText("").trim();
            if (!content.isBlank()) {
                return content;
            }
        }

        JsonNode reasoningNode = message.get("reasoning_content");
        if (reasoningNode != null && !reasoningNode.isNull()) {
            String reasoning = reasoningNode.asText("").trim();
            if (!reasoning.isBlank()) {
                log.debug("[NimAdapter] Using reasoning_content fallback — model={}", model);
                return reasoning;
            }
        }

        return "";
    }

    private List<ToolExecutionRequest> extractToolCalls(JsonNode message) {
        JsonNode toolCalls = message.get("tool_calls");
        if (toolCalls == null || !toolCalls.isArray() || toolCalls.isEmpty()) {
            return List.of();
        }

        List<ToolExecutionRequest> requests = new ArrayList<>();
        for (JsonNode toolCall : toolCalls) {
            JsonNode function = toolCall.path("function");
            String id = toolCall.hasNonNull("id") ? toolCall.get("id").asText() : UUID.randomUUID().toString();
            requests.add(ToolExecutionRequest.builder()
                    .id(id)
                    .name(function.path("name").asText(""))
                    .arguments(function.path("arguments").asText("{}"))
                    .build());
        }
        return requests;
    }

    private Map<String, Object> toNimMessage(ChatMessage msg) {
        Map<String, Object> map = new LinkedHashMap<>();

        if (msg instanceof SystemMessage sm) {
            map.put("role", "system");
            map.put("content", sm.text());
        } else if (msg instanceof UserMessage um) {
            map.put("role", "user");
            map.put("content", um.singleText());
        } else if (msg instanceof AiMessage am) {
            map.put("role", "assistant");
            map.put("content", am.text());
            if (am.hasToolExecutionRequests()) {
                map.put("tool_calls", am.toolExecutionRequests().stream()
                        .map(this::toNimToolCall)
                        .toList());
            }
        } else if (msg instanceof ToolExecutionResultMessage trm) {
            map.put("role", "tool");
            map.put("tool_call_id", trm.id());
            map.put("content", trm.text());
        } else {
            map.put("role", "user");
            map.put("content", "");
        }

        return map;
    }

    private Map<String, Object> toNimToolCall(ToolExecutionRequest request) {
        Map<String, Object> function = new LinkedHashMap<>();
        function.put("name", request.name());
        function.put("arguments", request.arguments());

        Map<String, Object> toolCall = new LinkedHashMap<>();
        toolCall.put("id", request.id());
        toolCall.put("type", "function");
        toolCall.put("function", function);
        return toolCall;
    }

    private Map<String, Object> toNimTool(ToolSpecification spec) {
        Map<String, Object> function = new LinkedHashMap<>();
        function.put("name", spec.name());
        function.put("description", spec.description());
        // LangChain4j leaves parameters() null for no-arg tool methods rather than an empty
        // schema — toJsonSchema treats null the same as an empty object schema.
        function.put("parameters", toJsonSchema(spec.parameters()));

        Map<String, Object> tool = new LinkedHashMap<>();
        tool.put("type", "function");
        tool.put("function", function);
        return tool;
    }

    /** Converts LangChain4j's tool-parameter schema into the plain OpenAI-style JSON Schema map NIM expects. */
    private Object toJsonSchema(JsonSchemaElement schema) {
        if (schema == null) return Map.of("type", "object", "properties", Map.of());
        if (schema instanceof JsonObjectSchema obj) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("type", "object");
            if (obj.description() != null) map.put("description", obj.description());
            Map<String, Object> properties = new LinkedHashMap<>();
            obj.properties().forEach((name, propSchema) -> properties.put(name, toJsonSchema(propSchema)));
            map.put("properties", properties);
            map.put("required", obj.required() != null ? obj.required() : List.of());
            return map;
        }
        if (schema instanceof JsonStringSchema s) return leafSchema("string", s.description());
        if (schema instanceof JsonIntegerSchema s) return leafSchema("integer", s.description());
        if (schema instanceof JsonNumberSchema s) return leafSchema("number", s.description());
        if (schema instanceof JsonBooleanSchema s) return leafSchema("boolean", s.description());
        if (schema instanceof JsonArraySchema s) {
            Map<String, Object> map = new LinkedHashMap<>(leafSchema("array", s.description()));
            map.put("items", toJsonSchema(s.items()));
            return map;
        }
        if (schema instanceof JsonEnumSchema s) {
            Map<String, Object> map = new LinkedHashMap<>(leafSchema("string", s.description()));
            map.put("enum", s.enumValues());
            return map;
        }
        // Fallback for schema kinds we don't expect from simple tool methods (e.g. oneOf/$ref).
        return leafSchema("object", schema.description());
    }

    private Map<String, Object> leafSchema(String type, String description) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("type", type);
        if (description != null) map.put("description", description);
        return map;
    }
}
