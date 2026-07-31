package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ActivityInvestorModelDTO {

    private Date creationDate;

    private List<String> externalParticipants;

    private List<String> internalParticipants;

    private List<String> relatedTo;

    private String createdBy;

    private String type;

    private String subject;

    private String notes;
}
