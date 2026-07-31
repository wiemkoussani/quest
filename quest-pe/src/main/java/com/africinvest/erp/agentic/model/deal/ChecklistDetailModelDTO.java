package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
public class ChecklistDetailModelDTO {
    private String checklistName;
    private String checklistDescription;
    private Boolean checklistActive;
    private Date submissionTime;
    private List<ChecklistSectionModelDTO> sections;
}
