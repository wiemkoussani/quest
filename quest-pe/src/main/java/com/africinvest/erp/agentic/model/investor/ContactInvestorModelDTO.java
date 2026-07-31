package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter
@Setter
public class ContactInvestorModelDTO {
    private String fundName;
    private String vehicle;
    private List<String> fundRaising;
    private List<String> acMember;
    private List<String> proxyAcMember;
    private List<String> signatory;
    private List<String> monitoring;
    private List<String> administration;
    private List<String> capitalCalls;
    private List<String> legal;
}
