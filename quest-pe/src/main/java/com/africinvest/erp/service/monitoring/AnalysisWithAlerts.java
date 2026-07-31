package com.africinvest.erp.service.monitoring;

import com.africinvest.erp.dto.monitoring.MonitoringAnalysisDTO;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AnalysisWithAlerts {

    private final MonitoringAnalysisDTO analysis;
    private final List<Alert> alerts;

    /**
     * Used by Jackson to deserialize the flat model response.
     * SWOT fields use LenientStringListDeserializer because the model sometimes
     * returns them as a plain string instead of a JSON array.
     */
    @JsonCreator
    public AnalysisWithAlerts(
            @JsonProperty("analysis")               String          analysis,
            @JsonProperty("strengths")
            @JsonDeserialize(using = LenientStringListDeserializer.class)
                                                     List<String>    strengths,
            @JsonProperty("weaknesses")
            @JsonDeserialize(using = LenientStringListDeserializer.class)
                                                     List<String>    weaknesses,
            @JsonProperty("opportunities")
            @JsonDeserialize(using = LenientStringListDeserializer.class)
                                                     List<String>    opportunities,
            @JsonProperty("threats")
            @JsonDeserialize(using = LenientStringListDeserializer.class)
                                                     List<String>    threats,
            @JsonProperty("risk_level")              String          riskLevel,
            @JsonProperty("confidence_explanation")  String          confidenceExplanation,
            @JsonProperty("alerts")                  List<Alert>     alerts) {
        this.analysis = MonitoringAnalysisDTO.builder()
                .analysis(analysis)
                .strengths(strengths)
                .weaknesses(weaknesses)
                .opportunities(opportunities)
                .threats(threats)
                .riskLevel(riskLevel)
                .confidenceExplanation(confidenceExplanation)
                .build();
        this.alerts = alerts != null ? alerts : List.of();
    }

    /** Used by pipeline code that already has a constructed MonitoringAnalysisDTO. */
    public AnalysisWithAlerts(MonitoringAnalysisDTO analysis, List<Alert> alerts) {
        this.analysis = analysis;
        this.alerts   = alerts != null ? alerts : List.of();
    }

    public MonitoringAnalysisDTO analysis() { return analysis; }
    public List<Alert>           alerts()   { return alerts; }

    // ── Deserializer ──────────────────────────────────────────────────────────

    /**
     * Accepts either a JSON array of strings OR a plain string.
     * Plain string → single-element list.
     * Null → empty list.
     */
    static class LenientStringListDeserializer extends JsonDeserializer<List<String>> {
        @Override
        public List<String> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            if (p.currentToken() == JsonToken.VALUE_NULL) return List.of();

            if (p.currentToken() == JsonToken.START_ARRAY) {
                List<String> list = new ArrayList<>();
                while (p.nextToken() != JsonToken.END_ARRAY) {
                    list.add(p.getValueAsString());
                }
                return list;
            }

            // Model returned a plain string instead of a JSON array.
            // Split into individual bullet items so SWOT renders as multiple points,
            // not one paragraph. Split on: newlines, semicolons, or sentence boundaries
            // (period/exclamation followed by space + capital letter).
            String value = p.getValueAsString();
            if (value == null || value.isBlank()) return List.of();
            String[] parts = value.split("\\n+|(?<=[\\.!])\\s+(?=[A-Z])|;\\s*");
            return Arrays.stream(parts)
                    .map(String::strip)
                    .filter(s -> !s.isEmpty())
                    .toList();
        }
    }
}
