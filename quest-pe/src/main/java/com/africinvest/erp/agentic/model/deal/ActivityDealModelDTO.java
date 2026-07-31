package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ActivityDealModelDTO {

    private Long introducedDate;
    private List<String> externalParticipants;
    private List<String> internalParticipants;
    private List<String> relatedTo;
    private String type;
    private String subject;
    private String notes;
}
