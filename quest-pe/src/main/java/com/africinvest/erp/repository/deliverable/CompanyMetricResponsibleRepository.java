package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.CompanyMetricResponsible;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyMetricResponsibleRepository extends
        GenericDeleteRepository<CompanyMetricResponsible, Long> {

  List<CompanyMetricResponsible> findAllByCompanyIdAndCategoryParamIdIn(Long companyId,
      List<Long> parameterId);

  List<CompanyMetricResponsible> findByResponsiblesContains(AIUser user);
}
