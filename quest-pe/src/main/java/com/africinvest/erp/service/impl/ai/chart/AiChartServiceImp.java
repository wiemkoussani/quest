package com.africinvest.erp.service.impl.ai.chart;


import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.dto.ai.chart.ChartExplanation;
import com.africinvest.erp.dto.ai.chart.ChartGenerationResponse;
import com.africinvest.erp.dto.ai.chart.CompanyAndCategorySelectionResponse;
import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.dto.ai.AiProvider;
import com.africinvest.erp.dto.ai.chart.PeriodSelectionResponse;
import com.africinvest.erp.dto.ai.gemini.GeminiRequestDto;
import com.africinvest.erp.dto.ai.openAi.OpenAiTextRequestDto;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.deal.DealMetrics;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.enumerations.Language;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.custom.CompanyNameNotFoundException;
import com.africinvest.erp.exception.custom.MetricsProcessingException;
import com.africinvest.erp.exception.custom.ResourceNotFoundException;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.Deliverables.ICompanyMetricService;
import com.africinvest.erp.service.Deliverables.IDealMetricsService;
import com.africinvest.erp.service.Deliverables.IMetricTemplateInstanceService;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.ai.chart.IAiChartService;
import com.africinvest.erp.service.ai.client.IQuestAiClient;
import com.africinvest.erp.service.api.IAiChatService;
import com.africinvest.erp.service.impl.Deliverables.CompanyMetricService;
import com.africinvest.erp.service.prompt.IPromptBuilderService;

import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

import com.africinvest.utils.prompt.AiPrompt;
import com.africinvest.utils.prompt.OpenAiPrompt;
import com.africinvest.utils.prompt.QuestAiPrompt;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Implementation of {@link IAiChartService} responsible for:
 * <ul>
 *   <li>Generating charts based on AI-driven data filtering and interpretation.</li>
 *   <li>Customizing existing charts according to user queries.</li>
 *   <li>Integrating multiple AI providers (QuestAI, OpenAI, Gemini) for flexibility.</li>
 * </ul>
 */
@Slf4j
@Service
public class AiChartServiceImp implements IAiChartService {

  private final IMetricTemplateInstanceService metricTemplateInstanceService;
    private final IQuestAiClient aiClient;
  private final IDealMetricsService dealMetricsService;
    private final ICompanyService companyService;
  private final AIUserService userService;
  private final IPromptBuilderService promptBuilderService;
  private final IAiChatService<OpenAiTextRequestDto> openAiApiService;
  private final AiClientProperties aiClientProperties;
  private final IAiChatService<GeminiRequestDto> geminiApiService;
  private final ICompanyMetricService companyMetricService;
  private final ChatClient simpleChatClient;


  public AiChartServiceImp(IMetricTemplateInstanceService metricTemplateInstanceService,
                           IQuestAiClient aiClient, IDealMetricsService dealMetricsService,
                           ICompanyService companyService, AIUserService userService, IPromptBuilderService promptBuilderService, IAiChatService<OpenAiTextRequestDto> openAiApiService, AiClientProperties aiClientProperties, IAiChatService<GeminiRequestDto> geminiApiService, CompanyMetricService companyMetricService, ChatClient simpleChatClient) {
    this.metricTemplateInstanceService = metricTemplateInstanceService;
      this.aiClient = aiClient;
    this.dealMetricsService = dealMetricsService;
      this.companyService = companyService;
      this.userService = userService;
      this.promptBuilderService = promptBuilderService;
      this.openAiApiService = openAiApiService;
      this.aiClientProperties = aiClientProperties;
      this.geminiApiService = geminiApiService;
    this.companyMetricService = companyMetricService;
      this.simpleChatClient = simpleChatClient;
  }

