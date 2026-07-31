package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.coordinator.ChunkWithIntent;
import com.africinvest.erp.agentic.model.visualization.FormattedContent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

//@Component
//public class ResponseAggregator {
//
//    private final VisualizationAnalyzerAgent visualizationAnalyzerAgent;
//
//    public ResponseAggregator(VisualizationAnalyzerAgent visualizationAnalyzerAgent) {
//        this.visualizationAnalyzerAgent = visualizationAnalyzerAgent;
//    }
//
//    // Add userMessage parameter
//    public String aggregate(List<String> agentResponses, String userMessage) {
//        String plainText = String.join("\n\n", agentResponses);
//        System.out.println("=== PLAIN TEXT ===\n" + plainText);
//        String vizMetaJson = visualizationAnalyzerAgent.analyze(plainText, userMessage);
//        System.out.println("=== VIZ META JSON ===\n" + vizMetaJson);
//        return vizMetaJson;
//    }
//}
@Component
public class ResponseAggregator {
    private final VisualizationAnalyzerAgent visualizationAnalyzerAgent;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ResponseAggregator(VisualizationAnalyzerAgent visualizationAnalyzerAgent) {
        this.visualizationAnalyzerAgent = visualizationAnalyzerAgent;
    }

    public String aggregate(List<ChunkWithIntent> chunks, String userMessage) {
        List<ChunkWithIntent> filtered = chunks.stream()
                .filter(c -> c.toolResult() != null && !c.toolResult().isBlank())
                .sorted(Comparator.comparingInt(c ->
                        Integer.parseInt(c.taskId().replaceAll("\\D", ""))))
                .toList();

        System.out.println("=== PLAIN TEXT ===\n" +
                filtered.stream()
                        .map(ChunkWithIntent::toolResult)
                        .collect(Collectors.joining("\n\n")));

        String vizMetaJson = visualizationAnalyzerAgent.analyze(filtered, userMessage);
        System.out.println("=== VIZ META JSON ===\n" + vizMetaJson);
        return vizMetaJson;
    }
}