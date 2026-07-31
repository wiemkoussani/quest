package com.africinvest.erp.agentic.model.deal;

import com.africinvest.erp.enumerations.InvoiceStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FeesModelDTO {

    private String advisorName;

    private String scopeOfServices;

    private String classification;

    private Double approvedBudgetInLcy;

    private Double paid;

    private InvoiceStatusEnum amountToBeReInvoiced;
}
