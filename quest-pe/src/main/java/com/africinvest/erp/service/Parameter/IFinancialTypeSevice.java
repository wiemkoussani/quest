package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.FinancialTypeDto;
import java.util.List;

public interface IFinancialTypeSevice {

  public List<FinancialTypeDto> getAllFinancialTypes();

  public FinancialTypeDto saveFinancialType(FinancialTypeDto type);
}
