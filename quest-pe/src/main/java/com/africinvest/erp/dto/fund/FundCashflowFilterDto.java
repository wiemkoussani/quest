package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.financialInstrument.InstrumentInfoDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.africinvest.erp.enumerations.InvestmentScopeEnum;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundCashflowFilterDto {

  private Date endDate;

  private List<AfricinvestEntityDto> fund;

  private Date startDate;

  private List<InvestementCashflowTypeDto> transactionNature;

  private List<AfricinvestEntityDto> companies;

  private Boolean lastValuation;

  private Boolean valuationOnly;

  private boolean includeValuation;
  private List<InstrumentInfoDto> instruments;
  private List<InstrumentTypeEnum> instrumentType;

  private List<SubFundDto> subFund;
  private List<InvestmentScopeEnum> investmentScope;

  public FundCashflowFilterDto() {
    this.fund = new ArrayList<AfricinvestEntityDto>();
    this.transactionNature = new ArrayList<InvestementCashflowTypeDto>();
    this.companies = new ArrayList<AfricinvestEntityDto>();
    this.instruments = new ArrayList<>();
    this.instrumentType = new ArrayList<>();
  }
}
