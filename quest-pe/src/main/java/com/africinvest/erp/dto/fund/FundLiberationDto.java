package com.africinvest.erp.dto.fund;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
public class FundLiberationDto {

    private Long id;

    private String name;

    private Date constitutionDate;

    private Date afterConstitutionDate;

    private Date lastSubscriptionDate;

    private Date preLiquidationOpeningDate;

    private boolean preLiquidationOpeningDateFixed;
}
