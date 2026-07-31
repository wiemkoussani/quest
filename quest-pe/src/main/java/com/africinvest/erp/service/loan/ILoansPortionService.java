package com.africinvest.erp.service.loan;

import com.africinvest.erp.dto.loan.LoanPortionDto;
import com.africinvest.erp.dto.loan.LoanSimulationVariationDto;

import java.util.List;

public interface ILoansPortionService {

  List<LoanPortionDto> deleteLoanPortion(LoanSimulationVariationDto simulationDto);

  List<LoanPortionDto> addLoanPortion(LoanSimulationVariationDto simulationDto);
}