  /**
   * Generates a chart based on the user query using AI analysis.
   * <p>
   * The process includes:
   * <ul>
   *   <li>Extracting the company and category from the query using an AI model.</li>
   *   <li>Fetching and serializing related metrics.</li>
   *   <li>Requesting chart generation from the AI provider.</li>
   * </ul>
   *
   * @param principal the authenticated user
   * @param userQuery the query describing the desired chart
   * @return a chart configuration (usually a Highcharts JSON string)
   * @throws CompanyNameNotFoundException if the AI model fails to identify a company name
   */
  @Override
  public ChartGenerationResponse generateChartPipeline(Principal principal, String userQuery){
    AiProvider aiProvider = aiClientProperties.getAiProvider();
    Language language = userService.getLanguageByPrincipal(principal);
    CompanyAndCategorySelectionResponse aiResponse = getCompanyAndCategoryByLlm(aiProvider, userQuery);

    Long companyId = getCompanyId(aiResponse.getSelectedCompanyName());
    List<Period> availablePeriods = companyMetricService.getAllIdentifiersByCompany(companyId, aiResponse.getSelectedCategoryName());

    PeriodSelectionResponse selectedIdentifiers = filterPeriodsByLlm(userQuery, availablePeriods);

    String metricsDtoAsString = getMetricsDtoAsString(companyId, aiResponse.getSelectedCategoryName(), selectedIdentifiers);
    Map<String, Object> chart = filterMetricsAndGenerateChartByLlm(userQuery, aiProvider, metricsDtoAsString, language, aiResponse.getSelectedCompanyName(), aiResponse.getSelectedCategoryName());

    String selectedCompany = aiResponse.getSelectedCompanyName();
    String selectedCategory = Objects.equals(aiResponse.getSelectedCategoryName(), "null")
            ? "all"
            : aiResponse.getSelectedCategoryName();
    ChartExplanation explanation = ChartExplanation.builder()
            .company(selectedCompany)
            .category(selectedCategory)
            .periods(selectedIdentifiers.getMatchedPeriods())
            .reasoning(
                    "Detected company '" + selectedCompany + "', category '" + selectedCategory +
                            "', and " + selectedIdentifiers.getMatchedPeriods().size() + " relevant periods to generate the chart."
            )
            .build();

    return ChartGenerationResponse.builder()
            .chart(chart)
            .explanation(explanation)
            .build();
  }

  private Long getCompanyId(String companyName) {
    CompanyNameDto matchedCompany = companyService.getCompanyByName(companyName).get(0);
    return matchedCompany.getId();
  }

  /**
   * Calls the appropriate AI provider to identify the company and category mentioned in the query.
   */
  private CompanyAndCategorySelectionResponse getCompanyAndCategoryByLlm(AiProvider aiProvider, String userQuery) {
    List<String> companyNames = getAllCompanyNames();
    List<String> categoryNames = getAllCategoryNames();

    String userPrompt = String.format(
            "User Query: %s%nProvided Companies: %s%nProvided Categories: %s",
            userQuery, companyNames, categoryNames
    );

    log.info(userPrompt);

    CompanyAndCategorySelectionResponse aiResponse = switch (aiProvider) {
      case QUEST_AI -> getCompanyAndCategoryResponseFromQuestAi(userPrompt);
      case GEMINI -> getCompanyAndCategoryResponseFromGemini(userPrompt);
      case OPEN_AI -> getCompanyAndCategoryResponseFromOpenAi(userPrompt );
    };

    if (aiResponse == null || aiResponse.getSelectedCompanyName() == null) {
      throw new CompanyNameNotFoundException("Company name not found in the existing companies with metrics");
    }

    String companyName = Optional.of(aiResponse.getSelectedCompanyName())
            .filter(companyNames::contains)
            .orElse(null);

    String categoryName = Optional.ofNullable(aiResponse.getSelectedCategoryName())
            .filter(c -> categoryNames.contains(c) && !"all".equalsIgnoreCase(c))
            .orElse("null");

    aiResponse.setSelectedCompanyName(companyName);
    aiResponse.setSelectedCategoryName(categoryName);

    log.info("Selected Company Name: {} | Selected Category Name: {} \n with llm suggestion: {}",
            aiResponse.getSelectedCompanyName(),
            aiResponse.getSelectedCategoryName(),
            aiResponse.getExplanation()
    );

    return aiResponse;
  }

  /**
   * Retrieves names of all companies that have associated metrics.
   *
   * @return list of company names
   */
  private List<String> getAllCompanyNames() {
    return companyMetricService.getCompanyNamesWithMetrics();
  }

