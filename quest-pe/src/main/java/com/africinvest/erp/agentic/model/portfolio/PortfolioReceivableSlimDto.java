package com.africinvest.erp.agentic.model.portfolio;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
public class PortfolioReceivableSlimDto {
    private String payer;
    private String beneficiary;
    private String type;
    private String currency;
    private Double amount;
    private Boolean validated;
    private Boolean paid;
    private String invoiceDate;
    private String paymentDate;
    private String description;

    public PortfolioReceivableSlimDto() {
    }
}
