package com.africinvest.erp.service.impl.Deliverables;

import static java.util.stream.Collectors.toList;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.MetricTemplateInstanceMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.deal.HiddenIdentifierDto;
import com.africinvest.erp.dto.deal.HiddenIdentifiersDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.ResourceNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.CompanyMetricResponsibleRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Deliverables.*;
import java.util.*;
import java.util.stream.Collectors;

import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyMetricService implements ICompanyMetricService {

  private static final String AT_ENTRY = "At Entry";
  private static final String ENTRY_FIELD = "entryVisible";

  private final CompanyMetricResponsibleRepository companyMetricResponsibleRepository;

  private final ParameterRepository parameterRepository;

  private final CompanyRepository companyRepository;

  private final AIUserRepository aiUserRepository;

  private final MetricTemplateInstanceMapper metricTemplateInstanceMapper;
  private final ParameterMapper parameterMapper;

  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;
  private final IMetricUtilsService utils;
  private final IMetricTemplateInstanceSearchService metricTemplateInstanceSearchService;
  private final ICompanyMetricUtilsService companyMetricUtilsService;

  private final TemplateMapper templateMapper;
  private final ITemplateService templateService;

  private final TemplateRepository templateRepository;

  private final CompanyMapper companyMapper;
  private final CriteriaBuilderFactory criteriaBuilderFactory;
  @PersistenceContext
  private EntityManager entityManager;
  private final EntityViewManager entityViewManager;


  @Override
  public List<CompanyMetricResponsibleDto> getResponsiblesByCompanyId(Long companyId) {
    List<Parameter> categories = parameterRepository.findByTypeAndActiveTrueOrderBySortRankAsc(
        ParameterTypeEnum.METRIC_CATEGORY);
    List<CompanyMetricResponsible> companyMetricResponsibleList = companyMetricResponsibleRepository
        .findAllByCompanyIdAndCategoryParamIdIn(companyId,
            categories.stream().map(Parameter::getId).collect(toList()));
    return metricTemplateInstanceMapper.companyMetricResponsibleListToCompanyMetricReponsibleDtoList(
        companyMetricResponsibleList);
  }

  @Transactional
  @Override
  public void saveResponsibles(List<CompanyMetricResponsibleDto> companyMetricResponsibleDtoList,
      Long companyId) {
    Company company = companyRepository.findById(companyId).orElse(null);
    List<CompanyMetricResponsible> toSave = new ArrayList<>();
    for (CompanyMetricResponsibleDto companyMetricResponsibleDto : companyMetricResponsibleDtoList) {
      CompanyMetricResponsible companyMetricResponsible =
          (companyMetricResponsibleDto.getId() == null) ?
              new CompanyMetricResponsible()
              : companyMetricResponsibleRepository.findById(companyMetricResponsibleDto.getId())
                  .orElse(null);
      setCompanyMetricResponsibleInformation(companyMetricResponsible, company,
          companyMetricResponsibleDto);
      toSave.add(companyMetricResponsible);
    }
    companyMetricResponsibleRepository.saveAll(toSave);
  }

  private void setCompanyMetricResponsibleInformation(
      CompanyMetricResponsible companyMetricResponsible, Company company,
      CompanyMetricResponsibleDto companyMetricResponsibleDto) {
    companyMetricResponsible.setCompany(company);
    companyMetricResponsible.setCategoryParam(
        parameterMapper.parameterDtoToParameter(companyMetricResponsibleDto.getCategory()));
    companyMetricResponsible.getResponsibles().clear();
    companyMetricResponsibleRepository.save(companyMetricResponsible);
    if (!companyMetricResponsibleDto.getResponsibles().isEmpty()) {
      companyMetricResponsible.getResponsibles()
          .addAll(companyMetricResponsibleDto.getResponsibles()
              .stream().map(aiUserDto -> aiUserRepository.findById(aiUserDto.getId()).orElse(null))
              .collect(Collectors.toSet()));
    }
  }

  @Override
  @Transactional
  public Boolean verifyExistIdentifier(Long companyId, String identifier, String category) {
    Company company = companyRepository.findById(companyId).orElse(null);
    if (category == null || category.equals("null")) {
      if (!company.getMetricConfigurations().isEmpty()) {
        for (MetricConfiguration configuration : company.getMetricConfigurations()) {
          if (utils.compareIdentifiers(configuration.getIdentifiers(), identifier)) {
            List<Period> periods = getAllIdentifiersByCompany(companyId, category);
            String existentIdentifier = periods.stream().map(Period::getIdentifier)
                .filter(identifer -> identifer.equalsIgnoreCase(identifier)).findFirst().orElse(null);
            if (existentIdentifier == null) {
              company.getMetricConfigurations().stream().filter(metricConfiguration -> (metricConfiguration.getCategoryParam() == null))
                  .forEach(metricConfiguration -> metricConfiguration.getIdentifiers()
                      .removeIf(anIdentifier -> anIdentifier.equalsIgnoreCase(identifier)));
              return false;
            }
            return true;
          }
        }
        List<String> identifiers = metricTemplateInstanceRepository.findAllIdentifiersByCompanyId(companyId);
        if (identifiers != null) {
          return utils.compareIdentifiers(identifiers, identifier);
        }
        return false;

      } else {
        List<String> identifiers = metricTemplateInstanceRepository.findAllIdentifiersByCompanyId(companyId);
        if (identifiers != null) {
          return utils.compareIdentifiers(identifiers, identifier);
        }
        return false;
      }
    } else {
      List<String> identifiers = metricTemplateInstanceRepository.findAllIdentifiersByIdAndCategory(companyId, category);
      if (identifiers != null) {
        return utils.compareIdentifiers(identifiers, identifier);
      }
      return false;
    }
  }

  @Override
  public List<Period> getAllIdentifiersByCompany(Long companyId, String category) {
    List<Period> periods;
    if (category == null || category.equals("null")) {
      periods = metricTemplateInstanceRepository.findAllPeriodById(companyId);
    } else {
      Company company = companyRepository.findById(companyId).orElse(null);
      Parameter cat = parameterRepository.findParameterByValueAndTypeAndActiveTrue(category, ParameterTypeEnum.METRIC_CATEGORY).get(0);
      periods = company.getAllFromSpreadsheetConfiguration(cat);
    }
    return periods;
  }

  @Override
  public HiddenIdentifiersDto getAllHiddenIdentifiersByCompanyAndCategory(Long companyId, String category) {
    Company company = companyRepository.findById(companyId).orElse(null);

    HiddenIdentifiersDto hiddenIdentifiersDto = new HiddenIdentifiersDto();
    if (company == null) {
      return hiddenIdentifiersDto;
    }

    Parameter categoryParam = utils.getParameterFromStringCategory(category);

    if (categoryParam == null) {
      List<Parameter> categoryParams = parameterRepository.findByTypeAndActiveTrue(ParameterTypeEnum.METRIC_CATEGORY);

      for (Parameter categoryParameter : categoryParams) {
        hiddenIdentifiersDto.getHiddenIdentifiers().addAll(company.getHiddenIdentifiersByCategory(categoryParameter, QuestAppTypeEnum.ERP));
        hiddenIdentifiersDto.getHiddenIdentifiersForCompanyPortal()
            .addAll(company.getHiddenIdentifiersByCategory(categoryParameter, QuestAppTypeEnum.COMPANY));
        hiddenIdentifiersDto.getHiddenIdentifiersForInvestorPortal()
            .addAll(company.getHiddenIdentifiersByCategory(categoryParameter, QuestAppTypeEnum.INVESTOR));
      }
    } else {
      hiddenIdentifiersDto = new HiddenIdentifiersDto(
          company.getHiddenIdentifiersByCategory(categoryParam, QuestAppTypeEnum.ERP),
          company.getHiddenIdentifiersByCategory(categoryParam, QuestAppTypeEnum.COMPANY),
          company.getHiddenIdentifiersByCategory(categoryParam, QuestAppTypeEnum.INVESTOR)
      );
    }
    return hiddenIdentifiersDto;
  }


  @Override
  @Transactional
  public Map<String, List<MetricValueDto>> getCompanyEntryMetricsByCompany(Long companyId, String category, MetricFilterDto filter,
      QuestAppTypeEnum modeType) {

    Company company = companyRepository.findById(companyId).orElse(null);
    Set<Long> templateIds = new HashSet<>();
    List<Long> scenario = new ArrayList<>();
    List<String> identifiers = new ArrayList<>();
    for (TemplateDto template : filter.getTemplates()) {
      templateIds.add(template.getId());
    }
    for (OrderedParameterDto scenarioParam : filter.getScenario()) {
      scenario.add(scenarioParam.getId());
    }
    MetricConfigurationDto config = getCompanyEntryConfiguration(company, templateIds);
    identifiers.add(AT_ENTRY);
    if (!config.isExist()) {
      return new HashMap<>();
    }
    List<MetricTemplateInstance> metricTemplateInstances = metricTemplateInstanceSearchService.findAllBySpecifications(companyId, category,
        templateIds, identifiers,
        scenario);
    return companyMetricUtilsService.generateCompanyRelatedMetricsMap(metricTemplateInstances, config.isAdaptable(), ENTRY_FIELD, modeType,
        null,
        filter.getDealMetricInfo());

  }

  @Transactional
  public MetricConfigurationDto getCompanyEntryConfiguration(Company company, Set<Long> templateIds) {
    MetricConfigurationDto configuration = new MetricConfigurationDto();
    TemplatePeriodsTemplatesVisibility templatePeriodsTemplatesVisibility = utils.getAllMetricRulesByCompany(company.getId(), null);
    if (company.getEntryMetricConfiguration() != null) {
      MetricConfiguration config = company.getEntryMetricConfiguration();
      configuration.setIdentifiers(config.getIdentifiers());
      configuration.setSort(config.isSort());
      configuration.setNbOfColumns(config.getNbOfColumns());
      configuration.setAdaptable(config.isAdaptable());
      if (!config.getTemplates().isEmpty()) {
        for (Template template : config.getTemplates()) {
          configuration.getTemplates().add(templateMapper.templateToTemplateDto(template));
        }
      }
      if (templateIds.isEmpty()) {
        for (Template template : config.getTemplates()) {
          templateIds.add(template.getId());
        }
      }
      // ADD TEMPLATEs IF FORCED VISIBILITY RULE IS TRUE
      if (templatePeriodsTemplatesVisibility.isForcedVisibilityRule()) {
        for (Template template : this.templateService.getTemplatesByCategory(null)) {
          templateIds.add(template.getId());
        }
      }
    } else {
      List<TemplatePeriod> rules = templatePeriodsTemplatesVisibility.getTemplatePeriods();
      if (!rules.isEmpty()) {
        if (templateIds.isEmpty()) {
          for (TemplatePeriod templatePeriod : rules) {
            if (templatePeriod.getTemplate() != null) {
              templateIds.add(templatePeriod.getTemplate().getId());
            }
          }
        }
        // ADD TEMPLATE IF FORCED VISIBILITY RULE IS TRUE
        if (templatePeriodsTemplatesVisibility.isForcedVisibilityRule()) {
          for (Template template : this.templateService.getTemplatesByCategory(null)) {
            templateIds.add(template.getId());
          }
        }
      } else {
        if (templateIds.isEmpty()) {
          for (Template template : this.templateService.getTemplatesByCategory(null)) {
            templateIds.add(template.getId());
          }
        }
      }
    }
    return configuration;
  }

  @Override
  public List<TemplateDto> getAllTemplatesMetricsByCompanyAndCategory(Long companyId, String category) {
    List<Template> templates = templateRepository.findAllBySpecificMetricMetaIsNull();
    Company company = companyRepository.findById(companyId).orElse(null);
    company.getSpecificMetricMetaList().stream()
        .filter(specificMetricMeta -> specificMetricMeta.getCategoryParam().getValue().equals(category)).findFirst()
        .ifPresent(specific -> templates.add(specific.getSpecificTemplate()));
    return templateMapper.templateListToTemplateDtoList(templates);
  }

  @Override
  @Transactional
  public void hideSpreadsheetColumn(Long companyId, String category, MetricIdentifierDto identifierDto) {
    Company company = companyRepository.findById(companyId).orElseThrow();
    Parameter categoryParam = utils.getParameterFromStringCategory(category);
    if (categoryParam == null) {
      List<Parameter> categoryParams = parameterRepository.findByTypeAndActiveTrue(ParameterTypeEnum.METRIC_CATEGORY);
      for (Parameter categoryParameter : categoryParams) {
        company.getHiddenIdentifiersByCategory(categoryParameter, identifierDto.getModeType()).add(identifierDto.getIdentifier());
      }
    } else {
      company.getHiddenIdentifiersByCategory(categoryParam, identifierDto.getModeType()).add(identifierDto.getIdentifier());
    }
  }

  @Transactional
  @Override
  public void unHideSpreadsheetColumn(Long companyId, String category, MetricIdentifierDto identifierDto) {
    Company company = companyRepository.findById(companyId).orElseThrow();
    Parameter categoryParam = utils.getParameterFromStringCategory(category);
    if (categoryParam == null) {
      List<Parameter> categoryParams = parameterRepository.findByTypeAndActiveTrue(ParameterTypeEnum.METRIC_CATEGORY);
      for (Parameter categoryParameter : categoryParams) {
        company.getHiddenIdentifiersByCategory(categoryParameter, identifierDto.getModeType()).remove(identifierDto.getIdentifier());
      }
    } else {
      company.getHiddenIdentifiersByCategory(categoryParam, identifierDto.getModeType()).remove(identifierDto.getIdentifier());
    }
  }

  @Override
  public HiddenIdentifierDto isIdentifierHidden(Long companyId, String category, String identifier) throws CompanyNotFoundException {
    Boolean isHiddenForCompany = isIdentifierHiddenForModeType(companyId, category, identifier, QuestAppTypeEnum.COMPANY);
    Boolean isHiddenForInvestor = isIdentifierHiddenForModeType(companyId, category, identifier, QuestAppTypeEnum.INVESTOR);
    return new HiddenIdentifierDto(isHiddenForCompany, isHiddenForInvestor);
  }

  @Override
  public Boolean isIdentifierHiddenForModeType(Long companyId, String category, String identifier, QuestAppTypeEnum modeType)
      throws CompanyNotFoundException {
    Company company = companyRepository.findById(companyId)
        .orElseThrow(CompanyNotFoundException::new);

    Parameter categoryParam = utils.getParameterFromStringCategory(category);

    return categoryParam == null
        ? isHiddenForAllCategories(company, modeType, identifier)
        : company.getHiddenIdentifiersByCategory(categoryParam, modeType).contains(identifier);
  }

  private Boolean isHiddenForAllCategories(Company company, QuestAppTypeEnum modeType, String identifier) {
    List<Parameter> categoryParams = parameterRepository.findByTypeAndActiveTrue(ParameterTypeEnum.METRIC_CATEGORY);

    for (Parameter categoryParameter : categoryParams) {
      if (company.getHiddenIdentifiersByCategory(categoryParameter, modeType).contains(identifier)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public List<String> getCompanyNamesWithMetrics() {
    List<String> companyNames = companyRepository.findCompaniesWithMetrics()
            .stream()
            .map(Company::getName)
            .collect(Collectors.toList());

    if (companyNames.isEmpty()) {
      throw new ResourceNotFoundException("No companies with metrics found.");
    }

    return companyNames;
  }

}
