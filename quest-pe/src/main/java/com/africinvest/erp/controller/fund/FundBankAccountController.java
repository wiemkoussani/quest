package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.BankAccountDto;
import com.africinvest.erp.dto.investor.BankAccountGridDto;
import com.africinvest.erp.service.Fund.IFundBankAccountService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/funds/bank-accounts")
public class FundBankAccountController {

  private final IFundBankAccountService fundBankAccountService;


  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<BankAccountGridDto>> getAllBankAccountsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        this.fundBankAccountService.getAllBankAccounts(page, itemPerPage), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<BankAccountDto> saveBankAccount(
      @RequestBody BankAccountDto bankAccountDto) {

    return new ResponseEntity<>(
        fundBankAccountService.saveBankAccount(bankAccountDto), HttpStatus.OK);
  }

  @GetMapping()
  public ResponseEntity<List<BankAccountDto>> getBankAccountList() {
    return new ResponseEntity<>(
        this.fundBankAccountService.getAllBankAccounts(), HttpStatus.OK);
  }
}
