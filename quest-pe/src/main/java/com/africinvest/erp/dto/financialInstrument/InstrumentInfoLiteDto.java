package com.africinvest.erp.dto.financialInstrument;


import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class InstrumentInfoLiteDto {
    private Long id;

    private String name;

    private CurrencyDto currency;

    private CompanyNameDto company;

    private CurrencyDto companyCurrency;

    private InstrumentTypeEnum instrumentType;

    private String shortCode;

    private Date issueDate;

    private String comment;

    private Long permissionLevel = 0L;
}
