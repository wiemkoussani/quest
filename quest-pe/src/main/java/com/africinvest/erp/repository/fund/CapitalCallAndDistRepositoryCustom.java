package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.CapitalCallAndDistFilter;
import java.util.Date;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public interface CapitalCallAndDistRepositoryCustom {

  public ResultListWrapper<CapitalCallAndDist> findCapitalCallAndDistCustom(
      CapitalCallAndDistFilter capitallCallAndDistFilter, List<Long> investors, List<Long> funds,
      List<Long> types, String searchTerm, Pageable pageable, boolean isPageable);

  public ResultListWrapper<CapitalCallAndDist> findLastResidualValueCapitalCallAndDist(
      List<Long> investors,
      List<Long> funds, Date endDate);

  Page getRemovedCapitalCalls(int page, int itemPerPage);

  Long countCapitalCallAtSpecificRevision(Long fundId, Integer revisionId);

  List<CapitalCallAndDist> getCapitalCallPageFromRepository(Long fundId, PageRequest pageRequest,
      Integer revisionId);


}
