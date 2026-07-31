package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
@Getter@Setter

public class FollowUpSummaryModelDTO {
    private String name;
    private String description;
    private Date dueDate;
    private String statusValue;

    private String activitySubject;
    private String activityType;

    private List<String> relatedToNames;
    private List<String> responsibleNames;
    private List<String> documentNames;
}
