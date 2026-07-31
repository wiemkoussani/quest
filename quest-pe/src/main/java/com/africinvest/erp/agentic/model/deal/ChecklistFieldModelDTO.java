package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ChecklistFieldModelDTO {
    private String label;
    private String fieldType;
    private String value;
    private String comment;
    private List<String> documentNames;
}
