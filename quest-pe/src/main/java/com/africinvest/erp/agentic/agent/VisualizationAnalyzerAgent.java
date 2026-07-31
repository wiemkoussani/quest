package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.AgentPrompt;
import com.africinvest.erp.agentic.coordinator.ChunkWithIntent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

//@Component
//public class VisualizationAnalyzerAgent {
//
//    private final ChatClient analyzerChatClient;
//    private final ObjectMapper objectMapper = new ObjectMapper();

//    public VisualizationAnalyzerAgent(
//            @Qualifier("formatterChatClient") ChatClient analyzerChatClient) {
//        this.analyzerChatClient = analyzerChatClient;
//    }
//
//    public String analyze(String plainText, String userMessage) {
//        if (plainText == null || plainText.isBlank()) {
//            return "{\"sections\":[{\"type\":\"paragraph\",\"text\":\"No response available.\"}],\"suggestions\":[]}";
//        }
//        try {
//            // Step 1 — detect intent from user message
//            boolean needsChart = false;
//            boolean needsDiagram = false;
//
//            try {
//                String intentJson = call(AgentPrompt.INTENT_PROMPT, userMessage);
//                JsonNode intent = objectMapper.readTree(clean(intentJson));
//                needsChart = intent.path("needsChart").asBoolean(false);
//                needsDiagram = intent.path("needsDiagram").asBoolean(false);
//            } catch (Exception ignored) {}
//
//            // Step 2 — run structure always, chart/diagram only if needed — all in parallel
//            CompletableFuture<String> structureFuture = CompletableFuture
//                    .supplyAsync(() -> call(AgentPrompt.STRUCTURE_PROMPT, plainText));
//
//            CompletableFuture<String> chartFuture = needsChart
//                    ? CompletableFuture.supplyAsync(() -> call(AgentPrompt.CHART_PROMPT, plainText))
//                    : CompletableFuture.completedFuture(null);
//
//            CompletableFuture<String> diagramFuture = needsDiagram
//                    ? CompletableFuture.supplyAsync(() -> call(AgentPrompt.DIAGRAM_PROMPT, plainText))
//                    : CompletableFuture.completedFuture(null);
//
//            CompletableFuture.allOf(structureFuture, chartFuture, diagramFuture).join();
//
//            // Step 3 — merge results
//            String structureJson = clean(structureFuture.get());
//            ObjectNode result = (ObjectNode) objectMapper.readTree(structureJson);
//            ArrayNode sections = (ArrayNode) result.get("sections");
//
//            if (needsChart && chartFuture.get() != null) {
//                try {
//                    JsonNode chartNode = objectMapper.readTree(clean(chartFuture.get()));
//                    ObjectNode chartSection = objectMapper.createObjectNode();
//                    chartSection.put("type", "chart");
//                    chartSection.set("chartType",   chartNode.get("chartType"));
//                    chartSection.set("chartTitle",  chartNode.get("chartTitle"));
//                    chartSection.set("labels",      chartNode.get("labels"));
//                    chartSection.set("values",      chartNode.get("values"));
//                    sections.add(chartSection);
//                } catch (Exception ignored) {}
//            }
//
//            if (needsDiagram && diagramFuture.get() != null) {
//                try {
//                    JsonNode diagramNode = objectMapper.readTree(clean(diagramFuture.get()));
//                    ObjectNode diagramSection = objectMapper.createObjectNode();
//                    diagramSection.put("type", "diagram");
//                    diagramSection.set("diagramType",       diagramNode.get("diagramType"));
//                    diagramSection.set("mermaidDefinition", diagramNode.get("mermaidDefinition"));
//                    sections.add(diagramSection);
//                } catch (Exception ignored) {}
//            }
//
//            return objectMapper.writeValueAsString(result);
//
//        } catch (Exception e) {
//            return "{\"sections\":[{\"type\":\"paragraph\",\"text\":\"%s\"}],\"suggestions\":[]}"
//                    .formatted(plainText);
//        }
//    }
//
//    private String call(String systemPrompt, String userMessage) {
//        return analyzerChatClient
//                .prompt()
//                .system(systemPrompt)
//                .user(userMessage)
//                .call()
//                .content();
//    }
//
//    private String clean(String json) {
//        if (json == null) return "{}";
//        return json.replaceAll("```json", "").replaceAll("```", "").trim();
//    }
//}

