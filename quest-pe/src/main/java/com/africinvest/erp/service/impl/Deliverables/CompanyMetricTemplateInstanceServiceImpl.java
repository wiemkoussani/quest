package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.CategorySpreadsheetConfiguration;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.dto.deliverables.MetricIdentifierDto;
import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.deliverables.TemplateInstanceDto;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.service.Deliverables.ICompanyMetricTemplateInstanceService;
import com.africinvest.erp.service.Deliverables.ICompanyMetricsConfigurationService;
import com.africinvest.erp.service.Deliverables.ITemplateInstanceService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyMetricTemplateInstanceServiceImpl implements ICompanyMetricTemplateInstanceService {

  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;

  private final CompanyRepository companyRepository;

  private final TemplateMapper templateMapper;

  private final TemplateRepository templateRepository;

  private final ITemplateInstanceService templateInstanceService;

  private final CompanyMapper companyMapper;

  private final ICompanyMetricsConfigurationService companyMetricsConfigurationService;

  @Override
  public MetricTemplateInstanceDto createMetricTemplateInstanceForFirstSubmission(
      MetricValueDto metricDto, Period period) {
    List<MetricIdentifierDto> metricIdentifierDtoList = createMetricTemplateInstanceParams(
        metricDto, period);
    List<MetricTemplateInstanceDto> metricTemplateInstanceDtoList = companyMetricsConfigurationService.saveMetricConfigurationIdentifiersSet(
        metricDto.getCompanyId(), metricDto.getCategory(), metricIdentifierDtoList);
    return metricTemplateInstanceDtoList.get(0);
  }

  private List<MetricIdentifierDto> createMetricTemplateInstanceParams(MetricValueDto metricDto,
      Period pd) {
    String submission = "{}";
    Company company = companyRepository.findById(metricDto.getCompanyId()).orElse(null);
    Period period = null;
    MetricTemplateInstance randomInstance = findAnyInstanceOfThatPeriod(metricDto.getCompanyId(),
        metricDto.getIdentifier());
    if (randomInstance == null) {
      for (CategorySpreadsheetConfiguration categorySpreadsheetConfiguration : company.getSpreadsheetConfiguration()
          .getCategorySpreadsheetConfigurationList()) {
        Period exampleOfPeriod = categorySpreadsheetConfiguration.getIdentifiers().stream()
            .filter(p -> p.getIdentifier().equals(metricDto.getIdentifier()))
            .findFirst().orElse(null);
        if (exampleOfPeriod != null) {
          period = exampleOfPeriod;
          break;
        }
      }
    } else {
      period = randomInstance.getPeriod();
    }
    if (period == null) {
      if (pd != null) {
        period = pd;
      } else {
        throw new IllegalArgumentException();
      }
    }
    Template template = templateRepository.findFirstByName(metricDto.getTemplate());
    if (metricDto.getCategory() == null) {
      metricDto.setCategory(template.getCategoryParam().getValue());
    }
    TemplateInstanceDto templateInstanceDto = templateInstanceService
        .getLastTemplateInstanceByTemplateId(template.getId());
    List<MetricIdentifierDto> result = new ArrayList<>();
    MetricIdentifierDto metricIdentifierDto = new MetricIdentifierDto();
    metricIdentifierDto.setIdentifier(metricDto.getIdentifier());
    metricIdentifierDto.setCategory(metricDto.getCategory());
    metricIdentifierDto.setDate(new Date());
    metricIdentifierDto.setMetricTemplateInstances(new ArrayList<>());
    MetricTemplateInstanceDto metricTemplateInstanceDto = new MetricTemplateInstanceDto();
    metricTemplateInstanceDto.setCategory(metricDto.getCategory());
    metricTemplateInstanceDto.setCompany(companyMapper.companyToCompanyNameDto(company));
    metricTemplateInstanceDto.setPeriod(period);
    metricTemplateInstanceDto.setTemplateDto(templateMapper.templateToTemplateDto(template));
    metricTemplateInstanceDto.setTemplateInstanceId(templateInstanceDto.getId());
    metricTemplateInstanceDto.setTemplateInstanceData(submission);
    metricIdentifierDto.getMetricTemplateInstances().add(metricTemplateInstanceDto);
    result.add(metricIdentifierDto);
    return result;
  }

  private MetricTemplateInstance findAnyInstanceOfThatPeriod(Long companyId, String identifier) {
    return metricTemplateInstanceRepository.findFirstByCompanyIdAndPeriodIdentifier(companyId, identifier);
  }
}