  /**
   * Retrieves all available category names for metrics.
   *
   * @return list of metric category names, including "all"
   */
  private List<String> getAllCategoryNames() {
    List<String> categoryNames = metricTemplateInstanceService.getMetricCategoryNames();
    categoryNames.add("all");
    return categoryNames;
  }


  private CompanyAndCategorySelectionResponse getCompanyAndCategoryResponseFromQuestAi(String userPrompt) {
    log.info("[QuestAI] Starting Company And Category generation using Spring AI");
    String systemPrompt = QuestAiPrompt.COMPANY_CATEGORY_SELECTION_PROMPT;
    systemPrompt = promptBuilderService.buildPromptWithJsonOutput(systemPrompt, CompanyAndCategorySelectionResponse.class);
    CompanyAndCategorySelectionResponse response = simpleChatClient.prompt(systemPrompt).user(userPrompt).call().entity(CompanyAndCategorySelectionResponse.class);
    log.info("[QuestAI] Company And Category generation completed successfully");
    return response;
  }

  private CompanyAndCategorySelectionResponse getCompanyAndCategoryResponseFromGemini(String userPrompt) {
    String systemPrompt = AiPrompt.COMPANY_CATEGORY_SELECTION_PROMPT;
    systemPrompt = promptBuilderService.buildPromptWithJsonOutput(systemPrompt, CompanyAndCategorySelectionResponse.class);
    GeminiRequestDto request = geminiApiService.buildRequest(systemPrompt, userPrompt);
    String rawAiResponse = geminiApiService.sendRequest(request);
    String json = promptBuilderService.extractJsonObject(rawAiResponse);
    return promptBuilderService.parseJsonToEntity(json, CompanyAndCategorySelectionResponse.class);

  }

  private CompanyAndCategorySelectionResponse getCompanyAndCategoryResponseFromOpenAi(String userPrompt) {
    String systemPrompt = OpenAiPrompt.COMPANY_CATEGORY_SELECTION_PROMPT;
    systemPrompt = promptBuilderService.buildPromptWithJsonOutput(systemPrompt, CompanyAndCategorySelectionResponse.class);
    OpenAiTextRequestDto request = openAiApiService.buildRequest(systemPrompt, userPrompt);
    String rawAiResponse = openAiApiService.sendRequest(request);
    String json = promptBuilderService.extractJsonObject(rawAiResponse);
    return promptBuilderService.parseJsonToEntity(json, CompanyAndCategorySelectionResponse.class);

  }


  /**
   * Fetches and serializes the metrics for a given company and category.
   *
   * @param companyId
   * @param categoryName the category name
   * @param identifiers
   * @return JSON string of metric data
   */
  private String getMetricsDtoAsString(Long companyId, String categoryName, PeriodSelectionResponse identifiers) {

    DealMetrics dealMetricsData;

    try{
      MetricFilterDto metricsFilterDto = dealMetricsService.getFilterParameters(companyId, "null");
      metricsFilterDto.setScenario(new HashSet<>());
      metricsFilterDto.setTemplatesVerbose(new LinkedHashMap<>());
      dealMetricsData = dealMetricsService.getMetricsByCompany(companyId, categoryName, metricsFilterDto, QuestAppTypeEnum.ERP);
    } catch (Exception e) {
      throw new ResourceNotFoundException(
              "Failed to retrieve metrics for company Id '" + companyId + "' and category '" + categoryName + "'", e
      );
    }

    List<Map<String, Object>>  metricsDto = preprocessDealMetrics(identifiers.getMatchedPeriods(),dealMetricsData);
    String metricsDtoAsString = promptBuilderService.convertToJson(metricsDto);
      log.info("Input Metrics : {}", metricsDtoAsString);
    return metricsDtoAsString;
  }

