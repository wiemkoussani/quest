package com.africinvest.erp.dto.committee;

import lombok.Getter;
import lombok.Setter;

@Getter@Setter

public class CommitteeMembershipModelDto {
    private String name;
    private String representing;
    private Long startDate;
    private Long endDate;
    private Boolean independant;
    private String type;
}
