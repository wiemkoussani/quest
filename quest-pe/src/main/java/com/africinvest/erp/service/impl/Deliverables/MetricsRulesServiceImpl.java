package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.converters.mappers.MetricTemplateInstanceMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.ProfileMapper;
import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.MetricConfiguration;
import com.africinvest.erp.domain.deliverable.MetricRule;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.deliverable.TemplatePeriod;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.deliverables.MetricRuleDto;
import com.africinvest.erp.dto.deliverables.MetricsRuleParametersDto;
import com.africinvest.erp.dto.deliverables.TemplateDto;
import com.africinvest.erp.dto.deliverables.TemplatePeriodsTemplatesVisibility;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.MetricConfigurationRepository;
import com.africinvest.erp.repository.deliverable.MetricRuleRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.repository.parameter.OrderedParameterRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.userManagement.CompanyProfileRepository;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricsRulesService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MetricsRulesServiceImpl implements IMetricsRulesService {

  private final MetricTemplateInstanceMapper metricTemplateInstanceMapper;

  private final CompanyRepository companyRepository;

  private final CompanyProfileRepository companyProfileRepository;

  private final MetricConfigurationRepository metricConfigurationRepository;

  private final TemplateMapper templateMapper;

  private final OrderedParameterRepository orderedParameterRepository;

  private final MetricRuleRepository metricRuleRepository;

  private final ProfileMapper profileMapper;

  private final TemplateRepository templateRepository;

  private final ParameterRepository parameterRepository;

  private final ParameterMapper parameterMapper;

  private final IMetricUtilsService utils;

  @Override
  public MetricRuleDto saveMetricRule(MetricRuleDto dto) {
    MetricRule rule = metricTemplateInstanceMapper.metricRuleDtoToMetricRule(dto);
    MetricRule savedRule = metricRuleRepository.save(rule);
    Set<Template> ruleTemplates = new HashSet<>();
    if (savedRule.isOverrideable() || savedRule.isReplaceable()) {
      Set<Company> resultCompanies = new HashSet<>(getConcernedCompanies(savedRule, ruleTemplates));
      Map<Parameter, List<Template>> ruleTemplatesByCategory;
      for (Company company : resultCompanies) {
        TemplatePeriodsTemplatesVisibility templatePeriodsTemplatesVisibility = utils.getAllMetricRulesByCompany(company.getId(), null);
        ruleTemplatesByCategory = new HashMap<>();
        for (TemplatePeriod period : templatePeriodsTemplatesVisibility.getTemplatePeriods()) {
          if (period.getTemplate() != null) {
            if (!ruleTemplatesByCategory.containsKey(period.getTemplate().getCategoryParam())) {
              ruleTemplatesByCategory.put(period.getTemplate().getCategoryParam(), new ArrayList<>());
            }
            ruleTemplatesByCategory.get(period.getTemplate().getCategoryParam()).add(period.getTemplate());
          }
        }
        if (templatePeriodsTemplatesVisibility.isReplaceable()) {
          replaceMetricConfiguration(company, ruleTemplatesByCategory, templatePeriodsTemplatesVisibility);
        } else if (templatePeriodsTemplatesVisibility.isOverrideable()) {
          overrideMetricConfiguration(company, ruleTemplatesByCategory, templatePeriodsTemplatesVisibility);
        }
      }
    }
    return metricTemplateInstanceMapper.metricRuleToMetricRuleDto(savedRule);
  }

  public void overrideMetricConfiguration(Company company, Map<Parameter, List<Template>> ruleTemplatesByCategory,
      TemplatePeriodsTemplatesVisibility templatePeriodsTemplatesVisibility) {
    MetricConfiguration companyConfig;
    MetricConfiguration defaultConfig;
    for (Map.Entry<Parameter, List<Template>> entry : ruleTemplatesByCategory.entrySet()) {
      Parameter param = entry.getKey();
      companyConfig = metricConfigurationRepository.findByCompanyAndCategoryParam(company, param);
      if (companyConfig != null) {
        for (Template template : ruleTemplatesByCategory.get(param)) {
          if (!companyConfig.getTemplates().contains(template)) {
            companyConfig.getTemplates().add(template);
          }
        }
        metricConfigurationRepository.save(companyConfig);
      }

    }
    MetricConfiguration companyEntryConfig = company.getEntryMetricConfiguration();
    if (companyEntryConfig != null) {
      for (TemplatePeriod period : templatePeriodsTemplatesVisibility.getTemplatePeriods()) {
        if (!companyEntryConfig.getTemplates().contains(period.getTemplate())) {
          companyEntryConfig.getTemplates().add(period.getTemplate());
        }
      }
      metricConfigurationRepository.save(companyEntryConfig);
      company.setEntryMetricConfiguration(companyEntryConfig);
      companyRepository.save(company);
    }
    defaultConfig = metricConfigurationRepository.findByCompanyAndCategoryParam(company, null);
    if (defaultConfig != null) {
      for (TemplatePeriod period : templatePeriodsTemplatesVisibility.getTemplatePeriods()) {
        if (!defaultConfig.getTemplates().contains(period.getTemplate())) {
          defaultConfig.getTemplates().add(period.getTemplate());
        }
      }
      metricConfigurationRepository.save(defaultConfig);
    }
  }

  public void replaceMetricConfiguration(Company company, Map<Parameter, List<Template>> ruleTemplatesByCategory,
      TemplatePeriodsTemplatesVisibility templatePeriodsTemplatesVisibility) {
    for (Map.Entry<Parameter, List<Template>> entry : ruleTemplatesByCategory.entrySet()) {
      Parameter param = entry.getKey();
      MetricConfiguration config = metricConfigurationRepository.findByCompanyAndCategoryParam(company, param);
      if (config != null) {
        if (!entry.getValue().isEmpty()) {
          config.getTemplates().clear();
          config.setTemplates(entry.getValue());
          metricConfigurationRepository.save(config);
        }
      }

    }
    if (!templatePeriodsTemplatesVisibility.getTemplatePeriods().isEmpty()) {
      MetricConfiguration companyConfigWithCategoryNull = metricConfigurationRepository.findByCompanyAndCategoryParam(company, null);
      Set<Template> templateSet = new HashSet<>();
      if (companyConfigWithCategoryNull != null) {
        companyConfigWithCategoryNull.getTemplates().clear();
        for (Map.Entry<Parameter, List<Template>> entry : ruleTemplatesByCategory.entrySet()) {
          if (!entry.getValue().isEmpty()) {
            templateSet.addAll(companyConfigWithCategoryNull.getTemplates());
            templateSet.addAll(entry.getValue());
          }
        }
        List<Template> templates = new ArrayList<>(templateSet);
        companyConfigWithCategoryNull.getTemplates().addAll(templates);
        metricConfigurationRepository.save(companyConfigWithCategoryNull);
      }

      MetricConfiguration companyEntryConfig = company.getEntryMetricConfiguration();
      templateSet = new HashSet<>();
      if (companyEntryConfig != null) {
        companyEntryConfig.getTemplates().clear();
        for (Map.Entry<Parameter, List<Template>> entry : ruleTemplatesByCategory.entrySet()) {
          if (!entry.getValue().isEmpty()) {
            templateSet.addAll(companyEntryConfig.getTemplates());
            templateSet.addAll(entry.getValue());
          }
        }
        List<Template> templates = new ArrayList<>(templateSet);
        companyEntryConfig.getTemplates().addAll(templates);
        metricConfigurationRepository.save(companyEntryConfig);
        company.setEntryMetricConfiguration(companyEntryConfig);
        companyRepository.save(company);
      }

    }
  }

  public List<Company> getConcernedCompanies(MetricRule savedRule, Set<Template> ruleTemplates) {
    List<Company> concernedCompanies = new ArrayList<>();
    List<Long> excludedCompaniesIds = new ArrayList<>();
    for (AfricinvestEntitySummary entitySummary : savedRule.getExcludedCompanies()) {
      excludedCompaniesIds.add(entitySummary.getAfricinvestEntity().getId());
    }
    for (TemplatePeriod period : savedRule.getAssociatedTemplates()) {
      if (period.getTemplate() != null) {
        ruleTemplates.add(period.getTemplate());
      }
    }
    for (CompanyProfile profile : savedRule.getCompanyProfiles()) {
      List<Long> locationIds = profile.getCountries().stream().map(Location::getId).collect(Collectors.toList());
      List<Long> officeIds = new ArrayList<>(List.of(profile.getOffice().getId()));
      List<Long> sectorIds = profile.getSectors().stream().map(GICS::getId).collect(Collectors.toList());
      List<Long> primarySectorIds = profile.getCompanySector().stream().map(GICS::getId).collect(Collectors.toList());
      List<Long> secondarySectorIds = profile.getCompanyGroupIndustry().stream().map(GICS::getId).collect(Collectors.toList());
      List<Long> fundsIds = profile.getFunds().stream().map(Fund::getId).collect(Collectors.toList());
      List<Company> companies = (List<Company>) companyRepository.findCompanyByProfile(locationIds, officeIds, sectorIds,
          primarySectorIds, secondarySectorIds, excludedCompaniesIds, fundsIds).getResults();
      concernedCompanies.addAll(companies);
    }
    for (AfricinvestEntitySummary entitySummary : savedRule.getIncludedCompanies()) {
      concernedCompanies.add(companyRepository.findById(entitySummary.getAfricinvestEntity().getId()).orElse(null));
    }
    return concernedCompanies;
  }

  @Override
  public List<MetricRuleDto> getAllMetricRule() {
    List<MetricRule> rules = metricRuleRepository.findAll();
    List<MetricRuleDto> dtos = new ArrayList<>();
    if (rules != null) {
      for (MetricRule rule : rules) {
        dtos.add(metricTemplateInstanceMapper.metricRuleToMetricRuleDto(rule));
      }
    }
    return dtos;
  }

  @Override
  public void deleteMetricRule(Long ruleId) {
    metricRuleRepository.deleteById(ruleId);
  }

  @Override
  public TemplatePeriodsTemplatesVisibility getAllMetricRulesByCompany(Long companyId, String category) {
    return utils.getAllMetricRulesByCompany(companyId, category);
  }

  @Override
  public MetricsRuleParametersDto getRuleConfigurationParameters() {
    MetricsRuleParametersDto dto = new MetricsRuleParametersDto();
    List<Template> templates = templateRepository.findAllBySpecificMetricMetaIsNull();
    List<TemplateDto> templateDtos = templateMapper.templateListToTemplateDtoList(templates);
    dto.setTemplates(templateDtos);
    List<CompanyProfile> companyProfiles = companyProfileRepository.findAll();
    List<CompanyProfileDto> companyProfileDtos = new ArrayList<>();
    for (CompanyProfile companyProfile : companyProfiles) {
      companyProfileDtos.add(profileMapper.companyProfileToCompanyProfileDto(companyProfile));
    }
    dto.setCompanyProfiles(companyProfileDtos);
    List<OrderedParameter> scenarios = orderedParameterRepository.findByTypeAndActiveTrueOrderBySortRankAsc(
        ParameterTypeEnum.DELIVERABLE_SCENARIO);
    for (OrderedParameter parameter : scenarios) {
      dto.getScenarios().add(parameterMapper.orderedParameterToOrderedParameterDto(parameter));
    }
    List<Parameter> categories = parameterRepository.findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.METRIC_CATEGORY);
    for (Parameter parameter : categories) {
      dto.getCategories().add(parameterMapper.parameterToParameterDto(parameter));
    }
    return dto;

  }
}
