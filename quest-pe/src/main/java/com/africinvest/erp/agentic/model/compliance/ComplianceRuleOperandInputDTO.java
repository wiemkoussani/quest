package com.africinvest.erp.agentic.model.compliance;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class ComplianceRuleOperandInputDTO {

    private String fieldName;
    private String operatorName;
    private List<Object> values;
    private String nextOperandOperation;
    private String collectionOperator;
}
