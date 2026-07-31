package com.africinvest.erp.repository.crm;

import org.springframework.data.domain.Page;

public interface OtherCompanyRepositoryCustom {

  public Page getRemovedOtherCompanies(int page, int itemPerPage);

}
