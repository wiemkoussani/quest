package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import java.util.List;

public interface IInvestorCashflowTypeService {

  List<InvestorCashflowTypeDto> getAllInvestorCashflowTypes();

  InvestorCashflowTypeDto saveInvestorCashflowType(InvestorCashflowTypeDto cfType);

  List<InvestorCashflowTypeDto> getInvestorCashflowTypes();

}
