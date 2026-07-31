package com.africinvest.erp.service.monitoring;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Alert(
        String type,
        String severity,
        String category,
        String title,
        String body,
        @JsonProperty("sourceField") String sourceField,
        String recommendation
) {}