@Component
public class VisualizationAnalyzerAgent {

    private static final int MAX_FORMATTER_INPUT_CHARS = 12_000;

    private final ChatClient analyzerChatClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Executor agentTaskExecutor;

    public VisualizationAnalyzerAgent(
            @Qualifier("formatterChatClient") ChatClient analyzerChatClient , @Qualifier("agentTaskExecutor") Executor agentTaskExecutor )
    {
        this.analyzerChatClient = analyzerChatClient;
        this.agentTaskExecutor  = agentTaskExecutor;
    }

    public String analyze(List<ChunkWithIntent> chunks, String userMessage) {
        if (chunks == null || chunks.isEmpty()) {
            return "{\"sections\":[{\"type\":\"paragraph\",\"text\":\"No response available.\"}],\"suggestions\":[]}";
        }

        boolean anyVisual = chunks.stream().anyMatch(c -> c.needsChart() || c.needsDiagram());

        // ── FAST PATH: no visuals → combine all into one STRUCTURE_PROMPT call ──
        if (!anyVisual) {
            if (chunks.size() == 1 && isAlreadyFormattedContent(chunks.get(0).toolResult())) {
                System.out.println("[VisualizationAnalyzerAgent] fast path: single pre-formatted chunk, skipping LLM");
                return limitSuggestions(chunks.get(0).toolResult());
            }

            String combined = chunks.stream()
                    .map(c -> sanitizeAgentText(c.toolResult()))
                    .collect(Collectors.joining("\n\n"));

            System.out.println("[VisualizationAnalyzerAgent] fast path: no visuals, single LLM call");
            try {
                String json = clean(call(AgentPrompt.STRUCTURE_PROMPT, combined));
                objectMapper.readTree(json);
                return limitSuggestions(json);
            } catch (Exception e) {
                System.err.println("[VisualizationAnalyzerAgent] fast path failed: " + e.getMessage());
                return "{\"sections\":[{\"type\":\"paragraph\",\"text\":\""
                        + combined.replace("\"", "\\\"")
                        + "\"}],\"suggestions\":[]}";
            }
        }

        // ── SLOW PATH: group chunks by prompt type → one LLM call per group ───
        System.out.println("[VisualizationAnalyzerAgent] slow path chunks count: " + chunks.size());

        try {
            // Group chunks by their resolved prompt — non-visual chunks merge together
            Map<String, List<ChunkWithIntent>> grouped = new LinkedHashMap<>();
            for (ChunkWithIntent chunk : chunks) {
                String prompt = selectPrompt(chunk);
                grouped.computeIfAbsent(prompt, k -> new ArrayList<>()).add(chunk);
            }

            System.out.println("[VisualizationAnalyzerAgent] slow path groups: " +
                    grouped.entrySet().stream()
                            .map(e -> e.getKey().substring(0, Math.min(20, e.getKey().length()))
                                    + " → " + e.getValue().size() + " chunk(s)")
                            .collect(Collectors.joining(", ")));

            // One CompletableFuture per group
            List<CompletableFuture<String>> futures = grouped.entrySet().stream()
                    .map(entry -> CompletableFuture.supplyAsync(() -> {
                        String prompt = entry.getKey();
                        List<ChunkWithIntent> group = entry.getValue();

                        // If single pre-formatted chunk with no visuals, skip LLM
                        if (group.size() == 1
                                && isAlreadyFormattedContent(group.get(0).toolResult())
                                && !group.get(0).needsChart()
                                && !group.get(0).needsDiagram()) {
                            System.out.println("[VisualizationAnalyzerAgent] group already FormattedContent, skipping LLM");
                            return group.get(0).toolResult();
                        }

                        String combined = group.stream()
                                .map(c -> sanitizeAgentText(c.toolResult()))
                                .collect(Collectors.joining("\n\n"));

                        System.out.println("[VisualizationAnalyzerAgent] calling LLM for group size="
                                + group.size() + " prompt=" + prompt.substring(0, Math.min(20, prompt.length())));

                        return clean(call(prompt, combined));
                    }, agentTaskExecutor))
                    .toList();

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            ArrayNode allSections    = objectMapper.createArrayNode();
            ArrayNode allSuggestions = objectMapper.createArrayNode();

            for (int i = 0; i < futures.size(); i++) {
                try {
                    String json = futures.get(i).get();
                    System.out.println("[VisualizationAnalyzerAgent] group[" + i + "] result: " +
                            json.substring(0, Math.min(120, json.length())));

                    JsonNode node = objectMapper.readTree(json);

                    if (!node.path("sections").isArray()) continue;

                    node.path("sections").forEach(allSections::add);

                    // Chart
                    JsonNode chartNode = node.path("chart");
                    if (!chartNode.isNull() && !chartNode.isMissingNode()) {
                        ObjectNode chartSection = objectMapper.createObjectNode();
                        chartSection.put("type",       "chart");
                        chartSection.set("chartType",  chartNode.get("chartType"));
                        chartSection.set("chartTitle", chartNode.get("chartTitle"));
                        chartSection.set("labels",     chartNode.get("labels"));
                        chartSection.set("values",     chartNode.get("values"));
                        allSections.add(chartSection);
                    }

                    // Diagram
                    JsonNode diagramNode = node.path("diagram");
                    if (!diagramNode.isNull() && !diagramNode.isMissingNode()) {
                        ObjectNode diagramSection = objectMapper.createObjectNode();
                        diagramSection.put("type",              "diagram");
                        diagramSection.put("diagramTitle",      diagramNode.path("diagramTitle").asText(""));
                        diagramSection.set("diagramType",       diagramNode.get("diagramType"));
                        diagramSection.set("mermaidDefinition", diagramNode.get("mermaidDefinition"));
                        allSections.add(diagramSection);
                    }

                    // Suggestions (cap at 3 total)
                    if (allSuggestions.size() < 3) {
                        for (JsonNode s : node.path("suggestions")) {
                            if (allSuggestions.size() >= 3) break;
                            allSuggestions.add(s);
                        }
                    }

                } catch (Exception e) {
                    System.err.println("[VisualizationAnalyzerAgent] failed group[" + i + "]: " + e.getMessage());
                }
            }

            ObjectNode merged = objectMapper.createObjectNode();
            merged.set("sections",    allSections);
            merged.set("suggestions", allSuggestions);
            return objectMapper.writeValueAsString(merged);

        } catch (Exception e) {
            System.err.println("[VisualizationAnalyzerAgent] analyze failed: " + e.getMessage());
            return "{\"sections\":[{\"type\":\"paragraph\",\"text\":\""
                    + chunks.stream().map(ChunkWithIntent::toolResult).collect(Collectors.joining(" "))
                    + "\"}],\"suggestions\":[]}";
        }
    }
    private String buildFromChunk(ChunkWithIntent chunk) {
        // Skip LLM if already FormattedContent and no chart/diagram needed
        if (isAlreadyFormattedContent(chunk.toolResult())
                && !chunk.needsChart()
                && !chunk.needsDiagram()) {
            System.out.println("[VisualizationAnalyzerAgent] chunk is already FormattedContent, skipping LLM");
            return chunk.toolResult();
        }

        try {
            String json = clean(call(selectPrompt(chunk), chunk.toolResult()));
            System.out.println("[VisualizationAnalyzerAgent] single chunk result: " +
                    json.substring(0, Math.min(120, json.length())));

            JsonNode node      = objectMapper.readTree(json);
            ArrayNode sections = objectMapper.createArrayNode();
            node.path("sections").forEach(sections::add);

            // Chart
            JsonNode chartNode = node.path("chart");
            if (!chartNode.isNull() && !chartNode.isMissingNode()) {
                ObjectNode chartSection = objectMapper.createObjectNode();
                chartSection.put("type",       "chart");
                chartSection.set("chartType",  chartNode.get("chartType"));
                chartSection.put("chartTitle", chartNode.path("chartTitle").asText(""));
                chartSection.set("labels",     chartNode.get("labels"));
                chartSection.set("values",     chartNode.get("values"));
                sections.add(chartSection);
            }

            // Diagram
            JsonNode diagramNode = node.path("diagram");
            if (!diagramNode.isNull() && !diagramNode.isMissingNode()) {
                ObjectNode diagramSection = objectMapper.createObjectNode();
                diagramSection.put("type",              "diagram");
                diagramSection.put("diagramTitle",      diagramNode.path("diagramTitle").asText(""));
                diagramSection.set("diagramType",       diagramNode.get("diagramType"));
                diagramSection.set("mermaidDefinition", diagramNode.get("mermaidDefinition"));
                sections.add(diagramSection);
            }

            ObjectNode result = objectMapper.createObjectNode();
            result.set("sections",    sections);
            result.set("suggestions", node.path("suggestions"));
            return limitSuggestions(objectMapper.writeValueAsString(result));

        } catch (Exception e) {
            System.err.println("[VisualizationAnalyzerAgent] buildFromChunk failed: " + e.getMessage());
            return "{\"sections\":[],\"suggestions\":[]}";
        }
    }

