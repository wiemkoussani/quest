package com.africinvest.erp.repository.investor;

import org.springframework.data.domain.Page;

public interface BankAccountRepositoryCustom {

  Page getRemovedBankAccounts(int page, int itemPerPage);
}
