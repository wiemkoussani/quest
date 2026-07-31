package com.africinvest.erp.repository.document;

import org.springframework.data.domain.Page;

public interface DocumentRepositoryCustom {

  public Page getRemovedDocuments(int page, int itemPerPage);


}
