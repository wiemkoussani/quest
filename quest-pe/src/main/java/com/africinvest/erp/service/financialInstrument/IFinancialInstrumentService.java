package com.africinvest.erp.service.financialInstrument;

import com.africinvest.erp.dto.financialInstrument.*;

public interface IFinancialInstrumentService {

  ActionInstrumentDto updateActionInstrument(ActionInstrumentDto actionInstrumentDto);

  BondInstrumentDto updateBondInstrument(BondInstrumentDto bondInstrumentDto);

  GrantInstrumentDto updateGrantInstrument(GrantInstrumentDto grantInstrumentDto);

  InvestVehicleActionInstrumentDto updateInvestVehicleActionInstrument(InvestVehicleActionInstrumentDto investVehicleActionInstrumentDto);

  LoanInstrumentDto updateLoanInstrument(LoanInstrumentDto loanInstrumentDto);

  ObligationInstrumentDto updateObligationInstrument(ObligationInstrumentDto obligationInstrumentDto);

  OffBalanceSheetInstrumentDto updateOffBalanceSheetInstrument(OffBalanceSheetInstrumentDto offBalanceSheetInstrumentDto);

  ActionInstrumentDto getActionInstrument(Long id);

  BondInstrumentDto getBondInstrument(Long id);

  GrantInstrumentDto getGrantInstrument(Long id);

  InvestVehicleActionInstrumentDto getInvestVehicleActionInstrument(Long id);

  LoanInstrumentDto getLoanInstrument(Long id);

  ObligationInstrumentDto getObligationInstrument(Long id);

  OffBalanceSheetInstrumentDto getOffBalanceSheetInstrument(Long id);
}
