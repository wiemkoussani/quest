package com.africinvest.erp.agentic.model.visualization;

import com.fasterxml.jackson.databind.ObjectMapper;

public class VisualizationMetaConverter {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static String toJson(FormattedContent meta) {
        if (meta == null) return null;
        try {
            return mapper.writeValueAsString(meta);
        } catch (Exception e) {
            return null;
        }
    }

    public static FormattedContent fromJson(String json) {
        if (json == null || json.isBlank()) return null;
        try {
            return mapper.readValue(json, FormattedContent.class);
        } catch (Exception e) {
            return null;
        }
    }
}