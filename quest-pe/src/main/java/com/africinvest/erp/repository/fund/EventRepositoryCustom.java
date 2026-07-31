package com.africinvest.erp.repository.fund;

import org.springframework.data.domain.Page;

public interface EventRepositoryCustom {

  public Page getRemovedEvents(int page, int itemPerPage);

}
