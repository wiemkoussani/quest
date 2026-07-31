package com.africinvest.erp.controller.spv;

import com.africinvest.erp.dto.investor.BankAccountDto;
import com.africinvest.erp.service.spv.ISPVBankAccountService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/spv/bank-accounts")
public class SPVBankAccountController {

  private final ISPVBankAccountService spvBankAccountService;


  @PostMapping()
  public ResponseEntity<BankAccountDto> saveSpvBankAccount(
      @RequestBody BankAccountDto bankAccountDto) {
    return new ResponseEntity<>(spvBankAccountService.saveSpvBankAccount(bankAccountDto),
        HttpStatus.CREATED);
  }

  @GetMapping(value = "/{spvId}")
  public ResponseEntity<List<BankAccountDto>> getSpvBankAccounts(@PathVariable Long spvId) {
    return new ResponseEntity<>(spvBankAccountService.getSpvBankAccounts(spvId),
        HttpStatus.OK);
  }

  @DeleteMapping(value = "/{bankAccountId}")
  public void deleteBankAccount(@PathVariable Long bankAccountId) {
    spvBankAccountService.deleteBankAccount(bankAccountId);
  }

}
