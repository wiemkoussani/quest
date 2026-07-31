package com.africinvest.erp.controller.financialInstrument;


import com.africinvest.erp.dto.financialInstrument.*;
import com.africinvest.erp.service.financialInstrument.IFinancialInstrumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/financial-instrument")
public class FinancialInstrumentController {

  private final IFinancialInstrumentService financialInstrumentService;

  @PutMapping("/action")
  public ResponseEntity<ActionInstrumentDto> updateActionInstrument(@RequestBody ActionInstrumentDto actionInstrumentDto) {
    return new ResponseEntity<>(financialInstrumentService.updateActionInstrument(actionInstrumentDto), HttpStatus.OK);
  }

  @PutMapping("/bond")
  public ResponseEntity<BondInstrumentDto> updateBondInstrument(@RequestBody BondInstrumentDto bondInstrumentDto) {
    return new ResponseEntity<>(financialInstrumentService.updateBondInstrument(bondInstrumentDto), HttpStatus.OK);
  }

  @PutMapping("/grant")
  public ResponseEntity<GrantInstrumentDto> updateGrantInstrument(@RequestBody GrantInstrumentDto grantInstrumentDto) {
    return new ResponseEntity<>(financialInstrumentService.updateGrantInstrument(grantInstrumentDto), HttpStatus.OK);
  }

  @PutMapping("/invest-vehicle-action")
  public ResponseEntity<InvestVehicleActionInstrumentDto> updateInvestVehicleActionInstrument(
      @RequestBody InvestVehicleActionInstrumentDto investVehicleActionInstrumentDto) {
    return new ResponseEntity<>(financialInstrumentService.updateInvestVehicleActionInstrument(investVehicleActionInstrumentDto),
        HttpStatus.OK);
  }

  @PutMapping("/loan")
  public ResponseEntity<LoanInstrumentDto> updateLoanInstrument(@RequestBody LoanInstrumentDto loanInstrumentDto) {
    return new ResponseEntity<>(financialInstrumentService.updateLoanInstrument(loanInstrumentDto), HttpStatus.OK);
  }

  @PutMapping("/obligation")
  public ResponseEntity<ObligationInstrumentDto> updateObligationInstrument(@RequestBody ObligationInstrumentDto obligationInstrumentDto) {
    return new ResponseEntity<>(financialInstrumentService.updateObligationInstrument(obligationInstrumentDto), HttpStatus.OK);
  }

  @PutMapping("/off-balance-sheet")
  public ResponseEntity<OffBalanceSheetInstrumentDto> updateOffBalanceSheetInstrument(
      @RequestBody OffBalanceSheetInstrumentDto offBalanceSheetInstrumentDto) {
    return new ResponseEntity<>(financialInstrumentService.updateOffBalanceSheetInstrument(offBalanceSheetInstrumentDto), HttpStatus.OK);
  }


  @GetMapping("/action/{id}")
  public ResponseEntity<ActionInstrumentDto> getActionInstrument(@PathVariable Long id) {
    return new ResponseEntity<>(financialInstrumentService.getActionInstrument(id), HttpStatus.OK);
  }

  @GetMapping("/bond/{id}")
  public ResponseEntity<BondInstrumentDto> getBondInstrument(@PathVariable Long id) {
    return new ResponseEntity<>(financialInstrumentService.getBondInstrument(id), HttpStatus.OK);
  }

  @GetMapping("/grant/{id}")
  public ResponseEntity<GrantInstrumentDto> getGrantInstrument(@PathVariable Long id) {
    return new ResponseEntity<>(financialInstrumentService.getGrantInstrument(id), HttpStatus.OK);
  }

  @GetMapping("/invest-vehicle-action/{id}")
  public ResponseEntity<InvestVehicleActionInstrumentDto> getInvestVehicleActionInstrument(
      @PathVariable Long id) {
    return new ResponseEntity<>(financialInstrumentService.getInvestVehicleActionInstrument(id),
        HttpStatus.OK);
  }

  @GetMapping("/loan/{id}")
  public ResponseEntity<LoanInstrumentDto> getLoanInstrument(@PathVariable Long id) {
    return new ResponseEntity<>(financialInstrumentService.getLoanInstrument(id), HttpStatus.OK);
  }

  @GetMapping("/obligation/{id}")
  public ResponseEntity<ObligationInstrumentDto> getObligationInstrument(@PathVariable Long id) {
    return new ResponseEntity<>(financialInstrumentService.getObligationInstrument(id), HttpStatus.OK);
  }

  @GetMapping("/off-balance-sheet/{id}")
  public ResponseEntity<OffBalanceSheetInstrumentDto> getOffBalanceSheetInstrument(
      @PathVariable Long id) {
    return new ResponseEntity<>(financialInstrumentService.getOffBalanceSheetInstrument(id), HttpStatus.OK);
  }


}
