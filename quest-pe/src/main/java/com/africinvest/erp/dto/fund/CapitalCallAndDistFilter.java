package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CapitalCallAndDistFilter {

  private List<InvestorDto> investors;

  private List<AfricinvestEntityDto> funds;

  private List<InvestorCashflowTypeDto> typeCashflow;

  private Date startDate;

  private Date endDate;

  private Boolean lastResidualValue;

}
