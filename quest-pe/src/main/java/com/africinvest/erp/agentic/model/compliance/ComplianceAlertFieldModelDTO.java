package com.africinvest.erp.agentic.model.compliance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ComplianceAlertFieldModelDTO {
    private String name;
    private boolean mandatory;
    private List<String> options;
    private Object defaultValue;
}
