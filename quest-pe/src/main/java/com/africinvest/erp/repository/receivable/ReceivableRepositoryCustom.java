package com.africinvest.erp.repository.receivable;

import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.receivable.ReceivableFilterDto;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public interface ReceivableRepositoryCustom {

  public ResultListWrapper<Receivable> findReceivableCustom(ReceivableFilterDto filter,
      List<Long> companies,
      List<Long> types, List<Long> funds, List<Long> countries, Pageable pageable,
      boolean isPageable);

  public Page getRemovedReceivables(int page, int itemPerPage);

  List<Receivable> findCompanyReceivablesPageAtSpecificRevision(Long companyId, PageRequest page,
      Integer revisionId);

  Long countCompanyReceivablesPageAtSpecificRevision(Long companyId,
      Integer revisionId);

}
