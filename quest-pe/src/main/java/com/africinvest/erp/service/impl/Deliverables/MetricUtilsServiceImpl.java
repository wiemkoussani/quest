package com.africinvest.erp.service.impl.Deliverables;

import static java.util.stream.Collectors.toList;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.enumerations.MetricPeriodMarkEnum;
import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.*;
import com.africinvest.erp.repository.parameter.OrderedParameterRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Deliverables.ICompanyMetricUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricValueUtilsService;
import com.africinvest.erp.service.Deliverables.ITemplateService;
import com.africinvest.utils.DateUtileService;
import com.africinvest.utils.IdentifierComparator;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.constants.RegexConstants;
import java.text.SimpleDateFormat;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MetricUtilsServiceImpl implements IMetricUtilsService {

  private static final String ENTRY_FIELD = "entryVisible";

  private final CompanyProfileMetricConfigRepository companyProfileMetricConfigRepository;
  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;
  private final MetricConfigurationRepository metricConfigurationRepository;
  private final TemplateInstanceRepository templateInstanceRepository;
  private final ParameterRepository parameterRepository;
  private final MetricRepository metricRepository;
  private final OrderedParameterRepository orderedParameterRepository;
  private final ITemplateService templateService;
  private final CompanyRepository companyRepository;
  private final MetricRuleRepository metricRuleRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final MetricTemplateInstanceReviewRepository reviewRepository;
  private final CrossFormulaRepository crossFormulaRepository;
  private final DateUtileService dateUtileService;
  private final ICompanyMetricUtilsService companyMetricUtilsService;
  private final IMetricValueUtilsService metricValueUtilsService;


  @Override
  public List<MetricValueDto> extractMetricsByTemplate(Long templateId) {
    TemplateInstance lastTemplateInstance = templateInstanceRepository
        .findFirstByTemplateIdOrderByCreationTimeDesc(templateId);
    JSONObject schema = new JSONObject(lastTemplateInstance.getRepresentation());
    JSONArray components = schema.getJSONArray("components");
    List<MetricValueDto> metrics = new ArrayList<MetricValueDto>();
    for (int i = 0; i < components.length(); i++) {
      JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < fieldsetComponents.length(); j++) {
        MetricValueDto metric = metricValueUtilsService.createMetricValue(lastTemplateInstance.getTemplate().getName(),
            components, i,
            fieldsetComponents, j);
        metric.setTemplateInstanceId(lastTemplateInstance.getId());
        metrics.add(metric);
      }
    }
    return metrics;
  }

  @Override
  public MetricConfigurationVerbose extractMetricConfiguration(Company company, String category) {
    MetricConfigurationVerbose result = new MetricConfigurationVerbose();
    Parameter categoryParameter = getParameterFromStringCategory(category);
    MetricConfiguration metricConfiguration = metricConfigurationRepository.findByCompanyAndCategoryParam(
        company,
        categoryParameter);
    Set<Long> templateIds = new HashSet<>();
    if (metricConfiguration != null) {
      fillTemplatesIdsFromMetricConfiguration(metricConfiguration, templateIds);
    } else {
      metricConfiguration = createMetricConfiguration(company, categoryParameter, templateIds);
    }
    result.setMetricConfiguration(metricConfiguration);
    result.setTemplateIds(templateIds);
    return result;
  }

  @Override
  public void fillTemplatesIdsFromMetricConfiguration(MetricConfiguration metricConfiguration,
      Set<Long> templateIds) {
    if (metricConfiguration.getIdentifiers().isEmpty() && !metricConfiguration.getTemplates()
        .isEmpty()) {
      for (Template template : metricConfiguration.getTemplates()) {
        templateIds.add(template.getId());
      }
    }
  }

  public MetricConfiguration createMetricConfiguration(Company company, Parameter categoryParam,
      Set<Long> templateIds) {
    MetricConfiguration metricConfiguration;
    metricConfiguration = new MetricConfiguration();
    metricConfiguration.setCategoryParam(categoryParam);
    metricConfiguration.setCompany(company);
    List<Long> companyProfilesIds = new ArrayList<Long>();
    ResultListWrapper<CompanyProfile> profiles = companyMetricUtilsService.findProfileByCompany(company);
    List<CompanyProfileMetricConfig> configs = new ArrayList<CompanyProfileMetricConfig>();
    if (profiles != null) {
      companyProfilesIds = profiles.getResults().stream().map(CompanyProfile::getId)
          .collect(toList());
    }
    if (!companyProfilesIds.isEmpty()) {
      configs = companyProfileMetricConfigRepository.findConfigByCompanyProfile(companyProfilesIds);
      if (configs != null) {
        for (CompanyProfileMetricConfig configuration : configs) {
          for (Template template : configuration.getTemplates()) {
            templateIds.add(template.getId());
            metricConfiguration.getTemplates().add(template);
          }

        }
      }
    }
    return metricConfiguration;
  }

  @Override
  public MetricConfiguration createMetricConfiguration(String category, Company company,
      Parameter categoryParam,
      Set<Long> configTemplateIds) {
    MetricConfiguration config;
    config = new MetricConfiguration();
    config.setCategoryParam(categoryParam);
    config.setCompany(company);
    TemplatePeriodsTemplatesVisibility templatePeriodsTemplatesVisibility = getAllMetricRulesByCompany(
        company.getId(), category);
    List<TemplatePeriod> rules = templatePeriodsTemplatesVisibility.getTemplatePeriods();
    if (!rules.isEmpty()) {
      for (TemplatePeriod rule : rules) {
        if ((rule.getTemplate() != null && categoryParam == null)
            || (templatePeriodHasCategoryEqualTo(rule, categoryParam))) {
          configTemplateIds.add(rule.getTemplate().getId());
          config.getTemplates().add(rule.getTemplate());
        }
      }
    } else {
      for (Template template : this.templateService.getTemplatesByCategory(categoryParam)) {
        configTemplateIds.add(template.getId());
        config.getTemplates().add(template);
      }

    }
    return config;
  }


  @Override
  public Parameter getParameterFromStringCategory(String category) {
    if (category == null) {
      return null;
    }
    return (category.equals("null")) ? null
        : parameterRepository
            .findParameterByValueAndTypeAndActiveTrue(category, ParameterTypeEnum.METRIC_CATEGORY)
            .get(0);
  }

  @Override
  public Parameter getExistingParameterFromStringCategory(String category) {
    if (category == null) {
      return null;
    }
    List<Parameter> existingCategory = parameterRepository
        .findParameterByValueAndTypeAndActiveTrue(category, ParameterTypeEnum.METRIC_CATEGORY);
    return (category.equals("null")) ? null
        : existingCategory.isEmpty() ? null : existingCategory.get(0);
  }


  @Override
  public boolean isInstanceTemplateIdentifierNotInMap(
      Map<Long, List<String>> existingIdentifiersByTemplate,
      MetricTemplateInstanceDto instance) {
    return !hasSomeIdentifiers(existingIdentifiersByTemplate, instance.getTemplateDto().getId())
        || (hasSomeIdentifiers(existingIdentifiersByTemplate, instance.getTemplateDto().getId())
        && isNewIdentifier(existingIdentifiersByTemplate, instance));
  }

  public boolean isNewIdentifier(Map<Long, List<String>> existingIdentifiersByTemplate,
      MetricTemplateInstanceDto instance) {
    return !existingIdentifiersByTemplate.get(instance.getTemplateDto().getId())
        .contains(instance.getPeriod().getIdentifier());
  }

  public boolean hasSomeIdentifiers(Map<Long, List<String>> existingIdentifiersByTemplate,
      Long id) {
    return existingIdentifiersByTemplate.get(id) != null;
  }

  @Override
  public void fillExistingIdentifiersByTemplateMap(
      Map<Long, List<String>> existingIdentifiersByTemplate,
      MetricTemplateInstance metricTemplateInstance) {
    if (!hasSomeIdentifiers(existingIdentifiersByTemplate,
        metricTemplateInstance.getTemplate().getId())) {
      List<String> periods = new ArrayList<>();
      periods.add(metricTemplateInstance.getPeriod().getIdentifier());
      existingIdentifiersByTemplate.put(metricTemplateInstance.getTemplate().getId(), periods);
    } else {
      existingIdentifiersByTemplate.get(metricTemplateInstance.getTemplate().getId())
          .add(metricTemplateInstance.getPeriod().getIdentifier());
    }
  }

  @Override
  public boolean compareIdentifiers(List<String> identifiersList, String identifier) {
    boolean equals = false;
    String[] parts = identifier.split(RegexConstants.DOT_SPLIT);
    for (String ident : identifiersList) {
      String[] identParts = ident.split(RegexConstants.DOT_SPLIT);
      if (identParts.length == parts.length && !equals) {
        equals = ident.equals(identifier);
      } else if (!equals) {
        if (parts.length == 3) {
          String shortidentifier = StringUtils.join(Arrays.copyOfRange(identParts, 1, 4), ".");
          equals = identifier.equals(shortidentifier);
        } else {
          String shortidentifier = StringUtils.join(Arrays.copyOfRange(parts, 1, 4), ".");
          equals = ident.equals(shortidentifier);
        }

      }
    }
    return equals;
  }

  @Override
  public String updateTemplateRepresentation(JSONObject schema) {
    JSONArray components = schema.getJSONArray("components");
    List<Long> metricsIds = new ArrayList<>();
    List<Long> crossFormulasIds = new ArrayList<>();
    Map<Long, Metric> metricsMap = new HashMap<>();
    Map<Long, CrossFormula> crossFormulasMap = new HashMap<>();

    for (int i = 0; i < components.length(); i++) {
      JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < fieldsetComponents.length(); j++) {

        if (fieldsetComponents.getJSONObject(j).has("data")) {
          metricsIds.add(fieldsetComponents.getJSONObject(j).getJSONObject("data").getLong("id"));
        } else if (fieldsetComponents.getJSONObject(j).has("properties")) {
          if (fieldsetComponents.getJSONObject(j).getJSONObject("properties").has("formula")) {
            JSONArray formulaMembers = fieldsetComponents.getJSONObject(j)
                .getJSONObject("properties").getJSONObject("formula")
                .getJSONArray("formulaMembers");
            for (int k = 0; k < formulaMembers.length(); k++) {
              if (formulaMembers.getJSONObject(k).has("id")) {
                if (formulaMembers.getJSONObject(k).getString("key").contains("$CrossFormula(")) {
                  crossFormulasIds.add(formulaMembers.getJSONObject(k).getLong("id"));
                } else {
                  metricsIds.add(formulaMembers.getJSONObject(k).getLong("id"));
                }
              }
            }
          }

        }

      }
    }

    List<Metric> metDefs = metricRepository.findAllById(metricsIds);
    metDefs.stream().forEach(metric -> metricsMap.put(metric.getId(), metric));
    List<CrossFormula> crossDefs = crossFormulaRepository.findAllById(crossFormulasIds);
    crossDefs.stream()
        .forEach(crossFormula -> crossFormulasMap.put(crossFormula.getId(), crossFormula));
    for (int i = 0; i < components.length(); i++) {
      JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < fieldsetComponents.length(); j++) {
        if (fieldsetComponents.getJSONObject(j).has("data")) {
          Metric metDef = metricsMap.get(
              fieldsetComponents.getJSONObject(j).getJSONObject("data").getLong("id"));
          fieldsetComponents.getJSONObject(j).getJSONObject("data").put("name", metDef.getName());
          fieldsetComponents.getJSONObject(j).put("label", metDef.getName());

        } else if (fieldsetComponents.getJSONObject(j).has("properties")) {
          if (fieldsetComponents.getJSONObject(j).getJSONObject("properties").has("formula")) {
            JSONArray formulaMembers = fieldsetComponents.getJSONObject(j)
                .getJSONObject("properties").getJSONObject("formula")
                .getJSONArray("formulaMembers");
            for (int k = 0; k < formulaMembers.length(); k++) {
              if (formulaMembers.getJSONObject(k).has("id")) {
                if (formulaMembers.getJSONObject(k).getString("key").contains("$CrossFormula(")) {
                  CrossFormula crossDef = crossFormulasMap.get(
                      formulaMembers.getJSONObject(k).getLong("id"));
                  String key = formulaMembers.getJSONObject(k).getString("key");
                  key = key.replace(formulaMembers.getJSONObject(k).getString("label"),
                      crossDef.getIdentifier());
                  formulaMembers.getJSONObject(k).put("label", crossDef.getIdentifier());
                  formulaMembers.getJSONObject(k).put("key", key);


                } else {
                  Metric metDef = metricsMap.get(
                      formulaMembers.getJSONObject(k).getLong("id"));
                  formulaMembers.getJSONObject(k).put("label", metDef.getName());
                }
              }
            }
          }

        }


      }
    }
    schema.put("components", components);
    return schema.toString();

  }


  @Override
  public MetricTemplateInstance getAsOfDateInstance(Company company, Template template,
      String category,
      List<Long> visibleScenariosIdList, boolean isWithoutScenarioIncluded) {
    List<MetricTemplateInstance> allInstance;
    if (category == null || category.equals("null")) {
      allInstance = (isWithoutScenarioIncluded) ?
          metricTemplateInstanceRepository.findAllByCompanyAndTemplateAndPeriodScenarioIdInOrPeriod_ScenarioIsNull(
              company, template, visibleScenariosIdList)
          : metricTemplateInstanceRepository.findAllByCompanyAndTemplateAndPeriodScenarioIdIn(
              company, template, visibleScenariosIdList);
    } else {
      allInstance = (isWithoutScenarioIncluded) ?
          metricTemplateInstanceRepository.findAllByCompanyAndTemplateAndCategoryParamValueAndPeriodScenarioIdInOrPeriod_ScenarioIsNull(
              company, template, category, visibleScenariosIdList)
          : metricTemplateInstanceRepository.findAllByCompanyAndTemplateAndCategoryParamValueAndPeriodScenarioIdIn(
              company, template, category, visibleScenariosIdList);
    }
    return findLastInstance(allInstance);
  }

  @Override
  public void addKeyMetricsInv(MetricsPeriodSummary atEntrySummary,
      MetricTemplateInstance instance) {
    JSONObject data = new JSONObject(instance.getTemplateData().getSubmission());
    JSONObject schema = new JSONObject(instance.getTemplateInstance().getRepresentation());
    JSONArray components = schema.getJSONArray("components");
    for (int i = 0; i < components.length(); i++) {
      JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < fieldsetComponents.length(); j++) {
        if (fieldsetComponents.getJSONObject(j).has("investor")) {
          if (fieldsetComponents.getJSONObject(j).getJSONObject("investor")
              .optBoolean("visible", false)
              && fieldsetComponents.getJSONObject(j).getJSONObject("investor")
              .optBoolean("keyMetric",
                  false)) {
            addMetricToSummary(atEntrySummary, instance, data, components, i, fieldsetComponents,
                j);
          }
        }
      }
    }
  }


  /* if has reviews return data from last review */
  public MetricTemplateInstanceData extractLastData(MetricTemplateInstance metricTemplateInstance,
      Date entreeDate) {
    if (metricTemplateInstance.getId() != null && metricTemplateInstanceRepository.hasReviews(
        metricTemplateInstance.getId())) {
      MetricTemplateInstanceReview review;
      if (entreeDate == null) {
        review = reviewRepository.findFirstByMetricTemplateInstanceIdOrderByDateDescIdDesc(
            metricTemplateInstance.getId());
      } else {
        review = this.findLastReviewByInstanceAndDate(metricTemplateInstance, entreeDate);
      }
      return (review != null) ? new MetricTemplateInstanceData(review)
          : new MetricTemplateInstanceData(metricTemplateInstance);
    } else {
      return new MetricTemplateInstanceData(metricTemplateInstance);
    }
  }

  @Override
  public void addMetricElementToBothMaps(String visibiltyField, Map<String, String> labelByKey,
      Map<String, String> groupByKey, JSONArray lastComponents, int i, JSONArray fieldsetComponents,
      int j) {
    if (fieldsetComponents.getJSONObject(j).optBoolean(visibiltyField, false)) {
      labelByKey.put(fieldsetComponents.getJSONObject(j).getString("key"),
          fieldsetComponents.getJSONObject(j).getString("label"));
      groupByKey.put(fieldsetComponents.getJSONObject(j).getString("key"),
          lastComponents.getJSONObject(i).getString("label"));
    }
  }

  @Override
  public void addKeyMetrics(MetricsPeriodSummary atEntrySummary, MetricTemplateInstance instance) {
    if (instance == null) {
      return;
    }
    if (instance.getTemplateData() == null || instance.getTemplateInstance() == null) {
      return;
    }

    if (instance.getTemplateData().getSubmission() == null || instance.getTemplateInstance().getRepresentation() == null) {
      return;
    }

    JSONObject data = new JSONObject(instance.getTemplateData().getSubmission());
    JSONObject schema = new JSONObject(instance.getTemplateInstance().getRepresentation());
    JSONArray components = schema.getJSONArray("components");

    for (int i = 0; i < components.length(); i++) {
      JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < fieldsetComponents.length(); j++) {
        if (fieldsetComponents.getJSONObject(j).optBoolean(ENTRY_FIELD, false)) {
          addMetricToSummary(atEntrySummary, instance, data, components, i, fieldsetComponents, j);
        }
      }
    }
  }

  @Override
  public MetricTemplateInstance getAsOfDateInstance(Company company, Template template,
      String category) {
    MetricTemplateInstance atExitInstance = metricTemplateInstanceRepository
        .findFirstByCompanyIdAndMark(company.getId(), MetricPeriodMarkEnum.AT_EXIT);
    List<MetricTemplateInstance> allInstance;
    if (category == null || category.equals("null")) {
      allInstance = metricTemplateInstanceRepository.findAllByCompanyAndTemplate(company, template);
    } else {
      allInstance = metricTemplateInstanceRepository.findAllByCompanyAndTemplateAndCategoryParamValue(
          company,
          template, category);
    }
    if (atExitInstance != null) {
      return allInstance.stream()
          .filter(metricTemplateInstance -> metricTemplateInstance.getPeriod().getIdentifier()
              .equals(atExitInstance.getPeriod().getIdentifier()))
          .findFirst().orElse(findLastInstance(allInstance));
    }
    return findLastInstance(allInstance);
  }

  public boolean templatePeriodHasCategoryEqualTo(TemplatePeriod rule, Parameter that) {
    return rule.getTemplate() != null && rule.getTemplate().getCategoryParam().getId()
        .equals(that.getId());
  }


  @Override
  public TemplatePeriodsTemplatesVisibility getAllMetricRulesByCompany(Long companyId,
      String category) {
    TemplatePeriodsTemplatesVisibility associatedTemplateAndVisibility = new TemplatePeriodsTemplatesVisibility();
    Company company = companyRepository.findById(companyId).orElse(null);
    AfricinvestEntitySummary entitySummary = africinvestEntitySummaryRepository
        .findByAfricinvestEntity_Id(companyId);
    if (entitySummary == null) {
      System.out.println("No summary found for entity " + companyId);
    }
    ResultListWrapper<CompanyProfile> profiles = companyMetricUtilsService.findProfileByCompany(company);

    List<Long> profilesIds = new ArrayList<>();
    if (profiles != null) {
      for (CompanyProfile profile : profiles.getResults()) {
        profilesIds.add(profile.getId());
      }
    }
    List<CompanyProfile> companyProfiles = new ArrayList<>();
    if (profiles.getResults().size() != 0 && profiles.getResults() != null) {
      companyProfiles.addAll(profiles.getResults());
    }
    List<MetricRule> metricRules = new ArrayList<>();
    if (companyProfiles.isEmpty()) {
      metricRules = metricRuleRepository.findAllNoProfilesCompanyRules(entitySummary);
    } else {
      List<MetricRule> rules1 = metricRuleRepository.findAllWithIncludedCompanyAndNotExcluded(
          entitySummary);
      List<MetricRule> rules2 = metricRuleRepository.findByExcludedCompaniesNotContaining(
          entitySummary);
      List<MetricRule> rules = new ArrayList<>();
      for (MetricRule rule : rules2) {
        boolean exist = false;
        for (CompanyProfile profile : companyProfiles) {
          if (rule.getCompanyProfiles().contains(profile)) {
            exist = true;
            rules.add(rule);
            break;
          }
        }
      }
      rules.addAll(rules1);
      Set<MetricRule> resultRules = new HashSet<>(rules);
      metricRules = new ArrayList<>(resultRules);
    }
    Parameter categoryParam =
        (category == null || category.equals("null") || category.equals("undefined")) ? null
            : parameterRepository
                .findParameterByValueAndTypeAndActiveTrue(category,
                    ParameterTypeEnum.METRIC_CATEGORY).get(0);
    Set<TemplatePeriod> associatedTemplates = new HashSet<>();
    if (metricRules.size() != 0) {
      for (MetricRule rule : metricRules) {
        if (rule.getAssociatedTemplates() != null && !rule.getAssociatedTemplates().isEmpty()) {
          for (TemplatePeriod associated : rule.getAssociatedTemplates()) {
            if (categoryParam == null || (associated.getCategory() != null && categoryParam != null
                && associated.getCategory().getId().equals(categoryParam.getId()))) {
              associatedTemplates.add(associated);
            }
          }
        }
        if (rule.isForcedVisibility()) {
          associatedTemplateAndVisibility.setForcedVisibilityRule(true);
        }
        if (rule.isOverrideable()) {
          associatedTemplateAndVisibility.setOverrideable(true);
        }
        if (rule.isReplaceable()) {
          associatedTemplateAndVisibility.setReplaceable(true);
        }

      }
    }
    associatedTemplateAndVisibility.setTemplatePeriods(
        new ArrayList<TemplatePeriod>(associatedTemplates));
    return associatedTemplateAndVisibility;
  }


  /***/
  @SuppressWarnings("Duplicates")
  private MetricTemplateInstance findLastInstance(List<MetricTemplateInstance> allInstance) {
    if (!allInstance.isEmpty()) {
      List<String> allIdentifier = new ArrayList<>();
      for (MetricTemplateInstance anInstance : allInstance) {
        allIdentifier.add(anInstance.getPeriod().getIdentifier());
      }
      allIdentifier.sort(new IdentifierComparator(orderedParameterRepository));
      String lastOne = allIdentifier.get(allIdentifier.size() - 1);
      for (MetricTemplateInstance anInstance : allInstance) {
        if (anInstance.getPeriod().getIdentifier().equalsIgnoreCase(lastOne)) {
          return anInstance;
        }
      }
    }
    return null;
  }


  @SuppressWarnings("Duplicates")

  private void addMetricToSummary(MetricsPeriodSummary atEntrySummary,
      MetricTemplateInstance instance,
      JSONObject data, JSONArray components, int i, JSONArray fieldsetComponents, int j) {
    MetricData metricData = new MetricData(
        MetricReportingFormatEnum.valueOf(fieldsetComponents.getJSONObject(j).getString("type")),
        fieldsetComponents.getJSONObject(j).getString("label"),
        getValue(data, fieldsetComponents.getJSONObject(j)),
        components.getJSONObject(i).getString("label"),
        instance.getPeriod().getIdentifier(), instance.getTemplate().getName(),
        fieldsetComponents.getJSONObject(j).getString("key"));
    metricData.setMetricTemplateInstanceId(instance.getId());
    if (atEntrySummary.getMetrics().stream()
        .noneMatch(metric -> metric.getKey().equals(metricData.getKey()))) {
      atEntrySummary.getMetrics().add(metricData);
    }
  }

  @Override
  public String getDecimalValue(JSONObject data, JSONObject elementSchema) {
    if ((!data.has(elementSchema.getString("key")))
        || !data.getJSONObject(elementSchema.getString("key")).has("_value")
        || (data.getJSONObject(elementSchema.getString("key")).isNull("_value"))) {
      return "null";
    } else {
      Object o = data.getJSONObject(elementSchema.getString("key")).get("_value");
      if (o instanceof String string) {
        if (string.equalsIgnoreCase("null")) {
          return "null";
        }
      }
      return data.getJSONObject(elementSchema.getString("key")).getBigDecimal("_value").toString();
    }
  }

  private String getValue(JSONObject data, JSONObject elementSchema) {
    if (MetricReportingFormatEnum.valueOf(elementSchema.getString("type"))
        .equals(MetricReportingFormatEnum.DECIMAL)) {
      return getDecimalValue(data, elementSchema);
    } else {
      if ((!data.has(elementSchema.getString("key"))) || data.isNull(
          elementSchema.getString("key"))) {
        return "null";
      } else {
        return data.getString(elementSchema.getString("key"));
      }
    }
  }


  @Override
  public Set<Date> extractEntreeDates(List<MetricTemplateInstance> metricTemplateInstances) {
    Set<Date> entreeDates = new TreeSet<>();
    metricTemplateInstances.forEach(metricTemplateInstance -> {
      if (metricTemplateInstance.getDate() != null) {
        if (entreeDates.stream().filter(date -> sameDay(date, metricTemplateInstance.getDate()))
            .collect(toList()).size() == 0) {
          entreeDates.add(metricTemplateInstance.getDate());
        }
      }
      if (metricTemplateInstance.hasReviews()) {
        metricTemplateInstance.getReviews().forEach(review -> {
          if (review.getDate() != null) {
            if (entreeDates.stream().filter(date -> sameDay(date, review.getDate()))
                .collect(toList())
                .size() == 0) {
              entreeDates.add(review.getDate());
            }
          }
        });
      }
    });
    return entreeDates;
  }

  @Override
  public MetricTemplateInstanceReview findLastReviewByInstanceAndDate(
      MetricTemplateInstance metricTemplateInstance,
      Date date) {
    if (date == null) {
      date = new Date();
    }
    Long metricTemplateInstanceId = metricTemplateInstance.getId();
    List<MetricTemplateInstanceReview> reviews = reviewRepository
        .findLastByMetricTemplateInstanceAndDate(metricTemplateInstanceId, date,
            PageRequest.of(0, 1))
        .getContent();
    if (reviews.isEmpty()) {
      return null;
    } else {
      return reviews.get(0);
    }
  }

  @Override
  @SuppressWarnings("Duplicates")
  public Map<Long, Map<String, List<MetricValueDto>>> generateReviewsMap(
      Long metricTemplateInstanceId,
      boolean isModeInvestor, String visibiltyField) {
    SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    Map<Long, Map<String, List<MetricValueDto>>> map = new LinkedHashMap<>();
    MetricTemplateInstance mti = metricTemplateInstanceRepository.findById(metricTemplateInstanceId)
        .orElse(null);
    for (MetricTemplateInstanceReview review : mti.getReviews()) {
      Map<String, List<MetricValueDto>> reviewMap = getReviewMap(isModeInvestor,
          visibiltyField, review, format, mti);
      map.put(review.getId(), reviewMap);
    }
    return map;
  }

  public Map<String, List<MetricValueDto>> getReviewMap(boolean isModeInvestor, String visibiltyField,
      MetricTemplateInstanceReview review, SimpleDateFormat format, MetricTemplateInstance mti) {
    Map<String, List<MetricValueDto>> reviewMap = new HashMap<>();
    Date zonedReviewDate = dateUtileService.getTimeZonedDate(review.getDate());
    reviewMap.put(format.format(zonedReviewDate), new ArrayList<MetricValueDto>());
    TemplateInstance lastTemplateInstance = templateInstanceRepository
        .findFirstByTemplateIdOrderByCreationTimeDesc(mti.getTemplate().getId());
    TemplateData templateData = review.getTemplateData();
    JSONObject submission = new JSONObject(templateData.getSubmission());
    TemplateInstance templateInstance = mti.getTemplateInstance();
    JSONObject schema = new JSONObject(templateInstance.getRepresentation());
    JSONArray components = schema.getJSONArray("components");
    if (lastTemplateInstance.getId().equals(templateInstance.getId())) {
      for (int i = 0; i < components.length(); i++) {
        JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
        for (int j = 0; j < fieldsetComponents.length(); j++) {
          if (!isModeInvestor || fieldsetComponents.getJSONObject(j).has("investor")) {
            if (!isModeInvestor || fieldsetComponents.getJSONObject(j).getJSONObject("investor")
                .optBoolean("visible", false)) {
              if (fieldsetComponents.getJSONObject(j).optBoolean(visibiltyField, false)) {
                MetricValueDto metric = metricValueUtilsService.extractMetric(submission,
                    fieldsetComponents.getJSONObject(j), null, false, null);
                metric.setTemplateDataId(templateData.getId());
                metric.setTemplate(mti.getTemplate().getName());
                metric.setGroup(components.getJSONObject(i).getString("label"));
                metric.setReviewId(review.getId());
                reviewMap.get(format.format(zonedReviewDate)).add(metric);
              }
            }
          }
        }
      }
    } else {
      Map<String, String> labelByKey = new HashMap<String, String>();
      Map<String, String> groupByKey = new HashMap<String, String>();
      JSONObject lastSchema = new JSONObject(lastTemplateInstance.getRepresentation());
      JSONArray lastComponents = lastSchema.getJSONArray("components");
      for (int i = 0; i < lastComponents.length(); i++) {
        JSONArray fieldsetComponents = lastComponents.getJSONObject(i).getJSONArray("components");
        for (int j = 0; j < fieldsetComponents.length(); j++) {
          if (!isModeInvestor || fieldsetComponents.getJSONObject(j).has("investor")) {
            if (!isModeInvestor || fieldsetComponents.getJSONObject(j).getJSONObject("investor")
                .optBoolean("visible", false)) {
              addMetricElementToBothMaps(visibiltyField, labelByKey, groupByKey, lastComponents,
                  i,
                  fieldsetComponents, j);
            }
          }
        }
      }
      for (int i = 0; i < components.length(); i++) {
        JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
        for (int j = 0; j < fieldsetComponents.length(); j++) {
          if (labelByKey.keySet().contains(fieldsetComponents.getJSONObject(j).get("key"))) {
            if (!isModeInvestor || fieldsetComponents.getJSONObject(j).has("investor")) {
              if (!isModeInvestor || fieldsetComponents.getJSONObject(j).getJSONObject("investor")
                  .optBoolean("visible", false)) {
                MetricValueDto metric = metricValueUtilsService.extractMetric(submission,
                    fieldsetComponents.getJSONObject(j), labelByKey, true, null);
                metric.setTemplateDataId(templateData.getId());
                metric.setTemplate(mti.getTemplate().getName());
                metric.setGroup(groupByKey.get(fieldsetComponents.getJSONObject(j).get("key")));
                reviewMap.get(format.format(review.getDate())).add(metric);
              }
            }
          }
        }
      }
    }
    return reviewMap;
  }


  private boolean sameDay(Date date1, Date date2) {
    Calendar cal1 = Calendar.getInstance();
    Calendar cal2 = Calendar.getInstance();
    cal1.setTime(date1);
    cal2.setTime(date2);
    return cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
        && cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR);
  }


}
