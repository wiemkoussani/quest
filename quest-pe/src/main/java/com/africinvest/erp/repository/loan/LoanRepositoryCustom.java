package com.africinvest.erp.repository.loan;

import org.springframework.data.domain.Page;

public interface LoanRepositoryCustom {

  public Page getRemovedLoans(int page, int itemPerPage);
}