    private String fixMismatchedClosers(String json) {
        char[] chars = json.toCharArray();
        java.util.Deque<Character> stack = new java.util.ArrayDeque<>();
        boolean inString = false, escaped = false;

        for (int i = 0; i < chars.length; i++) {
            char c = chars[i];

            if (escaped)               { escaped = false; continue; }
            if (c == '\\' && inString) { escaped = true;  continue; }
            if (c == '"')              { inString = !inString; continue; }
            if (inString)              continue;

            if (c == '{' || c == '[') {
                stack.push(c);
            } else if (c == '}' || c == ']') {
                if (stack.isEmpty()) continue;
                char expected = stack.peek() == '{' ? '}' : ']';
                if (c != expected) {
                    chars[i] = expected;
                }
                stack.pop();
            }
        }

        return new String(chars);
    }
    private boolean isAlreadyFormattedContent(String json) {
        try {
            JsonNode node = objectMapper.readTree(json);
            return node.has("sections") && node.get("sections").isArray();
        } catch (Exception e) {
            return false;
        }
    }

    private String selectPrompt(ChunkWithIntent chunk) {
        if (chunk.needsChart() && chunk.needsDiagram()) return AgentPrompt.STRUCTURE_CHART_DIAGRAM_PROMPT;
        if (chunk.needsChart())                          return AgentPrompt.STRUCTURE_CHART_PROMPT;
        if (chunk.needsDiagram())                        return AgentPrompt.STRUCTURE_DIAGRAM_PROMPT;
        return AgentPrompt.STRUCTURE_PROMPT;
    }

