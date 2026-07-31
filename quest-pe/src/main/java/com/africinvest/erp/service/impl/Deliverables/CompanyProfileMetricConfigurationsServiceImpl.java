package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.converters.mappers.ProfileMapper;
import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.CompanyProfileMetricConfig;
import com.africinvest.erp.domain.deliverable.SpecificMetricMeta;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.company.CompanyProfileMetricConfigDto;
import com.africinvest.erp.dto.deliverables.DeliverableTasksParametersDto;
import com.africinvest.erp.dto.deliverables.TemplateDto;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.CompanyProfileMetricConfigRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.repository.userManagement.CompanyProfileRepository;
import com.africinvest.erp.service.Deliverables.ICompanyProfileMetricConfigurationsService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyProfileMetricConfigurationsServiceImpl implements ICompanyProfileMetricConfigurationsService {

  private final CompanyProfileRepository companyProfileRepository;

  private final ProfileMapper profileMapper;

  private final TemplateRepository templateRepository;

  private final TemplateMapper templateMapper;

  private final CompanyProfileMetricConfigRepository companyProfileMetricConfigRepository;

  private final CompanyRepository companyRepository;

  @Override
  public DeliverableTasksParametersDto getconfigurationsParameters(String category,
      Long companyId) {
    DeliverableTasksParametersDto dto = new DeliverableTasksParametersDto();
    List<Template> templates;
    if (category == null || category.equals("null")) {
      templates = templateRepository.findAllBySpecificMetricMetaIsNull();
    } else {
      templates = templateRepository.findByCategoryParamValueAndSpecificMetricMetaIsNull(category);
    }
    if (companyId != -1) {
      Company company = companyRepository.findById(companyId).orElseThrow();
      if (category == null || category.equals("null")) {
        SpecificMetricMeta specific = company.getSpecificMetricMetaList().stream()
            .filter(specificMetricMeta -> specificMetricMeta.getCategoryParam().getValue()
                .equals(category))
            .findFirst().orElse(null);
        if (specific != null) {
          templates.add(specific.getSpecificTemplate());
        }
      } else {
        List<SpecificMetricMeta> specificList = company.getSpecificMetricMetaList();
        for (SpecificMetricMeta specificMetricMeta : specificList) {
          templates.add(specificMetricMeta.getSpecificTemplate());
        }
      }
    }
    List<TemplateDto> templateDtos = templateMapper.templateListToTemplateDtoList(templates);

    dto.setTemplates(templateDtos);

    List<CompanyProfile> companyProfiles = companyProfileRepository.findAll();
    List<CompanyProfileDto> companyProfileDtos = new ArrayList<>();

    for (CompanyProfile companyProfile : companyProfiles) {
      companyProfileDtos.add(profileMapper.companyProfileToCompanyProfileDto(companyProfile));
    }
    dto.setCompanyProfiles(companyProfileDtos);

    return dto;
  }

  @Override
  public CompanyProfileMetricConfigDto saveConfiguration(CompanyProfileMetricConfigDto dto) {
    CompanyProfileMetricConfig config = profileMapper.companyProfileMetricConfigDtoToCompanyProfileMetricConfig(
        dto);
    config = companyProfileMetricConfigRepository.save(config);
    return profileMapper.companyProfileMetricConfigToCompanyProfileMetricConfigDto(config);

  }

  @Override
  public void deleteConfiguration(Long id) {
    companyProfileMetricConfigRepository.deleteById(id);
  }

  @Override
  public ResultListWrapper<CompanyProfileMetricConfigDto> getAllConfigurations() {
    List<CompanyProfileMetricConfigDto> resultList = new ArrayList<>();
    List<CompanyProfileMetricConfig> companyProfileMetricConfigs = companyProfileMetricConfigRepository.findAll();
    if (companyProfileMetricConfigs != null) {
      for (CompanyProfileMetricConfig config : companyProfileMetricConfigs) {
        resultList.add(
            profileMapper.companyProfileMetricConfigToCompanyProfileMetricConfigDto(config));
      }
    }
    Long count = companyProfileMetricConfigRepository.count();
    return new ResultListWrapper<>(count, resultList);
  }
}