  private PeriodSelectionResponse filterPeriodsByLlm(String userQuery, List<Period> availablePeriods) {
    AiProvider aiProvider = aiClientProperties.getAiProvider();
    List<String> availableIdentifiers = availablePeriods.stream().map(Period::getIdentifier).toList();
    String availablePeriodsString = promptBuilderService.convertToJson(availableIdentifiers);
    log.info("Provided period Identifiers: "+ availablePeriodsString);

    String result = switch (aiProvider){
      case QUEST_AI -> filterPeriodsByQuestAi(userQuery, availablePeriodsString);
      case OPEN_AI -> filterPeriodsByOpenAi(userQuery, availablePeriodsString);
        default -> throw new IllegalStateException("Unexpected value: " + aiProvider);
    };
    PeriodSelectionResponse response = promptBuilderService.parseJsonToEntity(promptBuilderService.extractJsonObject(result), PeriodSelectionResponse.class);
    log.info("Selected Period Identifiers: {} \n with llm explanation: {}", response.getMatchedPeriods(), response.getExplanation());
    return response;
  }

  private String filterPeriodsByOpenAi(String userQuery, String availablePeriodsString) {
    String userFilterPrompt = """
        UserQuery:
        %s
        Provided Period Identifiers:
        %s""".formatted(userQuery, availablePeriodsString);

    String systemPromptForPeriodFilter = promptBuilderService.buildPromptWithJsonOutput(
            QuestAiPrompt.FILTER_PERIODS_PROMPT,
            PeriodSelectionResponse.class);
    OpenAiTextRequestDto request = openAiApiService.buildRequest(systemPromptForPeriodFilter, userFilterPrompt);
    String response = openAiApiService.sendRequest(request);
    return response;
  }

  private String filterPeriodsByQuestAi(String userQuery, String availablePeriodsString) {
    String userFilterPrompt = """
        UserQuery:
        %s
        Provided Period Identifiers:
        %s""".formatted(userQuery, availablePeriodsString);

    String systemPromptForPeriodFilter = promptBuilderService.buildPromptWithJsonOutput(
            QuestAiPrompt.FILTER_PERIODS_PROMPT,
            PeriodSelectionResponse.class);
    String response = simpleChatClient.prompt(systemPromptForPeriodFilter).user(userFilterPrompt).call().content();
    return response;

  }


private List<Map<String, Object>> preprocessDealMetrics(
        List<String> matchedPeriods,
        DealMetrics dealMetrics
) {

  if (matchedPeriods == null || matchedPeriods.isEmpty()) {
    throw new MetricsProcessingException("No matched periods provided");
  }

  Map<String, List<MetricValueDto>> excelData = dealMetrics.getExcelLikeData();
  if (excelData == null || excelData.isEmpty()) {
    throw new MetricsProcessingException("Deal metrics are empty");
  }

  // Normalize matched periods once
  Set<String> matched = matchedPeriods.stream()
          .map(this::normalizePeriodIdentifier)
          .collect(Collectors.toUnmodifiableSet());

  String atEntry = dealMetrics.getAtEntryIdentifier();
  String atExit = dealMetrics.getAtExitIdentifier();

  List<Map<String, Object>> result = new ArrayList<>(128); // pre-size heuristic

  for (Map.Entry<String, List<MetricValueDto>> entry : excelData.entrySet()) {

    String period = entry.getKey();
    String normalized = normalizePeriodIdentifier(period);

    // 🔹 Filter FIRST
    if (!matched.contains(normalized)) {
      continue;
    }

    boolean isAtEntry = period.equals(atEntry);
    boolean isAtExit = period.equals(atExit);

    String displayPeriod = isAtEntry
            ? period + " (At Entry)"
            : isAtExit
            ? period + " (At Exit)"
            : period;

    for (MetricValueDto metric : entry.getValue()) {

      String rawValue = metric.getValue();
      if (rawValue == null || rawValue.isBlank()) {
        continue;
      }

      Double value;
      try {
        value = Double.valueOf(rawValue);
      } catch (NumberFormatException e) {
        value = null;
      }

      Map<String, Object> row = new LinkedHashMap<>(4);
      row.put("period", normalizePeriodIdentifier(displayPeriod));
      row.put("group", metric.getGroup());
      row.put("metric", metric.getLabel());
      row.put("value", value);

      result.add(row);
    }
  }

  if (result.isEmpty()) {
    log.error(
            "No metrics matched selected periods {}. Available periods: {}",
            matchedPeriods,
            excelData.keySet()
    );
    throw new MetricsProcessingException("No metrics found for selected periods");
  }

  return result;
}


