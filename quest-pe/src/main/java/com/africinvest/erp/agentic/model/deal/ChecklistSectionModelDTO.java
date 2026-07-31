package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ChecklistSectionModelDTO {
    private String sectionName;
    private List<ChecklistFieldModelDTO> fields;
}