    private String call(String systemPrompt, String userMessage) {
        String input = userMessage;
        if (input != null && input.length() > MAX_FORMATTER_INPUT_CHARS) {
            input = input.substring(0, MAX_FORMATTER_INPUT_CHARS)
                    + "\n\n[truncated for formatter — full agent output was "
                    + userMessage.length() + " chars]";
        }
        try {
            String content = analyzerChatClient
                    .prompt()
                    .system(systemPrompt)
                    .user(input)
                    .call()
                    .content();
            return content != null ? content : "{}";
        } catch (Exception e) {
            System.err.println("[VisualizationAnalyzerAgent] LLM call failed: " + e.getMessage());
            return "{\"sections\":[{\"type\":\"paragraph\",\"text\":\""
                    + (input != null ? input.replace("\"", "\\\"").substring(0, Math.min(500, input.length())) : "")
                    + "\"}],\"suggestions\":[]}";
        }
    }

    private String stripReasoningPreamble(String raw) {
        if (raw == null) return "";
        String thinkTag = "think";
        String s = raw;
        // Qwen3 / Groq reasoning blocks before JSON
        s = s.replaceAll("(?s)<" + thinkTag + ">.*?</" + thinkTag + ">", "");
        s = s.replaceAll("(?s)<think>.*?</think>", "");
        return s.trim();
    }

    private String sanitizeAgentText(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        // Agents sometimes emit XML-style suggestion blocks; formatter expects plain text + JSON output
        return text
                .replaceAll("(?is)<suggestions>\\s*", "\n\"suggestions\": ")
                .replaceAll("(?is)\\s*</suggestions>", "")
                .trim();
    }