  private String normalizePeriodIdentifier(String period) {
    if (period == null || period.isEmpty()) return period;

    // Replace scenarios
    period = period.replace("FO", "Forecasting");
    period = period.replace("RE", "Reporting");
    period = period.replace("BP", "Budget Planning");

    // Replace year types
    period = period.replace("FY", "Fiscal Year");
    period = period.replace("CY", "Calendar Year");

    // Replace quarters
    period = period.replace("1Q", "Quarter 1");
    period = period.replace("2Q", "Quarter 2");
    period = period.replace("3Q", "Quarter 3");
    period = period.replace("4Q", "Quarter 4");

    period = period.replace("1H", "Half Year 1");
    period = period.replace("2H", "Half Year 2");




    // Replace months
    period = period.replace("1M", "Month 1");
    period = period.replace("2M", "Month 2");
    period = period.replace("3M", "Month 3");
    period = period.replace("4M", "Month 4");
    period = period.replace("5M", "Month 5");
    period = period.replace("6M", "Month 6");
    period = period.replace("7M", "Month 7");
    period = period.replace("8M", "Month 8");
    period = period.replace("9M", "Month 9");
    period = period.replace("10M", "Month 10");
    period = period.replace("11M", "Month 11");
    period = period.replace("12M", "Month 12");

    return period;
  }

  /**
   * Sends the data and query to the chosen AI provider to generate a Highcharts configuration.
   */
  private Map<String, Object> filterMetricsAndGenerateChartByLlm(String userQuery, AiProvider aiProvider, String metricsDtoAsString, Language language, String companyName, String category) {

    String aiResponse = switch (aiProvider) {
      case QUEST_AI -> filterMetricsAndGenerateChartFromQuestAi(userQuery, metricsDtoAsString, language, companyName, category);
      case GEMINI -> filterMetricsAndGenerateChartFromGemini(userQuery, metricsDtoAsString, language, companyName, category);
      case OPEN_AI -> filterMetricsAndGenerateChartFromOpenAi(userQuery, metricsDtoAsString, language, companyName, category);
    };

    log.info("Generated Chart : {}",aiResponse);

    return promptBuilderService.parseJsonToMap(promptBuilderService.extractJsonObject(aiResponse));
  }

  private String filterMetricsAndGenerateChartFromQuestAi(String userQuery, String data, Language language, String companyName, String category) {
    String userTablePrompt = """
        User Query:
        %s
        Company Name:
        %s
        Category Name:
        %s
        Available Data:
        %s""".formatted(userQuery,companyName,category, data);
    String systemPromptForFilter = QuestAiPrompt.FILTER_METRICS;
    String tableResponse = simpleChatClient.prompt(systemPromptForFilter).user(userTablePrompt).call().content();


    String userChartPrompt = """
        User Query:
        %s
        Company Name:
        %s
        Category Name:
        %s
        Table Mapping:
        %s""".formatted(userQuery,companyName,category, tableResponse);

    String systemPromptForChart = QuestAiPrompt.GENERATE_HIGHCHARTS_PROMPT_QUEST_AI;
    systemPromptForChart = promptBuilderService.addLanguageToSystemPrompt(systemPromptForChart, language);
    String response = simpleChatClient.prompt(systemPromptForChart).user(userChartPrompt).call().content();
    return response;
  }



  private String filterMetricsAndGenerateChartFromGemini(String userQuery, String data, Language language, String companyName, String category) {
    // genrate the table mapping
    String userTablePrompt = """
        UserQuery:
        %s
        CompanyName:
        %s
        Category:
        %s
        Available Data:
        %s""".formatted(userQuery,companyName, category, data);
    String systemPromptForFilter = OpenAiPrompt.FILTER_METRICS;
    GeminiRequestDto tableRequest = geminiApiService.buildRequest(systemPromptForFilter, userTablePrompt);
    String tableResponse = geminiApiService.sendRequest(tableRequest);
    System.out.println(tableResponse);
/// generate the chart
    String userChartPrompt = """
        UserQuery:
        %s
        CompanyName:
        %s
        Category:
        %s
        Table Mapping:
        %s""".formatted(userQuery,companyName,category, tableResponse);

    String systemPromptForChart = OpenAiPrompt.GENERATE_HIGHCHARTS_PROMPT_GEMINI;
    systemPromptForChart = promptBuilderService.addLanguageToSystemPrompt(systemPromptForChart, language);

    GeminiRequestDto chartRequest = geminiApiService.buildRequest(systemPromptForChart, userChartPrompt);
    return geminiApiService.sendRequest(chartRequest);
  }

