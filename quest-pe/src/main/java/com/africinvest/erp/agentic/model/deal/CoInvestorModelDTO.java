package com.africinvest.erp.agentic.model.deal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CoInvestorModelDTO {
    private String name;
    private Double amount;
    private String currency;
    private String instrument;
    private String sourcedBy;
    private boolean invited;
    private boolean made;
    private boolean declined;
}
