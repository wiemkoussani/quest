package com.africinvest.erp.dto.loan;

import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.spv.SPVNameDto;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import com.africinvest.erp.enumerations.LoanType;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class LoanLiteDto {
    private Long id;

    private String name;

    private Double amount;

    private Integer duration;

    private Double ratePercentage;

    private Integer periodicity;

    private LoanType type;

    private Date signatureDate;

    private Date firstPayDate;

    private Date maturityDate;

    private String comment;

    private Double totalInterests;

    private boolean capitalizedInterest;

    private boolean convertible;

    private CurrencyDto currency;

    private SPVNameDto spv;

    private boolean generateCashflow;

    private LoanCategoryEnum category;

    private Integer gracePeriod;

    private boolean regularPayment;

    private boolean datesEffectCalculation;

    private boolean interestCapitalization;

    private Long permissionLevel = 0L;

}
