package com.africinvest.erp.dto.dealAndCompanyOpportunity;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealInvestmentsDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class DealOpportunityDto {

  private Long id;

  private InvestmentTypeDto investmentType;

  private DealInvestmentsDto investments;

  private ParameterDto sourceType;

  private CurrencyDto currency;

  private AfricinvestEntityDto source;

  private String status;

  private Double exchangeRate;

  private CompanyOpportunityDto companyOpportunity;

}
