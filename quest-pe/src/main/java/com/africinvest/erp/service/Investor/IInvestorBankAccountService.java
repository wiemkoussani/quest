package com.africinvest.erp.service.Investor;

import com.africinvest.erp.agentic.model.investor.BankAccountModelDTO;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.BankAccountDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IInvestorBankAccountService {

  ResultListWrapper<BankAccountDto> getBankAccountByInvestorId(Long investorId, Integer revisionId,
      int page,
      int itemPerPage);

  @Transactional
  List<BankAccountModelDTO> getBankAccountByInvestorIdModel(Long investorId);

  BankAccountDto saveBankAccount(Long investorId, BankAccountDto bank);

  boolean deleteBankAccount(Long investorId);


}
