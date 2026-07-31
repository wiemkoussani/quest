package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.DatePeriodFilter;
import java.util.List;

public interface MetricTemplateInstanceRepositoryCustom {

  ResultListWrapper<MetricTemplateInstance> fetchByCompanyAndPeriodAndMetricsByTemplateInstance(
      List<Long> companyIdList, DatePeriodFilter datePeriodFilter,
      List<Long> templateInstanceIdList);
}
