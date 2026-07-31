package com.africinvest.erp.dto.ai.chart;

import lombok.*;

import java.util.List;
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ChartExplanation {
    private String company;
    private String category;
    private List<String> periods;
    private String reasoning;
}
