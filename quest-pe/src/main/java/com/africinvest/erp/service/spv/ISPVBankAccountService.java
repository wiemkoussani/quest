package com.africinvest.erp.service.spv;

import com.africinvest.erp.dto.investor.BankAccountDto;

import java.util.List;

public interface ISPVBankAccountService {

  public BankAccountDto saveSpvBankAccount(BankAccountDto bankAccountDto);

  public List<BankAccountDto> getSpvBankAccounts(Long id);

  public void deleteBankAccount(Long id);
}
