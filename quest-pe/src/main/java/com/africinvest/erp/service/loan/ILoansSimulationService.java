package com.africinvest.erp.service.loan;

import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.dto.loan.LoanPortionDto;
import com.africinvest.erp.dto.loan.LoanSimulationVariationDto;

import java.util.List;

public interface ILoansSimulationService {

  List<LoanPortionDto> simulateLoan(LoanSimulationVariationDto simulationDto);

  List<LoanPortionDto> getLoanSimulation(LoanDto loanDto);

  List<LoanPortionDto> convertLoanPortionsValues(List<LoanPortionDto> portions, Long loanCurrencyId, Long fundId, String currency);
}
