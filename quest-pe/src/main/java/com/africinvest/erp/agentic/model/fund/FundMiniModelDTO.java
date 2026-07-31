package com.africinvest.erp.agentic.model.fund;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class FundMiniModelDTO {

    // Identity / display
    private String fundName;
    // Core filtering fields
    private String fundStatus;
    private String fundType;
    private String currency;
    private List<String> regions;
    private Date inceptionDate;
    private Set<String> fundOwners;

}