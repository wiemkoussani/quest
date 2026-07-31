package com.africinvest.erp.service.impl.Deliverables;

import static java.util.stream.Collectors.toList;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.enumerations.MetricPeriodMarkEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.PeriodTypeEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.CategorySpreadsheetConfigurationRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.repository.parameter.OrderedParameterRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.specification.MetricTemplateInstanceSpecification;
import com.africinvest.erp.service.Deliverables.ICrossFormulaService;
import com.africinvest.erp.service.Deliverables.IMetricTemplateInstanceSearchService;
import com.africinvest.erp.service.Deliverables.IMetricValueUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricsAllocationRulesService;
import com.africinvest.erp.service.Investor.IInvestorScenariosVisibilityService;
import com.africinvest.utils.IdentifierComparator;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class MetricTemplateInstanceSearchServiceImpl implements IMetricTemplateInstanceSearchService {


  private final CategorySpreadsheetConfigurationRepository categorySpreadsheetConfigurationRepository;
  private final IInvestorScenariosVisibilityService investorScenariosVisibilityService;
  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;
  private final TemplateInstanceRepository templateInstanceRepository;
  private final ParameterRepository parameterRepository;
  private final OrderedParameterRepository orderedParameterRepository;
  private final TemplateMapper templateMapper;
  private final CompanyRepository companyRepository;
  private final ICrossFormulaService crossFormulaService;
  private final ParameterMapper parameterMapper;
  private final IMetricsAllocationRulesService metricsAllocationRulesService;
  private final IMetricValueUtilsService metricValueUtilsService;

  @Override
  public List<MetricTemplateInstance> findAllBySpecifications(Long companyId, String category,
      Set<Long> templateIds) {
    SpecificationConfig specificationConfig = new SpecificationConfig();
    Specification<MetricTemplateInstance> specifications = createSpecifications(companyId, category,
        templateIds,
        Collections.emptyList(), Collections.emptyList(), Collections.emptyList(),
        Collections.emptyList(),
        specificationConfig);
    return metricTemplateInstanceRepository.findAll(specifications);
  }

  @Override
  public List<MetricTemplateInstance> findAllBySpecifications(Long companyId, String category,
      Set<Long> configTemplateIds, List<String> identifiers, List<Long> scenarios) {
    SpecificationConfig specificationConfig = new SpecificationConfig();
    Specification<MetricTemplateInstance> specifications = createSpecifications(companyId, category,
        configTemplateIds, identifiers, scenarios, Collections.emptyList(), Collections.emptyList(),
        specificationConfig);
    return metricTemplateInstanceRepository.findAll(specifications);
  }

  @Override
  public List<MetricTemplateInstance> findAllBySpecifications(Long companyId, String category,
      Set<Long> configTemplateIds, List<String> identifiers, List<Long> scenarios,
      List<Integer> integers,
      List<PeriodTypeEnum> periodTypeEnums) {
    SpecificationConfig specificationConfig = new SpecificationConfig();
    Specification<MetricTemplateInstance> specifications = createSpecifications(companyId, category,
        configTemplateIds, identifiers, scenarios, integers, periodTypeEnums, specificationConfig);
    return metricTemplateInstanceRepository.findAll(specifications);
  }

  @Override
  public List<MetricTemplateInstance> findAllBySpecificationReturnEmptyIfScenarioEmpty(
      Long companyId,
      String category, Set<Long> templateIds, List<String> identifiers, List<Long> scenario,
      List<Integer> years,
      List<PeriodTypeEnum> periodicity) {
    SpecificationConfig specificationConfig = new SpecificationConfig();
    Specification<MetricTemplateInstance> specifications = createSpecifications(companyId, category,
        templateIds,
        identifiers, scenario, years, periodicity, specificationConfig);
    List<MetricTemplateInstance> metricTemplateInstances;
    if (scenario.isEmpty()) {
      metricTemplateInstances = new ArrayList<>();
    } else {
      metricTemplateInstances = metricTemplateInstanceRepository.findAll(specifications);
    }
    return metricTemplateInstances;
  }

  public Specification<MetricTemplateInstance> createSpecifications(Long companyId, String category,
      Set<Long> templateIds, List<String> identifiers, List<Long> scenario, List<Integer> years,
      List<PeriodTypeEnum> periodicity, SpecificationConfig specificationConfig) {
    return Specification
        .where(new EntitySpecification<>(
            new MetricTemplateInstanceSpecification(Arrays.asList(companyId), category,
                new ArrayList<>(templateIds), identifiers, scenario, years, periodicity),
            specificationConfig));
  }

  @Override
  public List<MetricTemplateInstance> findAllAtEntry(Long companyId, String category,
      QuestAppTypeEnum client) {
    MetricFilterDto params = getFilterParameters(companyId, category);
    List<Long> financialTemplatesId = params.getTemplates().stream().map(TemplateDto::getId)
        .collect(toList());
    MetricTemplateInstance markedAtEntry = metricTemplateInstanceRepository.findFirstByCompanyIdAndMark(
        companyId, MetricPeriodMarkEnum.AT_ENTRY);
    String atEntryIdentifier = null;
    if (markedAtEntry == null) {
      if (client.equals(QuestAppTypeEnum.ERP)) {
        atEntryIdentifier = findFirstIdentifier(companyId, category, financialTemplatesId);
      } else if (client.equals(QuestAppTypeEnum.INVESTOR)) {
        atEntryIdentifier = findFirstIdentifierInv(companyId, category, financialTemplatesId);
      }
    } else {
      atEntryIdentifier = markedAtEntry.getPeriod().getIdentifier();
    }
    List<MetricTemplateInstance> result = new ArrayList<>();
    if (atEntryIdentifier != null) {
      if (category == null || category.equals("null")) {
        result = metricTemplateInstanceRepository.findAllByCompanyIdAndPeriodIdentifier(companyId,
            atEntryIdentifier);
      } else {
        result = metricTemplateInstanceRepository.findAllByCompanyIdAndPeriodIdentifierAndCategory(
            companyId, atEntryIdentifier, category, financialTemplatesId);
      }
    }
    return result;
  }

  @Override
  public List<MetricTemplateInstance> findCrossFormulaInputs(CrossFormulaValueReqDto req,
      CrossFormula crossFormula) {
    CrossFormulaInputsDomain inputsDomain;

    if (req.getPeriod().getYear() == null) {
      return new ArrayList<>();
    }
    if (crossFormula.getPeriodicity() == null) {
      return crossFormulaService.findYearlyInputs(req, crossFormula);
    }
    switch (crossFormula.getPeriodicity()) {
      case ANNUAL:
        return crossFormulaService.findYearlyInputs(req, crossFormula);
      case HALF_YEARLY:
        inputsDomain = formatDomain(crossFormulaService.extractHalfYearlyDomain(req, crossFormula));
        logDomain(inputsDomain, req.getPeriod().getIdentifier());
        return crossFormulaService.findInputsByPeriodValues(req, crossFormula, inputsDomain);
      case QUARTERLY:
        inputsDomain = formatDomain(crossFormulaService.extractQuarterlyDomain(req, crossFormula));
        logDomain(inputsDomain, req.getPeriod().getIdentifier());
        return crossFormulaService.findInputsByPeriodValues(req, crossFormula, inputsDomain);
      case MONTHLY:
        inputsDomain = formatDomain(crossFormulaService.extractMonthlyDomain(req, crossFormula));
        logDomain(inputsDomain, req.getPeriod().getIdentifier());
        return crossFormulaService.findInputsByPeriodValues(req, crossFormula, inputsDomain);
      default:
        System.out.println("Invalid periodicity !");
    }
    return new ArrayList<>();
  }

  @Override
  /* return templates and scenarios only */
  public MetricFilterDto getFilterParameters(Long companyId, String category) {
    MetricFilterDto result = new MetricFilterDto();
    Company company = companyRepository.findById(companyId).orElseThrow();
    boolean isCategoryEqualALL = (category == null || category.equals("null"));
    if (isCategoryEqualALL) {
      List<Parameter> categoriesConjunction = parameterRepository
          .findAllByTypeAndActiveTrue(ParameterTypeEnum.METRIC_CATEGORY);
      categoriesConjunction
          .forEach(aCategory -> fillParamsByTemplateCategory(result, company, aCategory));
      company.getSpecificMetricMetaList().forEach(specificMetricMeta -> {
        result.getTemplates()
            .add(templateMapper.templateToTemplateDto(specificMetricMeta.getSpecificTemplate()));
      });
    } else {
      List<Parameter> categoryParams = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
          category,
          ParameterTypeEnum.METRIC_CATEGORY);
      SpecificMetricMeta specificMetricMeta = null;
      if (!categoryParams.isEmpty()) {
        fillParamsByTemplateCategory(result, company, categoryParams.get(0));
        specificMetricMeta = company.getMetaByCategoryId(categoryParams.get(0).getValue());

      }
      if (specificMetricMeta != null) {
        result.getTemplates()
            .add(templateMapper.templateToTemplateDto(specificMetricMeta.getSpecificTemplate()));
      }
    }
    removeDuplicateScenarios(result);
    result.setTemplates(
        new LinkedHashSet<>(moveTemplatesHasNoMetricsToTheEnd(result.getTemplates(), companyId)));
    result.getTemplates().forEach(templateDto -> {
      result.getTemplatesVerbose()
          .put(templateDto.getId(), extractMetricsGroupByTemplate(templateDto.getId()));
    });
    return result;
  }

  @Transactional
  public void fillParamsByTemplateCategory(MetricFilterDto params, Company company,
      Parameter templateCategory) {
    if (company.getCategorySpreadsheetConfiguration(templateCategory) == null) {
      CategorySpreadsheetConfiguration categorySpreadsheetConfiguration = new CategorySpreadsheetConfiguration(
          templateCategory);
      company.getSpreadsheetConfiguration().getCategorySpreadsheetConfigurationList()
          .add(categorySpreadsheetConfiguration);
      categorySpreadsheetConfigurationRepository.save(categorySpreadsheetConfiguration);
      metricsAllocationRulesService.applyTemplateAllocationRules(company, templateCategory);
    }
    params.getTemplates().addAll(templateMapper.templateSetToTemplateDtoSet(
        company.getCategorySpreadsheetConfiguration(templateCategory)
            .getCustomAffectationTemplates()));
    List<OrderedParameter> scenarios = orderedParameterRepository.findByTypeAndActiveTrueOrderBySortRankAsc(
        ParameterTypeEnum.DELIVERABLE_SCENARIO);
    scenarios.forEach(
        scenario -> params.getScenario()
            .add(parameterMapper.orderedParameterToOrderedParameterDto(scenario)));
//		if (templatePeriodsTemplatesVisibility.isForcedVisibilityRule()) {
//			addMissingTemplatesToParams(params, templateCategory);
//		}
  }

  public void removeDuplicateScenarios(MetricFilterDto params) {
    List<Long> scenarioIds = new ArrayList<>();
    List<OrderedParameterDto> res = new ArrayList<>();
    for (OrderedParameterDto scenario : params.getScenario()) {
      if (!scenarioIds.contains(scenario.getId())) {
        res.add(scenario);
        scenarioIds.add(scenario.getId());
      }
    }
    params.getScenario().clear();
    params.getScenario().addAll(res);
  }

  public List<TemplateDto> moveTemplatesHasNoMetricsToTheEnd(Set<TemplateDto> templates,
      Long companyId) {
    List<TemplateDto> result = new ArrayList<>();
    List<TemplateDto> hasNoMetrics = new ArrayList<>();
    for (TemplateDto dto : templates) {
      boolean hasMetrics = metricTemplateInstanceRepository
          .existsByTemplateInstance_TemplateIdAndCompanyId(dto.getId(), companyId);
      if (hasMetrics) {
        result.add(dto);
      } else {
        hasNoMetrics.add(dto);
      }
    }
    result.addAll(moveTemplatesHasNoDefinitionToTheEnd(hasNoMetrics));
    return result;
  }

  public List<MetricsGroupDto> extractMetricsGroupByTemplate(Long templateId) {
    List<MetricsGroupDto> result = new ArrayList<>();
    TemplateInstance lastTemplateInstance = templateInstanceRepository
        .findFirstByTemplateIdOrderByCreationTimeDesc(templateId);
    JSONObject schema = new JSONObject(lastTemplateInstance.getRepresentation());
    JSONArray components = schema.getJSONArray("components");
    for (int i = 0; i < components.length(); i++) {
      MetricsGroupDto aGroup = new MetricsGroupDto();
      aGroup.setLabel(components.getJSONObject(i).getString("label"));
      aGroup.setTemplateId(templateId);
      aGroup.setTemplateInstanceId(lastTemplateInstance.getId());
      JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < fieldsetComponents.length(); j++) {
        MetricValueDto metric = metricValueUtilsService.createMetricValue(lastTemplateInstance.getTemplate().getName(),
            components, i,
            fieldsetComponents, j);
        metric.setTemplateInstanceId(lastTemplateInstance.getId());
        aGroup.getMetrics().add(metric);
      }
      result.add(aGroup);
    }
    return result;
  }


  private String findFirstIdentifierInv(Long companyId, String category,
      List<Long> templateIdList) {
    List<MetricTemplateInstance> allInstance;
    if ("null".equals(category)) {
      allInstance = metricTemplateInstanceRepository
          .findAllByCompanyIdAndTemplateIds(companyId, templateIdList);
    } else {
      allInstance = metricTemplateInstanceRepository
          .findAllByCompanyIdAndCategoryAndTemplateIds(companyId, category, templateIdList);
    }
    if (!allInstance.isEmpty()) {
      ScenariosVisibilityParams scenariosVisibilityParams = investorScenariosVisibilityService.getScenariosVisibility();
      List<String> allIdentifier = new ArrayList<>();
      for (MetricTemplateInstance anInstance : allInstance) {
        if (isDisplayedInInvestorPortal(anInstance, scenariosVisibilityParams)) {
          allIdentifier.add(anInstance.getPeriod().getIdentifier());
        }
      }
      allIdentifier.sort(new IdentifierComparator(orderedParameterRepository));
      String firstOne = allIdentifier.get(0);
      for (MetricTemplateInstance anInstance : allInstance) {
        if (anInstance.getPeriod().getIdentifier().equalsIgnoreCase(firstOne)) {
          return anInstance.getPeriod().getIdentifier();
        }
      }
    }
    return null;
  }

  private String findFirstIdentifier(Long companyId, String category,
      List<Long> templateIdList) {
    List<MetricTemplateInstance> allInstance;
    if ("null".equals(category)) {
      allInstance = metricTemplateInstanceRepository
          .findAllByCompanyIdAndTemplateIds(companyId, templateIdList);
    } else {
      allInstance = metricTemplateInstanceRepository
          .findAllByCompanyIdAndCategoryAndTemplateIds(companyId, category, templateIdList);
    }
    if (!allInstance.isEmpty()) {
      List<String> allIdentifier = new ArrayList<>();
      for (MetricTemplateInstance anInstance : allInstance) {
        allIdentifier.add(anInstance.getPeriod().getIdentifier());
      }
      allIdentifier.sort(new IdentifierComparator(orderedParameterRepository));
      String firstOne = allIdentifier.get(0);
      for (MetricTemplateInstance anInstance : allInstance) {
        if (anInstance.getPeriod().getIdentifier().equalsIgnoreCase(firstOne)) {
          return anInstance.getPeriod().getIdentifier();
        }
      }
    }
    return null;
  }

  @SuppressWarnings("Duplicates")
  private boolean isDisplayedInInvestorPortal(MetricTemplateInstance anInstance,
      ScenariosVisibilityParams scenariosVisibilityParams) {
    return ((scenariosVisibilityParams.isWithoutScenarioIncluded()
        && anInstance.getPeriod().getScenario() == null)
        || (anInstance.getPeriod().getScenario() != null && scenariosVisibilityParams.getScenarios()
        .stream().map(ParameterDto::getId).collect(Collectors.toList())
        .contains(anInstance.getPeriod().getScenario().getId())));
  }

  private CrossFormulaInputsDomain formatDomain(CrossFormulaInputsDomain domain) {
    List<String> leftUpperCase = new ArrayList<>();
    List<String> rightUpperCase = new ArrayList<>();
    leftUpperCase = domain.getLeftPeriodValues().stream().map(String::toUpperCase)
        .collect(toList());
    rightUpperCase = domain.getRightPeriodValues().stream().map(String::toUpperCase)
        .collect(toList());
    domain.setLeftPeriodValues(leftUpperCase);
    domain.setRightPeriodValues(rightUpperCase);
    return domain;
  }

  private void logDomain(CrossFormulaInputsDomain domain, String identifier) {
    System.out.println("+---------------------------" + identifier + "--------------------------+");
    System.out.println("Left Year: " + domain.getLeftYear());
    System.out.println("Mid Year: ");
    domain.getMidYear().forEach(System.out::print);
    System.out.println("Right Year: " + domain.getRightYear());
    System.out.print("Left Period Values: ");
    domain.getLeftPeriodValues().forEach(System.out::print);
    System.out.println();
    System.out.print("Right Period Values: ");
    domain.getRightPeriodValues().forEach(System.out::print);
    System.out.println();
    System.out.println("+---------------------------------------------------------+");
  }

  private List<TemplateDto> moveTemplatesHasNoDefinitionToTheEnd(List<TemplateDto> templates) {
    List<TemplateDto> result = new ArrayList<>();
    List<TemplateDto> emptyTemplates = new ArrayList<>();
    List<TemplateDto> allNonEmptyTemplates = templateInstanceRepository.findAllNonEmptyTemplates()
        .stream()
        .map(templateMapper::templateToTemplateDto).toList();
    for (TemplateDto template : templates) {
      if (allNonEmptyTemplates.contains(template)) {
        result.add(template);
      } else {
        emptyTemplates.add(template);
      }
    }
    result.addAll(emptyTemplates);
    return result;
  }


}