    private String clean(String json) {
        if (json == null) return "{}";
        String cleaned = stripReasoningPreamble(json)
                .replaceAll("(?s)```json", "")
                .replaceAll("```", "")
                .trim();

        int jsonStart = cleaned.indexOf('{');
        if (jsonStart > 0) {
            cleaned = cleaned.substring(jsonStart);
        }

        if (cleaned.startsWith("[")) {
            cleaned = "{\"sections\":" + cleaned + ",\"suggestions\":[]}";
        }

        // Fix scientific notation
        StringBuffer sb = new StringBuffer();
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(\\d+\\.?\\d*)[Ee]([+-]?\\d+)")
                .matcher(cleaned);
        while (m.find()) {
            try {
                m.appendReplacement(sb, new java.math.BigDecimal(m.group()).toPlainString());
            } catch (Exception e) {
                m.appendReplacement(sb, m.group());
            }
        }
        m.appendTail(sb);
        cleaned = sb.toString();

        // Fix invalid escape sequences
        cleaned = fixInvalidEscapes(cleaned);

        // Fix literal control characters inside strings (\n \r \t etc.)
        cleaned = fixControlCharsInStrings(cleaned);

        // Try parsing as-is first
        try {
            objectMapper.readTree(cleaned);
            return cleaned;
        } catch (Exception e) {
            // Step 1 — close unclosed string
            cleaned = closeUnclosedString(cleaned);
            // Step 2 — remove dangling incomplete field
            cleaned = removeIncompleteLastField(cleaned);
            // Step 3 — fix bare objects
            cleaned = fixBareObjects(cleaned);
            // Step 4 — fix mismatched + missing brackets
            cleaned = balanceBrackets(cleaned);
        }

        return cleaned;
    }

    private String fixControlCharsInStrings(String json) {
        StringBuilder result = new StringBuilder();
        boolean inString = false, escaped = false;

        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);

            if (escaped) {
                escaped = false;
                result.append(c);
                continue;
            }

            if (c == '\\' && inString) {
                escaped = true;
                result.append(c);
                continue;
            }

            if (c == '"') {
                inString = !inString;
                result.append(c);
                continue;
            }

            if (inString) {
                // Replace literal control characters with their escaped equivalents
                switch (c) {
                    case '\n' -> result.append("\\n");
                    case '\r' -> result.append("\\r");
                    case '\t' -> result.append("\\t");
                    case '\b' -> result.append("\\b");
                    case '\f' -> result.append("\\f");
                    default -> {
                        if (c < 0x20) {
                            // Other control chars → unicode escape
                            result.append(String.format("\\u%04x", (int) c));
                        } else {
                            result.append(c);
                        }
                    }
                }
                continue;
            }

