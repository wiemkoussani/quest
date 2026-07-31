package com.africinvest.erp.dto.ai.chart;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PeriodSelectionResponse {

    private List<String> matchedPeriods;
    private String explanation;


}