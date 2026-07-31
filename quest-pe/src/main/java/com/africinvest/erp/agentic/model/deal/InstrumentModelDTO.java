package com.africinvest.erp.agentic.model.deal;

import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter

public class InstrumentModelDTO {
    private String companyName;

    private Date issueDate;

    private String name;

    private InstrumentTypeEnum instrumentType;

    private String currencyName;

    private String shortCode;

    private String comment;
}
