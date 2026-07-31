package com.africinvest.erp.dto.deliverables;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MetricValueModelDto {
    private String label;
    private String value;
    private String group;
    private String template;
}