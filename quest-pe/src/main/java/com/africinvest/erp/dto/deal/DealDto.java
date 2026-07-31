package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealDto {

  private Boolean confidential;

  private AIUserDto dealLead;

  private Set<AIUserDto> dealOwners;

  private Long id;

  private InvestmentTypeDto investmentType;

  private DealInvestmentsDto investments;

  private CurrencyDto currency;

  @Deprecated
  private String sourceName;

  @Deprecated
  private ParameterDto sourceType;

  @Deprecated
  private AfricinvestEntityDto source;

  private Set<DealSourceDto> dealSources = new HashSet<>();

  private Double transaction;

  private Double ticketSize;

  private AIUserDto analyst;

  private AIUserDto associate;

  private ParameterDto subStatus;

  private String investmentProfile;

  private String status;

  private String officersAndDirectors;

  private Double investmentOpportunityEquityValue;

  private Double ticketSizeLCY;

  private SubmittedFormDto submittedForm;
  private Double exchangeRate;

  public DealDto() {
    this.investments = new DealInvestmentsDto();
    this.dealOwners = new HashSet<>();
    ;
  }
}
