package com.africinvest.erp.service.loan;

import com.africinvest.erp.dto.loan.LoanConfigurationDto;
import com.africinvest.erp.enumerations.LoanCategoryEnum;

import java.util.List;

public interface ILoansConfigurationService {
  void saveLoanConfiguration(LoanConfigurationDto configDto);

  List<LoanConfigurationDto> getLoanConfiguration();

  LoanConfigurationDto getLoanConfigurationByLoanCategory(LoanCategoryEnum loanCategory);
}
