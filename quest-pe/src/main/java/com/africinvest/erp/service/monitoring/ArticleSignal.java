package com.africinvest.erp.service.monitoring;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ArticleSignal(
        String entity,
        @JsonProperty("event_type") String eventType,
        @JsonProperty("source_type") String sourceType,
        @JsonProperty("pe_relevance") String peRelevance,
        @JsonProperty("deal_size_usd")
        @JsonDeserialize(using = LenientLongDeserializer.class)
        Long dealSizeUsd,
        String counterparty,
        @JsonProperty("extracted_figures")
        @JsonDeserialize(using = LenientStringOrArrayDeserializer.class)
        String extractedFigures,
        @JsonProperty("key_signal") String keySignal,
        @JsonProperty("article_title") String articleTitle
) {
    static class LenientLongDeserializer extends JsonDeserializer<Long> {
        @Override
        public Long deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            if (p.currentToken() == JsonToken.VALUE_NULL) return null;
            if (p.currentToken() == JsonToken.VALUE_NUMBER_INT) return p.getLongValue();
            if (p.currentToken() == JsonToken.VALUE_NUMBER_FLOAT) return Math.round(p.getDoubleValue());
            String value = p.getValueAsString();
            if (value == null || value.isBlank()) return null;
            try {
                return Long.parseLong(value.trim());
            } catch (NumberFormatException e) {
                try {
                    return Math.round(Double.parseDouble(value.trim()));
                } catch (NumberFormatException e2) {
                    return null;
                }
            }
        }
    }

    static class LenientStringOrArrayDeserializer extends JsonDeserializer<String> {
        @Override
        public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            if (p.currentToken() == JsonToken.START_ARRAY) {
                List<String> items = new ArrayList<>();
                while (p.nextToken() != JsonToken.END_ARRAY) {
                    items.add(p.getValueAsString());
                }
                return items.isEmpty() ? "[]" : "[" + String.join(", ", items) + "]";
            }
            return p.getValueAsString();
        }
    }
}
