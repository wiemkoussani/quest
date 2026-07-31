package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;

import java.util.List;

public interface IInvestementCashflowTypeService {

  List<InvestementCashflowTypeDto> getAllInvestementCashflowTypes();

  InvestementCashflowTypeDto saveInvestementCashflowType(InvestementCashflowTypeDto investement);

}
