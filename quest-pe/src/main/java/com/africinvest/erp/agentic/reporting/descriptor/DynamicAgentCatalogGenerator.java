package com.africinvest.erp.agentic.reporting.descriptor;

import com.africinvest.erp.agentic.agent.AgentName;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Generates agent capability descriptions dynamically from tool @Tool annotations.
 *
 * <p>Reflects on each agent's tool interface(s), extracts @Tool method descriptions,
 * and formats them into a capabilities list for the outline prompt.
 * This eliminates hardcoded catalog strings and keeps capabilities in sync with actual tools.
 */
@Slf4j
@Component
public class DynamicAgentCatalogGenerator {

    private final AgentToolRegistry toolRegistry;
    private final Map<AgentName, String> descriptions;

    public DynamicAgentCatalogGenerator(AgentToolRegistry toolRegistry) {
        this.toolRegistry = toolRegistry;
        this.descriptions = new LinkedHashMap<>();
        this.generateCatalog();
    }

    /**
     * Generates the full catalog by reflecting on tool classes.
     */
    private void generateCatalog() {
        for (AgentName agent : AgentName.values()) {
            String description = generateAgentDescription(agent);
            descriptions.put(agent, description);
            log.info("Generated capabilities for agent {}", agent);
        }
    }

    /**
     * Generates a formatted description for a single agent.
     */
    private String generateAgentDescription(AgentName agent) {
        StringBuilder sb = new StringBuilder();

        // Add agent summary
        sb.append(toolRegistry.getAgentSummary(agent)).append("\n");

        // Extract tool capabilities
        List<String> capabilities = extractCapabilities(agent);
        if (!capabilities.isEmpty()) {
            sb.append("Capabilities (only propose sections covered by these):\n");
            for (String capability : capabilities) {
                sb.append("  - ").append(capability).append("\n");
            }
        }

        // Add routing notes if any
        String routingNotes = toolRegistry.getRoutingNotes(agent);
        if (routingNotes != null && !routingNotes.isBlank()) {
            sb.append("Routing notes:\n");
            sb.append("  - ").append(routingNotes).append("\n");
        }

        return sb.toString().trim();
    }

    /**
     * Extracts @Tool descriptions from the agent's tool class(es).
     */
    private List<String> extractCapabilities(AgentName agent) {
        Class<?>[] toolClasses = toolRegistry.getToolClasses(agent);
        List<String> capabilities = new ArrayList<>();

        for (Class<?> toolClass : toolClasses) {
            for (Method method : toolClass.getDeclaredMethods()) {
                Tool annotation = method.getAnnotation(Tool.class);
                if (annotation != null && annotation.description() != null && !annotation.description().isBlank()) {
                    String desc = annotation.description();
                    // Capitalize first letter and ensure it ends with period
                    desc = Character.toUpperCase(desc.charAt(0)) + desc.substring(1);
                    if (!desc.endsWith(".")) desc += ".";
                    capabilities.add(desc);
                }
            }
        }

        return capabilities;
    }

    /**
     * Returns the full formatted catalog (all agent descriptions joined).
     */
    public String formatForOutlinePrompt() {
        return descriptions.values().stream()
                .collect(Collectors.joining("\n\n"));
    }

    /**
     * Returns comma-separated list of legal agent names.
     */
    public String agentNamesCsv() {
        return Arrays.stream(AgentName.values())
                .map(Enum::name)
                .collect(Collectors.joining(", "));
    }

    /**
     * Returns set of valid agent names.
     */
    public Set<String> agentNames() {
        return Arrays.stream(AgentName.values())
                .map(Enum::name)
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Returns the description for a single agent (for inspection/debugging).
     */
    public String getAgentDescription(AgentName agent) {
        return descriptions.get(agent);
    }
}
