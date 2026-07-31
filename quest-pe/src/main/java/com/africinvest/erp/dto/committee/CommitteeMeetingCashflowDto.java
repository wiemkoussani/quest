package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class CommitteeMeetingCashflowDto {
    private Long id;

    private ParameterDto committeeType;

    private Date date;
}
