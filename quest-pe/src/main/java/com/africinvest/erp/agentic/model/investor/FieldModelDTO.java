package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter

public class FieldModelDTO {
    private String fieldName;
    private String frenchFieldName;
    private String fieldType;
    private boolean required;
    private String formula;
    private List<FieldOptionModelDTO> options;
    private List<FieldModelDTO> subFields;
    private List<String> values;

}
