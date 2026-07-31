package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
@Getter
@Setter

public class CommitteeMeetingModelDTO {
    private String committeeType;
    private Date date;
    private String committeeLocation;
    private String fund;
    private List<String> deals;
}
