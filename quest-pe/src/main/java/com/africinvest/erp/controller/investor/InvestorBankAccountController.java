package com.africinvest.erp.controller.investor;

import com.africinvest.erp.agentic.model.investor.BankAccountModelDTO;
import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.BankAccountDto;
import com.africinvest.erp.service.Investor.IInvestorBankAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/investors/bank-accounts")
public class InvestorBankAccountController {

  private final IInvestorBankAccountService investorBankAccountService;

  @GetMapping(value = "/{investorId}")
  public ResponseEntity<ResultListWrapper<BankAccountDto>> getBankAccountByInvestorId(
      @PathVariable Long investorId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        investorBankAccountService.getBankAccountByInvestorId(investorId, null, page,
            itemPerPage),
        HttpStatus.OK);
  }


  @GetMapping(value = "/{investorId}/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<BankAccountDto>> getInvestorBankAccountsAtSpecificRevision(
      @PathVariable Long investorId, @PathVariable Integer revisionId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        investorBankAccountService.getBankAccountByInvestorId(investorId, revisionId, page,
            itemPerPage),
        HttpStatus.OK);
  }

  @PostMapping(value = "/{investorId}")
  public ResponseEntity<BankAccountDto> saveBankAccount(@PathVariable Long investorId,
      @RequestBody BankAccountDto bankAccountDto) {
    ResponseEntity<BankAccountDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (bankAccountDto != null) {
      responseEntity = new ResponseEntity<>(
          investorBankAccountService.saveBankAccount(investorId, bankAccountDto), HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @DeleteMapping(value = "/{bankAccountId}")
  public ResponseEntity<Boolean> deleteBankAccount(@PathVariable Long bankAccountId) {
    boolean result = investorBankAccountService.deleteBankAccount(bankAccountId);
    return result ? new ResponseEntity<>(result, HttpStatus.OK) : new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
  }
}
