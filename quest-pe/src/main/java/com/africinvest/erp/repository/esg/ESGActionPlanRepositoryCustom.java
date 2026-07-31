package com.africinvest.erp.repository.esg;

import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public interface ESGActionPlanRepositoryCustom {

  public ResultListWrapper<ESGActionPlan> findESGActionPlanCustomFilter(List<Long> company,
      List<Long> funds,
      List<Long> severity, List<Long> completion, List<Long> locations, Pageable pageable);

  public Page getRemovedESGs(int page, int itemPerPage);

  List<ESGActionPlan> findCompanyActionPlanPageAtSpecificRevision(Long companyId, PageRequest page,
      Integer revisionId);

  Long countCompanyActionPlansAtSpecificRevision(Long companyId,
      Integer revisionId);

}
