package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.BankAccountDto;
import com.africinvest.erp.dto.investor.BankAccountGridDto;
import java.util.List;

public interface IFundBankAccountService {

  public ResultListWrapper<BankAccountGridDto> getAllBankAccounts(int page, int pageSize);

  public List<BankAccountDto> getAllBankAccounts();

  public BankAccountDto saveBankAccount(BankAccountDto bankAccountDto);
}
