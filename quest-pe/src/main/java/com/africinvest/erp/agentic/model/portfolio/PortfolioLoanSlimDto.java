package com.africinvest.erp.agentic.model.portfolio;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
public class PortfolioLoanSlimDto {
    private String loanName;
    private Double amount;
    private Integer evaluate;
    private String type;
    private Integer duration;
    private Integer periodicity;
    private Double interests;
    private Double ratePercentage;

    public PortfolioLoanSlimDto() {
    }
}
