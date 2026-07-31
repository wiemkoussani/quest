package com.africinvest.erp.dto.loan;

import com.africinvest.erp.dto.company.CompanyShortNameDto;
import com.africinvest.erp.dto.crm.AfricInvestEntityCommonDetailsDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.spv.SPVNameDto;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import com.africinvest.erp.enumerations.LoanType;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoanDto {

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

  @Deprecated
  private CompanyShortNameDto company;

  private AfricInvestEntityCommonDetailsDto beneficiary;

  private Double totalInterests;

  private boolean capitalizedInterest;

  private List<LoanPortionDto> portions;

  @Deprecated
  private FundNameDto fund;

  private AfricInvestEntityCommonDetailsDto lender;

  private boolean convertible;

  private CurrencyDto currency;

  private SPVNameDto spv;

  private boolean generateCashflow;

  private LoanCategoryEnum category;

  private SubmittedFormDto submittedForm;

  private Integer gracePeriod;

  private boolean regularPayment;

  private boolean datesEffectCalculation;

  private boolean interestCapitalization;

  private Long permissionLevel = 0L;

  private List<LoanPortionDto> irregularLoanPortions;

  public LoanDto() {
    this.gracePeriod = 0;
    this.portions = new ArrayList<>();
    this.irregularLoanPortions = new ArrayList<>();
  }

}
