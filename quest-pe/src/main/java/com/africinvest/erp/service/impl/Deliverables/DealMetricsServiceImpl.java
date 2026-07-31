package com.africinvest.erp.service.impl.Deliverables;

import static java.util.stream.Collectors.toList;

import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.converters.mappers.TemplateMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.task.DeliverableTaskInstance;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.ai.AiInsightDTO;
import com.africinvest.erp.dto.ai.AiProvider;
import com.africinvest.erp.dto.ai.gemini.GeminiRequestDto;
import com.africinvest.erp.dto.ai.openAi.OpenAiTextRequestDto;
import com.africinvest.erp.dto.ai.questAi.AiMode;
import com.africinvest.erp.dto.ai.questAi.Prompt;
import com.africinvest.erp.dto.ai.questAi.QuestAiRequest;
import com.africinvest.erp.dto.ai.questAi.QuestAiResponse;
import com.africinvest.erp.dto.deal.DealMetricInfoDto;
import com.africinvest.erp.dto.deal.DealMetrics;
import com.africinvest.erp.dto.deal.DealMetricsWithContextDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deliverable.DeliverablePeriodTaskInstanceRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.repository.parameter.OrderedParameterRepository;
import com.africinvest.erp.repository.specification.MetricTemplateInstanceSpecification;
import com.africinvest.erp.repository.task.DeliverableTaskInstanceRepository;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Deliverables.*;
import com.africinvest.erp.service.Investor.IInvestorScenariosVisibilityService;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.ai.client.IQuestAiClient;
import com.africinvest.erp.service.api.IAiChatService;
import com.africinvest.erp.service.prompt.IPromptBuilderService;
import com.africinvest.utils.IdentifierComparator;
import com.africinvest.utils.prompt.AiPrompt;
import com.africinvest.utils.prompt.OpenAiPrompt;
import com.africinvest.utils.prompt.QuestAiPrompt;
import java.security.Principal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealMetricsServiceImpl implements IDealMetricsService {

  private static final String AT_ENTRY = "At Entry";
  private static final String SUMMARY_FIELD = "visible";

  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;

  private final CompanyRepository companyRepository;

  private final IInvestorScenariosVisibilityService investorScenariosVisibilityService;

  private final IMetricExchangeRateService metricExchangeRateService;

  private final ISpreadsheetService spreadsheetService;

  private final IMetricUtilsService utils;
  private final IMetricTemplateInstanceSearchService metricTemplateInstanceSearchService;
  private final ICompanyMetricUtilsService companyMetricUtilsService;
  private final IMetricValueService metricValueService;
  private final IAiChatService<OpenAiTextRequestDto> openAiApiService;
  private final DeliverableTaskInstanceRepository deliverableTaskInstanceRepository;
  private final DeliverablePeriodTaskInstanceRepository deliverablePeriodTaskInstanceRepository;

  private final TemplateMapper templateMapper;

  private final ITemplateInstanceService templateInstanceService;

  private final TemplateRepository templateRepository;


  private final OrderedParameterRepository orderedParameterRepository;
  private final IAiInsightsService aiInsightsService;
  private final AIUserService userService;
  private final IPromptBuilderService promptBuilderService;
  private final IAiChatService<GeminiRequestDto> geminiApiService;
    private final AiClientProperties aiClientProperties;
  private final IDealService dealService;

  private final DealRepository dealRepository;

  private final IWorkflowService workflowService;
  private final ChatClient simpleChatClient;


  @Override
  @SuppressWarnings("Duplicates")
  public DealMetrics getMetricsByCompany(Long companyId, String category, MetricFilterDto filter, QuestAppTypeEnum modeType) {
    Company company = companyRepository.findById(companyId).orElseThrow();
    MetricTemplateInstanceSpecification specification = new MetricTemplateInstanceSpecification();
    convertFilterToSpecification(
        filter,
        specification.getTemplates(),
        specification.getScenarios(),
        specification.getYears(),
        specification.getPeriodicity());
    return getTemplatesMetricsByCompany(company, category, filter, specification.getTemplates(),
        specification, modeType);
  }

  @Override
  @Transactional(readOnly = true)
  public DealMetrics getMetricsByCompanyAndDeal(Long companyId, Long dealId, String category) {
    MetricFilterDto filter = new MetricFilterDto();
    MetricFilterDto filteredParameters = this.getFilterParameters(companyId, category);
    DealMetricInfoDto dealMetricInfo = this.dealService.getDealMetricInfo(dealId);
    filter.setDealMetricInfo(dealMetricInfo);
    filter.setTemplates(filteredParameters.getTemplates());
    return getMetricsByCompany(companyId, category, filter, QuestAppTypeEnum.ERP);
  }

  @Override
  public Map<String, List<MetricValueDto>> getInvestPortalMetricsByCompany(Long companyId,
      String category,
      MetricFilterDto filter) {
    Company company = companyRepository.findById(companyId).orElse(null);
    MetricTemplateInstanceSpecification specification = new MetricTemplateInstanceSpecification();
    convertFilterToSpecification(filter, specification.getTemplates(), specification.getScenarios(),
        specification.getYears(), specification.getPeriodicity());
    MetricConfigurationDto companyMetricConfiguration = getCompanyConfiguration(company, category,
        new HashSet<>(specification.getTemplates()), QuestAppTypeEnum.INVESTOR);
    Integer numberOfColumns = companyMetricConfiguration.getNbOfColumns();
    specification.setIdentifiers(companyMetricConfiguration.getIdentifiers());
    if (specification.getScenarios().isEmpty()) {
      List<OrderedParameterDto> visibleScenarios = this.investorScenariosVisibilityService.getScenariosVisibility()
          .getScenarios();
      if (!visibleScenarios.isEmpty()) {
        for (OrderedParameterDto scenarioDto : visibleScenarios) {
          specification.getScenarios().add(scenarioDto.getId());
        }
      }
    }
    List<MetricTemplateInstance> metricTemplateInstances = metricTemplateInstanceSearchService.findAllBySpecificationReturnEmptyIfScenarioEmpty(
        companyId, category, new HashSet<>(specification.getTemplates()),
        specification.getIdentifiers(),
        specification.getScenarios(), specification.getYears(), specification.getPeriodicity());
    List<MetricTemplateInstance> atEntryInstances;
    MetricFilterDto params = getFilterParameters(companyId, category);
    List<Long> financialTemplatesId = params.getTemplates().stream().map(TemplateDto::getId)
        .collect(toList());
    if (category.equals("null")) {
      atEntryInstances = metricTemplateInstanceRepository.findAllByCompanyIdAndPeriodIdentifier(
          companyId,
          AT_ENTRY);
    } else {
      atEntryInstances = metricTemplateInstanceRepository.findAllByCompanyIdAndPeriodIdentifierAndCategory(
          companyId, AT_ENTRY, category, financialTemplatesId);
    }
    metricTemplateInstances.addAll(atEntryInstances);
    Map<String, List<MetricValueDto>> map = companyMetricUtilsService.generateCompanyRelatedMetricsMap(
        metricTemplateInstances,
        companyMetricConfiguration.isAdaptable(), SUMMARY_FIELD, QuestAppTypeEnum.INVESTOR, null,
        filter.getDealMetricInfo());
    List<Long> templateIds = specification.getTemplates();
    List<String> identifiers = specification.getIdentifiers();
    if (!templateIds.isEmpty()) {
      for (MetricTemplateInstance metricTemplateInstance : metricTemplateInstances) {
        templateIds.remove(metricTemplateInstance.getTemplate().getId());
      }
    }
    if (companyMetricConfiguration.isSort()) {
      return companyMetricUtilsService.getCompanyMetricsIfSortedTrue(companyMetricConfiguration, numberOfColumns, map,
          templateIds,
          identifiers, QuestAppTypeEnum.INVESTOR);
    } else {
      return companyMetricUtilsService.getCompanyMetricsIfSortedFalse(companyMetricConfiguration, numberOfColumns, map,
          templateIds,
          identifiers, QuestAppTypeEnum.INVESTOR);
    }
  }

  public DealMetrics getTemplatesMetricsByCompany(Company company, String category,
      MetricFilterDto filter, List<Long> templatesIds,
      MetricTemplateInstanceSpecification specification, QuestAppTypeEnum modeType) {
    DealMetrics dealMetrics = new DealMetrics();
    Map<String, List<MetricValueDto>> result;
    if (!templatesIds.isEmpty()) {
      MetricConfigurationDto companyMetricConfiguration = getCompanyConfiguration(company, category,
          new HashSet<>(templatesIds), modeType);
      Integer numberOfColumns = companyMetricConfiguration.getNbOfColumns();

      List<Period> spreadsheetIdentifiers = spreadsheetService.getSpreadsheetIdentifiersByCompanyAndCategoryOpt(
          company.getId(), category, modeType);
      spreadsheetIdentifiers = applyFilter(filter, spreadsheetIdentifiers);
      specification.setIdentifiers(
          spreadsheetIdentifiers.stream().map(Period::getIdentifier).toList());

      List<MetricTemplateInstance> metricTemplateInstances = metricTemplateInstanceSearchService.findAllBySpecifications(
          company.getId(), category,
          new HashSet<>(templatesIds), specification.getIdentifiers(),
          specification.getScenarios(), specification.getYears(), specification.getPeriodicity());
      //Calculate Metrics
      Map<String, List<MetricValueDto>> identifierToAllMetrics = companyMetricUtilsService.generateCompanyRelatedMetricsMap(
          metricTemplateInstances, companyMetricConfiguration.isAdaptable(), SUMMARY_FIELD, modeType,
          filter.getEntreeDate(), filter.getDealMetricInfo());
      metricValueService.updateFormula(identifierToAllMetrics);
      //Recalculate identifierToAllMetrics after updating formula values
      identifierToAllMetrics = companyMetricUtilsService.generateCompanyRelatedMetricsMap(
          metricTemplateInstances, companyMetricConfiguration.isAdaptable(), SUMMARY_FIELD, modeType,
          filter.getEntreeDate(), filter.getDealMetricInfo());
      //ADD new periods
      this.addMissingIdentifiersToTheMap(filter, spreadsheetIdentifiers, identifierToAllMetrics);
      List<String> identifiers = specification.getIdentifiers();
      if (!templatesIds.isEmpty()) {
        for (MetricTemplateInstance metricTemplateInstance : metricTemplateInstances) {
          templatesIds.remove(metricTemplateInstance.getTemplate().getId());
        }
      }
      //Get Periods Identifiers when forex rate is invalid
      List<String> invalidForexRatePeriods = metricExchangeRateService.checkForexRateInfoValidityForMetricTemplateInstances(
          spreadsheetIdentifiers, filter.getDealMetricInfo());
      dealMetrics.setInvalidForexRatePeriods(invalidForexRatePeriods);
      dealMetrics.setIdentifierRateMap(this.getForexRatesForEachIdentifier(spreadsheetIdentifiers, filter.getDealMetricInfo()));
      if (companyMetricConfiguration.isSort()) {
        result = companyMetricUtilsService.getCompanyMetricsIfSortedTrue(companyMetricConfiguration, numberOfColumns,
            identifierToAllMetrics, templatesIds,
            identifiers, modeType);
      } else {
        result = companyMetricUtilsService.getCompanyMetricsIfSortedFalse(companyMetricConfiguration, numberOfColumns,
            identifierToAllMetrics, templatesIds,
            identifiers, modeType);
      }
      result = companyMetricUtilsService.deleteUnselectedItems(result, filter.getUnselectedMetrics(),
          filter.getUnselectedGroups());
      dealMetrics.setExcelLikeData(result);
      TreeSet<Date> entreeDates = (TreeSet<Date>) utils.extractEntreeDates(metricTemplateInstances);
      dealMetrics.setEntree(entreeDates.descendingSet());
      dealMetrics.setSortedIdentifiers(getSortedIdentifiers(dealMetrics.getExcelLikeData()));
    }
    dealMetrics.setDisabledIdentifiers(spreadsheetService.getDisabledIdentifiersByCompanyAndCategory(company.getId(), category));
    dealMetrics.setHasSpecificMetrics(!company.getSpecificMetricMetaList().isEmpty());
    setAtEntryAtExitIdentifiers(dealMetrics, company);
    setEmptyGroups(dealMetrics, templatesIds);
    return dealMetrics;
  }

  public Map<String, String> getForexRatesForEachIdentifier(List<Period> spreadsheetIdentifiers,
      DealMetricInfoDto dealMetricInfo) {
    Map<String, String> periodsForexRatesMap = new HashMap<>();
    if (dealMetricInfo != null && Boolean.TRUE.equals(dealMetricInfo.getIsFCY())) {
      for (Period spreadsheetIdentifier : spreadsheetIdentifiers) {
        LocalDate forexDate = this.checkForexRateInfoValidity(dealMetricInfo, spreadsheetIdentifier);
        String identifier = spreadsheetIdentifier.getIdentifier();
        if (forexDate != null) {
          periodsForexRatesMap.put(identifier, String.valueOf(forexDate));
        } else {
          periodsForexRatesMap.put(identifier, null);
        }
      }
    }
    return periodsForexRatesMap;
  }

  public LocalDate checkForexRateInfoValidity(DealMetricInfoDto dealMetricInfo, Period period) {
    LocalDate forexRateInfo = null;
    if (dealMetricInfo != null && period != null) {
      forexRateInfo = this.metricExchangeRateService.getForexRateByIdentifier(dealMetricInfo, period, true);
    }
    return forexRateInfo;
  }


  @Override
  public Map<String, List<MetricValueDto>> getTaskMetricsByCompany(Long deliverableTaskInstanceId,
      String category,
      MetricFilterDto filter) {
    DeliverableTaskInstance taskInstance = deliverableTaskInstanceRepository.findById(
        deliverableTaskInstanceId).orElseThrow();
    Company company = companyRepository.findById(taskInstance.getCompanyValidator().getId())
        .orElseThrow();
    MetricTemplateInstanceSpecification specification = new MetricTemplateInstanceSpecification();
    convertFilterToSpecification(filter, specification.getTemplates(), specification.getScenarios(),
        specification.getYears(), specification.getPeriodicity());
    MetricConfigurationDto companyMetricConfiguration = getCompanyConfiguration(company, category,
        new HashSet<>(specification.getTemplates()), QuestAppTypeEnum.COMPANY);
    Integer numberOfColumns = companyMetricConfiguration.getNbOfColumns();
    specification.setIdentifiers(companyMetricConfiguration.getIdentifiers());
    List<DeliverablePeriodTaskInstance> deliverablePeriodTaskInstanceList = deliverablePeriodTaskInstanceRepository
        .findByTaskInstanceId(taskInstance.getId());
    Map<String, List<MetricValueDto>> map = companyMetricUtilsService.generateCompanyRelatedMetricsMapFromPeriodTaskInstance(
        deliverablePeriodTaskInstanceList, companyMetricConfiguration.isAdaptable(), SUMMARY_FIELD,
        new HashSet<>(specification.getTemplates()));
    metricValueService.updateFormula(map);

    System.out.println("Map Size is " + map.size());
    List<Long> templateIds = specification.getTemplates();
    List<DeliverablePeriodTaskInstance> deliverablePeriodTaskInstances = new ArrayList<>();
    // TODO block if below is useless since deliverablePeriodTaskInstances is ALWAYS
    // empty
    if (!templateIds.isEmpty()) {
      for (DeliverablePeriodTaskInstance deliverablePeriodTaskInstance : deliverablePeriodTaskInstances) {
        if (templateIds.contains(
            deliverablePeriodTaskInstance.getTemplateData().getTemplateInstance().getTemplate()
                .getId())) {
          templateIds.remove(deliverablePeriodTaskInstance.getTemplateData().getTemplateInstance()
              .getTemplate().getId());
          deliverablePeriodTaskInstances.add(deliverablePeriodTaskInstance);
        }
      }
    }
    if (companyMetricConfiguration.isSort()) {
      return companyMetricUtilsService.getCompanyMetricsIfSortedTrue(companyMetricConfiguration, numberOfColumns, map,
          templateIds,
          new ArrayList<>(map.keySet()), QuestAppTypeEnum.COMPANY);
    } else {
      return companyMetricUtilsService.getCompanyMetricsIfSortedFalse(companyMetricConfiguration, numberOfColumns, map,
          templateIds,
          new ArrayList<>(map.keySet()), QuestAppTypeEnum.COMPANY);
    }
  }

  @Transactional
  public void convertFilterToSpecification(MetricFilterDto filter, List<Long> templateIds,
      List<Long> scenario,
      List<Integer> years, List<PeriodTypeEnum> periodicity) {
    Set<Long> templateIdSet = new HashSet<>();
    for (TemplateDto template : filter.getTemplates()) {
      templateIdSet.add(template.getId());
    }
    for (OrderedParameterDto scenarioParam : filter.getScenario()) {
      scenario.add(scenarioParam.getId());
    }
    years.addAll(filter.getYears());
    for (PeriodTypeEnum periodTypeEnum : filter.getPeriodicity()) {
      periodicity.add(PeriodTypeEnum.valueOf(periodTypeEnum.toString()));
    }
    templateIds.addAll(templateIdSet);
  }

  @Transactional
  public MetricConfigurationDto getCompanyConfiguration(Company company, String category,
      Set<Long> templateIds, QuestAppTypeEnum modeType) {
    MetricConfigurationDto result = new MetricConfigurationDto();
    Parameter categoryParam = utils.getParameterFromStringCategory(category);
    if (categoryParam != null) {
      result.getTemplates().clear();
      result.getTemplates().addAll(templateMapper.templateSetToTemplateDtoSet(
          company.getCategorySpreadsheetConfiguration(categoryParam).getCustomAffectationTemplates()
      ));
    }
    result.setIdentifiers(
        company.getFromSpreadsheetConfiguration(categoryParam, modeType).stream().map(Period::getIdentifier)
            .toList());
    return result;
  }

  @Override
  /* return templates and scenarios only */
  public MetricFilterDto getFilterParameters(Long companyId, String category) {
    return metricTemplateInstanceSearchService.getFilterParameters(companyId, category);
  }


  private List<Period> applyFilter(MetricFilterDto filter, List<Period> spreadsheetIdentifiers) {
    return spreadsheetIdentifiers.stream().filter(period -> {
      List<String> years = filter.getYears().stream().map(Object::toString).toList();
      boolean isMatchYear = period.getIdentifier() == null
          || years.isEmpty() || years.stream().anyMatch(period.getIdentifier()::contains);
      boolean isMatchPeriodicity =
          filter.getPeriodicity().isEmpty() || filter.getPeriodicity().stream()
              .anyMatch(periodTypeEnum -> periodTypeEnum.equals(period.getPeriodType()));
      boolean isMatchScenario = filter.getScenario().isEmpty() || filter.getScenario().stream()
          .anyMatch(
              orderedParameterDto -> period.getScenario() != null && orderedParameterDto.getId()
                  .equals(period.getScenario().getId()));
      return isMatchYear && isMatchPeriodicity && isMatchScenario;
    }).toList();
  }

  private void addMissingIdentifiersToTheMap(MetricFilterDto filter,
      List<Period> spreadsheetIdentifiers,
      Map<String, List<MetricValueDto>> identifierToAllMetrics) {
    spreadsheetIdentifiers.forEach(period -> {
      if (!identifierToAllMetrics.containsKey(period.getIdentifier())) {
        List<String> years = filter.getYears().stream().map(Object::toString).toList();
        boolean isMatchYear = period.getIdentifier() == null
            || years.isEmpty() || years.stream().anyMatch(period.getIdentifier()::contains);
        boolean isMatchPeriodicity =
            filter.getPeriodicity().isEmpty() || filter.getPeriodicity().stream()
                .anyMatch(periodTypeEnum -> periodTypeEnum.equals(period.getPeriodType()));
        boolean isMatchScenario = filter.getScenario().isEmpty() || filter.getScenario().stream()
            .anyMatch(
                orderedParameterDto -> period.getScenario() != null && orderedParameterDto.getId()
                    .equals(period.getScenario().getId()));
        if (isMatchYear && isMatchPeriodicity && isMatchScenario
            && period.getIdentifier() != null && !"".equals(period.getIdentifier())) {
          identifierToAllMetrics.put(period.getIdentifier(), new ArrayList<>());
        }
      }
    });
  }

  private List<String> getSortedIdentifiers(Map<String, List<MetricValueDto>> excelLikeData) {
    return excelLikeData.keySet().stream()
        .filter(s -> s != null && !s.equals(""))
        .sorted(new IdentifierComparator(orderedParameterRepository)).collect(Collectors.toList());
  }

  private void setEmptyGroups(DealMetrics dealMetrics, List<Long> templateIds) {
    List<Template> templateList = templateRepository.findAllByIdIn(templateIds);
    templateList.forEach(template -> {
      TemplateInstance templateInstance = templateInstanceService.getLastTemplateInstance(template.getId());
      JSONObject representationObject = new JSONObject(templateInstance.getRepresentation());
      JSONArray containers = representationObject.getJSONArray("components");
      for (int i = 0; i < containers.length(); i++) {
        JSONArray fieldsetComponents = containers.getJSONObject(i).getJSONArray("components");
        if (fieldsetComponents.isEmpty()) {
          TemplateGroupPair templateGroupPair = new TemplateGroupPair();
          templateGroupPair.setTemplate(template.getName());
          templateGroupPair.setGroup(containers.getJSONObject(i).getString("label"));
          dealMetrics.getEmptyGroups().add(templateGroupPair);
        }
      }
    });

  }

  private void setAtEntryAtExitIdentifiers(DealMetrics dealMetrics, Company company) {
    MetricTemplateInstance atEntryInstance = metricTemplateInstanceRepository
        .findFirstByCompanyIdAndMark(company.getId(), MetricPeriodMarkEnum.AT_ENTRY);
    MetricTemplateInstance atExitInstance = metricTemplateInstanceRepository
        .findFirstByCompanyIdAndMark(company.getId(), MetricPeriodMarkEnum.AT_EXIT);
    if (atEntryInstance != null) {
      dealMetrics.setAtEntryIdentifier(atEntryInstance.getPeriod().getIdentifier());
    }
    if (atExitInstance != null) {
      dealMetrics.setAtExitIdentifier((atExitInstance.getPeriod().getIdentifier()));
    }
  }

  @Override
  public AiInsightDTO analyseMetrics(DealMetrics dealMetrics, Long companyId, Principal principal) {

    AiProvider aiProvider = aiClientProperties.getAiProvider();

    Language language = userService.getLanguageByPrincipal(principal);

    AiInsightDTO aiInsightDTO =
        aiInsightsService.getAiInsightsByEntityIdAndLanguageAndEntityType(
            companyId, language, AiInsightEntityTypeEnum.METRIC
        );

    // Return existing valid insight
    if (aiInsightDTO != null && !aiInsightsService.isOutdatedInsight(aiInsightDTO.getId())) {
      return aiInsightDTO;
    }

    // Generate new analysis
    String metricAnalysis = generateMetricsAnalysis(dealMetrics, language, aiProvider);

    // Update or create based on existence
    if (aiInsightDTO != null) {
      return aiInsightsService
          .updateAiAnalysisContent(aiInsightDTO.getId(), metricAnalysis);
    }

    return aiInsightsService
        .createAiInsights(companyId, metricAnalysis, AiInsightEntityTypeEnum.METRIC, language);

  }

  @Override
  public void enableDisableIdentifierByCompanyAndCategory(Long companyId, String category, String identifier) {
    spreadsheetService.enableDisableIdentifierByCompanyAndCategory(companyId, category, identifier);
  }

  @Override
  @Transactional(readOnly = true)
  public List<DealMetricsWithContextDto> getAllInPortfolioDealMetrics() {
    List<String> statusLabels = workflowService.getPortfolioOrExitedStatus("inPortfolio")
        .stream().map(Status::getLabel).collect(Collectors.toList());
    return dealRepository.findAllInPortfolioEagerByStatuses(statusLabels).stream()
        .map(deal -> new DealMetricsWithContextDto(
            deal.getCompany().getId(),
            deal.getId(),
            getMetricsByCompanyAndDeal(deal.getCompany().getId(), deal.getId(), "null")))
        .collect(Collectors.toList());
  }

  public String generateMetricsAnalysis(DealMetrics dealMetrics, Language language, AiProvider aiProvider) {
    List<Map<String, Object>> metricsModelDTORequest = preprocessDealMetrics(dealMetrics);

    String metricData = promptBuilderService.convertToJson(metricsModelDTORequest);
    String userPrompt = """
        Available Data:
        %s""".formatted(metricData);

    return switch (aiProvider != null ? aiProvider : AiProvider.OPEN_AI) {
      case QUEST_AI -> getResponseFromQuestAi(userPrompt, language);
      case GEMINI -> getResponseFromGemini(userPrompt, language);
      case OPEN_AI -> getResponseFromOpenAi(userPrompt, language);
    };

  }

  private List<Map<String, Object>> preprocessDealMetrics(DealMetrics dealMetrics) {
    List<Map<String, Object>> flatMetrics = new ArrayList<>();

    for (var entry : dealMetrics.getExcelLikeData().entrySet()) {
      String period = entry.getKey();
      if (period.equals(dealMetrics.getAtEntryIdentifier())) {
        period += "(At Entry)";
      }
      if (period.equals(dealMetrics.getAtExitIdentifier())) {
        period += "(At Exit)";
      }

      for (MetricValueDto metric : entry.getValue()) {
        if (metric.getValue() != null && !metric.getValue().isEmpty()) {
          Map<String, Object> row = new LinkedHashMap<>();
          row.put("period", period);
          row.put("group", metric.getGroup());
          row.put("metric", metric.getLabel());
          try {
            row.put("value", Double.parseDouble(metric.getValue()));
          } catch (NumberFormatException e) {
            row.put("value", null);
          }
          flatMetrics.add(row);
        }
      }
    }
    return flatMetrics;
  }

  private String getResponseFromQuestAi(String userPrompt, Language language) {
    String systemPrompt = promptBuilderService.addLanguageToSystemPrompt(AiPrompt.METRICS_ANALYSIS_SYSTEM_PROMPT, language);
    String response = simpleChatClient.prompt(systemPrompt).user(userPrompt).call().content();
    assert response != null;
    return response;
  }

  private String getResponseFromGemini(String userPrompt, Language language) {
    String systemPrompt = promptBuilderService.addLanguageToSystemPrompt(AiPrompt.METRICS_ANALYSIS_SYSTEM_PROMPT, language);
    GeminiRequestDto request = geminiApiService.buildRequest(systemPrompt, userPrompt);
    return geminiApiService.sendRequest(request);
  }

  private String getResponseFromOpenAi(String userPrompt, Language language) {
    String systemPrompt = promptBuilderService.addLanguageToSystemPrompt(AiPrompt.METRICS_ANALYSIS_SYSTEM_PROMPT, language);
    OpenAiTextRequestDto request = openAiApiService.buildRequest(systemPrompt, userPrompt);
    return openAiApiService.sendRequest(request);
  }

}
