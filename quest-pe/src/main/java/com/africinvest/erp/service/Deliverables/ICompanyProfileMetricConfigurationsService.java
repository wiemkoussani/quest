package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyProfileMetricConfigDto;
import com.africinvest.erp.dto.deliverables.DeliverableTasksParametersDto;

public interface ICompanyProfileMetricConfigurationsService {
  public DeliverableTasksParametersDto getconfigurationsParameters(String category, Long companyId);

  public CompanyProfileMetricConfigDto saveConfiguration(CompanyProfileMetricConfigDto dto);

  public void deleteConfiguration(Long id);

  public ResultListWrapper<CompanyProfileMetricConfigDto> getAllConfigurations();

}
