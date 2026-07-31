package com.africinvest.erp.agentic.model.deal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class DealMetricInfoModelDTO {
    private String dealCurrency;
    private String companyCurrency;
    private String firstFundCurrency;
    private String secondFundCurrency;
    private Date companyClosingDate;
}
