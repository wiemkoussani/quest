package com.africinvest.erp.agentic.model.committee;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CommitteeMeetingMiniModelDTO {

    // from committeeMemberType.value
    private String committeeType;

    private String date;

    private String agenda;

    // from committeeLocation.value
    private String committeeLocation;

    // primary deal linked to this committee
    private String dealName;
    private String dealStatus;

    // from fund.name, avoided redundancy with deal.fundShortName
    private String fundName;

    // virtual meeting link
    private String teamsLink;

}
