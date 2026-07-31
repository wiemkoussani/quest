package com.africinvest.erp.service.loan;

import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.dto.loan.LoanPortionDto;
import com.africinvest.erp.dto.loan.LoanSimulationVariationDto;
import java.util.List;

public interface IBulletLoansSimulationService {

  List<LoanPortionDto> simulateCapitalizedInterestLoan(
      LoanSimulationVariationDto simulationDto);

  List<LoanPortionDto> simulateLoanWithCapitalizedInterests(LoanDto loanDto);
}
