package com.africinvest.erp.dto.ai.chart;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChartGenerationResponse {

    private Map<String, Object> chart;
    private ChartExplanation explanation;
}
