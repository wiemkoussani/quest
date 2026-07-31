package com.africinvest.erp.agentic.model.event;

import com.africinvest.erp.dto.crm.ParameterModelDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class EventModelDTO {

    // Event Type
    private ParameterModelDTO eventType;

    // Subject
    private String subject;

    // Dates
    private Date startDate;
    private Date endDate;

    // Location
    private List<String> locations;

    // Fund(s)
    private Set<String> funds;

    // Internal Participation
    private List<String> internalParticipants;

    // Target Investors
    private List<String> targetInvestors;

}