            result.append(c);
        }

        return result.toString();
    }

    private String fixBareObjects(String json) {
        // Remove bare { or [ appearing where a field key is expected inside an object
        // Pattern: after a comma or after opening {, a { or [ appears without a preceding "key":
        // e.g.  { "a": 1, { "b": 2 } }  →  { "a": 1 }
        StringBuilder result = new StringBuilder();
        boolean inString = false, escaped = false;
        int depth = 0;
        boolean expectKey = false; // true when we're inside an object and expecting a "key"

        java.util.Deque<Boolean> isObject = new java.util.ArrayDeque<>(); // true=object, false=array

        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);

            if (escaped)               { escaped = false; result.append(c); continue; }
            if (c == '\\' && inString) { escaped = true;  result.append(c); continue; }
            if (c == '"')              { inString = !inString; result.append(c); continue; }
            if (inString)              { result.append(c); continue; }

            if (c == '{') {
                // Check if we're inside an object and this { appears where a key is expected
                if (!isObject.isEmpty() && isObject.peek() && expectKey) {
                    // Skip forward until matching closing }
                    int skip = 1;
                    i++;
                    while (i < json.length() && skip > 0) {
                        char s = json.charAt(i);
                        if (s == '{' || s == '[') skip++;
                        else if (s == '}' || s == ']') skip--;
                        i++;
                    }
                    i--; // back one so the loop increment lands correctly
                    // Also consume any trailing comma
                    int j = i + 1;
                    while (j < json.length() && Character.isWhitespace(json.charAt(j))) j++;
                    if (j < json.length() && json.charAt(j) == ',') i = j;
                    continue;
                }
                isObject.push(true);
                expectKey = true;
                depth++;
                result.append(c);
            } else if (c == '[') {
                isObject.push(false);
                expectKey = false;
                depth++;
                result.append(c);
            } else if (c == '}') {
                if (!isObject.isEmpty()) isObject.pop();
                expectKey = !isObject.isEmpty() && isObject.peek();
                depth--;
                result.append(c);
            } else if (c == ']') {
                if (!isObject.isEmpty()) isObject.pop();
                expectKey = !isObject.isEmpty() && isObject.peek();
                depth--;
                result.append(c);
            } else if (c == ',') {
                expectKey = !isObject.isEmpty() && isObject.peek();
                result.append(c);
            } else if (c == ':') {
                expectKey = false;
                result.append(c);
            } else {
                if (!Character.isWhitespace(c)) expectKey = false;
                result.append(c);
            }
        }

        return result.toString();
    }

    private String balanceBrackets(String json) {
        json = fixMismatchedClosers(json);
        String result = json.replaceAll(",\\s*([}\\]])", "$1");

        int curly = 0, square = 0;
        boolean inString = false;
        boolean escaped  = false;

        for (char c : result.toCharArray()) {
            if (escaped) { escaped = false; continue; }
            if (c == '\\' && inString) { escaped = true; continue; }
            if (c == '"') { inString = !inString; continue; }
            if (inString) continue;

            if (c == '{') curly++;
            else if (c == '}') curly--;
            else if (c == '[') square++;
            else if (c == ']') square--;
        }

        StringBuilder fix = new StringBuilder(result);
        while (square > 0) { fix.append("]"); square--; }
        while (curly > 0)  { fix.append("}"); curly--; }
        return fix.toString();
    }

    private String fixInvalidEscapes(String json) {
        StringBuilder result = new StringBuilder();
        boolean inString = false;
        boolean escaped  = false;

        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);

            if (escaped) {
                escaped = false;
                // Valid JSON escape sequences: " \ / b f n r t u
                if (c == '"' || c == '\\' || c == '/' ||
                        c == 'b' || c == 'f'  || c == 'n' ||
                        c == 'r' || c == 't') {
                    result.append('\\').append(c);
                } else if (c == 'u') {
                    if (i + 4 < json.length() &&
                            json.substring(i + 1, i + 5).matches("[0-9a-fA-F]{4}")) {
                        result.append('\\').append(c);
                    } else {
                        result.append(c); // drop the backslash, keep the char
                    }
                } else {
                    // Invalid escape (e.g. \_ \- \. \*) — drop the backslash, keep the char
                    result.append(c);
                }
                continue;
            }

            if (c == '\\' && inString) {
                escaped = true;
                continue; // don't append yet — decide in next iteration
            }

            if (c == '"') {
                inString = !inString;
            }

            result.append(c);
        }

        return result.toString();
    }

    private String closeUnclosedString(String json) {
        boolean inString = false, escaped = false;
        for (char c : json.toCharArray()) {
            if (escaped)               { escaped = false; continue; }
            if (c == '\\' && inString) { escaped = true;  continue; }
            if (c == '"')              { inString = !inString; }
        }
        return inString ? json + "\"" : json;
    }

    private String removeIncompleteLastField(String json) {
        // Remove trailing incomplete key with no value: ,"key": or ,"key"
        return json
                .replaceAll(",?\\s*\"[^\"]+\"\\s*:\\s*$", "")
                .replaceAll(",?\\s*\"[^\"]+\"\\s*$", "")
                .trim();
    }

    private String limitSuggestions(String json) {
        try {
            JsonNode node = objectMapper.readTree(json);
            ArrayNode suggestions = objectMapper.createArrayNode();
            int count = 0;
            for (JsonNode s : node.path("suggestions")) {
                if (count >= 3) break;
                suggestions.add(s);
                count++;
            }
            ((ObjectNode) node).set("suggestions", suggestions);
            return objectMapper.writeValueAsString(node);
        } catch (Exception e) {
            return json;
        }
    }
}