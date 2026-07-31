package com.africinvest.erp.service.loan;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.loan.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ILoanService {

  @Transactional
  ResultListWrapper<LoanDto> getLoansPage(LoanFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig);

  LoanDto saveLoan(LoanSimulationVariationDto simulationDto);


  @Transactional
  Boolean checkLoanPortionsChanges(LoanSimulationVariationDto simulationDto);

  void deleteLoan(Long loanId);

  ResultListWrapper<LoanDto> getAllLoansByCompany(Long companyId);

  Double valuateLoan(LoanValuationDto valuationDto);


  LoanDto getLoanById(Long id);

  public LoanParametersDto getLoanParameters();

  List<String> getLoanNames();
}
