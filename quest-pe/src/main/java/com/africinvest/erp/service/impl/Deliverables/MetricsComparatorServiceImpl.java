package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.MetricTemplateInstanceMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.dto.company.CompanyMetricsDto;
import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceDto;
import com.africinvest.erp.dto.financial.FinancialAnalysis;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.service.Deliverables.IMetricsComparatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MetricsComparatorServiceImpl implements IMetricsComparatorService {

  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;
  private final CompanyRepository companyRepository;
  private final MetricTemplateInstanceMapper metricTemplateInstanceMapper;
  private final CompanyMapper companyMapper;

  @Override
  public List<CompanyMetricsDto> getCompanyMetrics(String category, FinancialAnalysis filter) {
    List<Company> companies = (List<Company>) companyRepository.findCompanyByComparatorFilter(
        filter.getCompanies(),
        filter.getSectors(), filter.getFunds(), filter.getCountries()).getResults();
    List<MetricTemplateInstance> metricTemplateInstanceList = metricTemplateInstanceRepository
        .findAllByCategoryParamValue(category);
    Map<Company, List<MetricTemplateInstance>> companyMetricTemplateInstances = new HashMap<>();
    List<CompanyMetricsDto> companyMetricsList = new ArrayList<>();
    for (MetricTemplateInstance metricTemplateInstance : metricTemplateInstanceList) {
      if (companies.contains(metricTemplateInstance.getCompany())) {
        if (companyMetricTemplateInstances.containsKey(metricTemplateInstance.getCompany())) {
          companyMetricTemplateInstances.get(metricTemplateInstance.getCompany())
              .add(metricTemplateInstance);
        } else {
          List<MetricTemplateInstance> list = new ArrayList<>();
          list.add(metricTemplateInstance);
          companyMetricTemplateInstances.put(metricTemplateInstance.getCompany(), list);
        }
      }
    }
    for (Map.Entry<Company, List<MetricTemplateInstance>> companyMetric : companyMetricTemplateInstances
        .entrySet()) {
      CompanyMetricsDto companyMetricDto = new CompanyMetricsDto();
      companyMetricDto.setCompany(companyMapper.companyToCompanyNameDto(companyMetric.getKey()));
      companyMetricDto.setMetricTemplateInstanceList(
          metricTemplateInstanceMapper.metricTemplateInstanceListToMetricTemplateInstanceDtoList(
              companyMetric.getValue()));
      companyMetricsList.add(companyMetricDto);
    }

    return companyMetricsList;

  }

  @Override
  public List<MetricTemplateInstanceDto> getMetricTemplateInstance(Long companyId,
                                                                   String periodIdentifier) {
    List<MetricTemplateInstance> metricTemplateInstanceList = metricTemplateInstanceRepository
        .findByCompanyAndPeriod(companyId, periodIdentifier);
    return metricTemplateInstanceMapper.metricTemplateInstanceListToMetricTemplateInstanceDtoList(
        metricTemplateInstanceList);
  }


}
