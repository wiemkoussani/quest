package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.converters.mappers.MetricTemplateInstanceMapper;
import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.CategorySpreadsheetConfigurationRepository;
import com.africinvest.erp.repository.deliverable.MetricConfigurationRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Deliverables.*;
import java.util.*;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanyMetricsConfigurationServiceImpl implements ICompanyMetricsConfigurationService {


  private final MetricTemplateInstanceMapper metricTemplateInstanceMapper;

  private final IMetricTemplateInstanceService metricTemplateInstanceService;

  private final CompanyRepository companyRepository;

  private final MetricConfigurationRepository metricConfigurationRepository;

  private final TemplateMapper templateMapper;

  private final TemplateRepository templateRepository;

  private final ParameterRepository parameterRepository;

  private final ITemplateService templateService;

  private final CategorySpreadsheetConfigurationRepository categorySpreadsheetConfigurationRepository;

  private final IMetricUtilsService utils;

  private final IMetricTemplateInstanceSearchService metricTemplateInstanceSearchService;


  @Override
  @Transactional
  public void saveCompanyMetricConfiguration(Long companyId,
      MetricConfigurationDto configurationDto) {
    Company company = companyRepository.findById(companyId).orElseThrow();
    Parameter categoryParam = utils.getParameterFromStringCategory(configurationDto.getCategory());
    Predicate<String> unhidden = identifier -> configurationDto.getIdentifiers()
        .contains(identifier);
    Predicate<String> unhiddenForCompanyPortal = identifier -> configurationDto.getHiddenIdentifiersForCompanyPortal()
        .contains(identifier);
    Predicate<String> unhiddenForInvestor = identifier -> configurationDto.getHiddenIdentifiersForInvestorPortal()
        .contains(identifier);
    if (categoryParam != null) {
      company.getHiddenIdentifiersByCategory(categoryParam, QuestAppTypeEnum.ERP).removeIf(unhidden);
      company.getHiddenIdentifiersByCategory(categoryParam, QuestAppTypeEnum.COMPANY).removeIf(unhiddenForCompanyPortal);
      company.getHiddenIdentifiersByCategory(categoryParam, QuestAppTypeEnum.INVESTOR).removeIf(unhiddenForInvestor);

      CategorySpreadsheetConfiguration configuration = company.getCategorySpreadsheetConfiguration(
          categoryParam);
      configuration.getCustomAffectationTemplates().clear();
      List<Template> templates = configurationDto.getTemplates().stream()
          .map(templateDto -> templateRepository.findById(templateDto.getId()).orElseThrow())
          .toList();
      configuration.getCustomAffectationTemplates().addAll(templates);
      categorySpreadsheetConfigurationRepository.save(configuration);
    } else {
      List<Parameter> categoryParams = parameterRepository.findByTypeAndActiveTrue(
          ParameterTypeEnum.METRIC_CATEGORY);
      for (Parameter categ : categoryParams) {
        company.getHiddenIdentifiersByCategory(categ, QuestAppTypeEnum.ERP).removeIf(unhidden);
        company.getHiddenIdentifiersByCategory(categ, QuestAppTypeEnum.COMPANY).removeIf(unhiddenForCompanyPortal);
        company.getHiddenIdentifiersByCategory(categ, QuestAppTypeEnum.INVESTOR).removeIf(unhiddenForInvestor);

        CategorySpreadsheetConfiguration configuration = company.getCategorySpreadsheetConfiguration(
            categ);
        configuration.getCustomAffectationTemplates().clear();
        List<Template> templates = configurationDto.getTemplates().stream()
            .map(templateDto -> templateRepository.findById(templateDto.getId()).orElseThrow())
            .filter(template -> template.getCategoryParam().getId().equals(categ.getId()))
            .toList();
        configuration.getCustomAffectationTemplates().addAll(templates);
        categorySpreadsheetConfigurationRepository.save(configuration);
      }

    }

  }

  @Override
  public MetricConfigurationDto getCompanyMetricConfiguration(Long companyId, String category) {
    MetricConfigurationDto result = new MetricConfigurationDto();
    Company company = companyRepository.findById(companyId).orElseThrow();
    if (category != null && !category.equals("null")) {
      Parameter categoryParam = utils.getParameterFromStringCategory(category);

      CategorySpreadsheetConfiguration categorySpreadsheetConfiguration = company.getCategorySpreadsheetConfiguration(
          categoryParam);
      result.getTemplates().addAll(templateMapper.templateSetToTemplateDtoSet(
          categorySpreadsheetConfiguration.getCustomAffectationTemplates()));
      result.setIdentifiers(
          categorySpreadsheetConfiguration.getIdentifiers().stream().map(Period::getIdentifier)
              .toList());
    } else {
      List<Parameter> allCategories = parameterRepository.findAllByTypeAndActiveTrue(
          ParameterTypeEnum.METRIC_CATEGORY);
      for (Parameter cat : allCategories) {
        CategorySpreadsheetConfiguration categorySpreadsheetConfiguration = company.getCategorySpreadsheetConfiguration(
            cat);
        result.getTemplates().addAll(templateMapper.templateSetToTemplateDtoSet(
            categorySpreadsheetConfiguration.getCustomAffectationTemplates()));
        result.getIdentifiers().addAll(
            categorySpreadsheetConfiguration.getIdentifiers().stream().map(Period::getIdentifier)
                .toList());
      }

    }

    return result;
  }

  @Override
  public MetricConfigurationDto getCompanyEntryMetricConfiguration(Long companyId) {
    Company company = companyRepository.findById(companyId).orElse(null);
    MetricConfigurationDto dto = null;
    if (company.getEntryMetricConfiguration() != null) {
      dto = metricTemplateInstanceMapper.metricConfigurationToMetricConfigurationDto(
          company.getEntryMetricConfiguration());
    } else {
      dto = new MetricConfigurationDto();
      TemplatePeriodsTemplatesVisibility templatePeriodsTemplatesVisibility = utils.getAllMetricRulesByCompany(
          companyId, null);
      List<TemplatePeriod> rules = templatePeriodsTemplatesVisibility.getTemplatePeriods();
      if (!rules.isEmpty()) {
        for (TemplatePeriod templatePeriod : rules) {
          if (templatePeriod.getTemplate() != null) {
            dto.getTemplates()
                .add(this.templateMapper.templateToTemplateDto(templatePeriod.getTemplate()));
          }
        }
      } else {
        dto.setTemplates(this.templateService.getAllTemplates());
      }
    }
    return dto;
  }

  @Override
  public void saveCompanyEntryMetricConfiguration(Long companyId,
      MetricConfigurationDto configuration) {
    Company company = companyRepository.findById(companyId).orElse(null);
    MetricConfiguration config = metricTemplateInstanceMapper.metricConfigurationDtoToMetricConfiguration(
        configuration);
    config = metricConfigurationRepository.save(config);
    company.setEntryMetricConfiguration(config);
    companyRepository.save(company);
  }

  @Override
  @Transactional
  public List<MetricTemplateInstanceDto> saveMetricConfigurationIdentifiersSet(Long companyId,
      String category,
      List<MetricIdentifierDto> dtos) {
    List<MetricTemplateInstanceDto> result = new ArrayList<>();
    Company company = companyRepository.findById(companyId).orElse(null);
    Parameter categoryParam = utils.getParameterFromStringCategory(category);
    MetricConfiguration metricConfiguration = metricConfigurationRepository.findByCompanyAndCategoryParam(
        company,
        categoryParam);
    Set<Long> metricConfigurationTemplateIds = new HashSet<>();
    boolean isFirstConfig = false;
    if (metricConfiguration != null) {
      utils.fillTemplatesIdsFromMetricConfiguration(metricConfiguration,
          metricConfigurationTemplateIds);
    } else {
      isFirstConfig = true;
      metricConfiguration = utils.createMetricConfiguration(category, company, categoryParam,
          metricConfigurationTemplateIds);
    }
    for (MetricIdentifierDto dto : dtos) {
      metricConfiguration.getIdentifiers().add(dto.getIdentifier());
      List<MetricTemplateInstance> metricTemplateInstances = metricTemplateInstanceSearchService.findAllBySpecifications(
          companyId, category,
          metricConfigurationTemplateIds);

      Map<Long, List<String>> existingIdentifiersByTemplate = new HashMap<>();
      for (MetricTemplateInstance metricTemplateInstance : metricTemplateInstances) {
        utils.fillExistingIdentifiersByTemplateMap(existingIdentifiersByTemplate,
            metricTemplateInstance);
        if (isFirstConfig) {
          metricConfiguration.getIdentifiers()
              .add(metricTemplateInstance.getPeriod().getIdentifier());
        }
      }
      metricConfiguration
          .setIdentifiers(new ArrayList<String>(new HashSet(metricConfiguration.getIdentifiers())));
      metricConfiguration = metricConfigurationRepository.save(metricConfiguration);
      companyRepository.save(company);

      for (MetricTemplateInstanceDto instance : dto.getMetricTemplateInstances()) {
        if (utils.isInstanceTemplateIdentifierNotInMap(existingIdentifiersByTemplate, instance)) {
          instance.setDate(dto.getDate());
          if (dto.getDate() == null) {
            dto.setDate(new Date());
          }
        }
        result.add(metricTemplateInstanceService.saveMetricTemplateInstance(instance));
      }
    }
    return result;
  }

  @Override
  @Transactional
  public void saveMetricConfigurationIdentifiers(Long companyId, String category, List<String> identifiers) {
    Company company = companyRepository.findById(companyId).orElse(null);
    MetricConfigurationVerbose metricConfigurationVerbose = utils.extractMetricConfiguration(company, category);
    MetricConfiguration metricConfiguration = metricConfigurationVerbose.getMetricConfiguration();
    metricConfiguration.getIdentifiers().addAll(identifiers);
    metricConfigurationRepository.save(metricConfiguration);
    companyRepository.save(company);
  }
}