  private String filterMetricsAndGenerateChartFromOpenAi(String userQuery, String data, Language language, String companyName, String category) {
    String userTablePrompt = """
        UserQuery:
        %s
        CompanyName:
        %s
        Category:
        %s
        Available Data:
        %s""".formatted(userQuery,companyName, category, data);
    String systemPromptForFilter = OpenAiPrompt.FILTER_METRICS;
    OpenAiTextRequestDto request = openAiApiService.buildRequest(systemPromptForFilter, userTablePrompt);
    String response = openAiApiService.sendRequest(request);
    log.info("Table Mapping : {}",response);
/// generate the chart
    String userChartPrompt = """
        UserQuery:
        %s
        CompanyName:
        %s
        Category:
        %s
        Table Mapping:
        %s""".formatted(userQuery,companyName,category, response);

    String systemPromptForChart = OpenAiPrompt.GENERATE_HIGHCHARTS_PROMPT_OPENAI;
    systemPromptForChart = promptBuilderService.addLanguageToSystemPrompt(systemPromptForChart, language);
    OpenAiTextRequestDto requestChart = openAiApiService.buildRequest(systemPromptForChart, userChartPrompt);
    return openAiApiService.sendRequest(requestChart);
  }

  /**
   * Customizes an existing chart based on a user query using the configured AI provider.
   *
   * @param principal the authenticated user
   * @param chart     the current chart configuration
   * @param userQuery the user’s modification request
   * @return the updated chart configuration as JSON
   */
  @Override
  public Map<String, Object> customizeChart(Principal principal, Object chart, String userQuery) {

    AiProvider aiProvider = aiClientProperties.getAiProvider();

    Language language = userService.getLanguageByPrincipal(principal);

    log.debug("Attempting to customize chart...");

    String userPrompt = """
        UserQuery:
        %s
        Existing Highchart configuration:
        %S""".formatted(userQuery, promptBuilderService.convertToPrettyJson(chart));

    String aiResponse = switch (aiProvider) {
      case QUEST_AI -> customizeChartResponseFromQuestAi(userPrompt, language);
      case GEMINI -> customizeChartResponseFromGemini(userPrompt, language);
      case OPEN_AI -> customizeChartResponseFromOpenAi(userPrompt, language);
    };
    System.out.println("Model custom chart : "+aiResponse);
    return promptBuilderService.parseJsonToMap(aiResponse);
  }

  private String customizeChartResponseFromOpenAi(String userPrompt, Language language) {
    String systemPrompt = OpenAiPrompt.CUSTOMIZE_CHART_PROMPT;
    systemPrompt = promptBuilderService.addLanguageToSystemPrompt(systemPrompt, language);
    OpenAiTextRequestDto request = openAiApiService.buildRequest(systemPrompt, userPrompt);
    return openAiApiService.sendRequest(request);
  }

  private String customizeChartResponseFromQuestAi(String userPrompt, Language language) {
    String systemPrompt = OpenAiPrompt.CUSTOMIZE_CHART_PROMPT;
    systemPrompt = promptBuilderService.addLanguageToSystemPrompt(systemPrompt, language);
//    Prompt prompt = new Prompt(systemPrompt,userPrompt);
//    QuestAiRequest request = new QuestAiRequest(prompt,null, AiMode.FAST);
//    QuestAiResponse response = aiClient.generateTextResponse(request).block();
//    assert response != null;
//    return response.content();
    String response = simpleChatClient.prompt(systemPrompt).user(userPrompt).call().content();
    return response;
  }

  private String customizeChartResponseFromGemini(String userPrompt, Language language) {
    String systemPrompt = OpenAiPrompt.CUSTOMIZE_CHART_PROMPT;
    systemPrompt = promptBuilderService.addLanguageToSystemPrompt(systemPrompt, language);
    GeminiRequestDto request = geminiApiService.buildRequest(systemPrompt, userPrompt);
    return geminiApiService.sendRequest(request);
  }

}

