package com.africinvest.erp.repository.fees;

import com.africinvest.erp.domain.fees.Fees;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FeesRepositoryCustom {

  public ResultListWrapper<Fees> findFeesCustom(List<Long> funds, List<Long> companies,
      List<Long> advisors,
      List<String> classifications, Pageable pageable, boolean isPageable);

  Page getRemovedFees(int page, int itemPerPage);

  List<Fees> findFeesAtSpecificRevision(Long dealId, Integer revisionId);

  Long countFeesRevisions(Long dealId, Integer revisionId);
}
