package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.MetricConfiguration;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstanceReview;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.deliverables.*;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

public interface IMetricUtilsService {

  List<MetricValueDto> extractMetricsByTemplate(Long templateId);

  MetricConfigurationVerbose extractMetricConfiguration(Company company, String category);

  Parameter getParameterFromStringCategory(String category);

  void fillTemplatesIdsFromMetricConfiguration(MetricConfiguration metricConfiguration,
      Set<Long> templateIds);

  Parameter getExistingParameterFromStringCategory(String category);

  boolean isInstanceTemplateIdentifierNotInMap(
      Map<Long, List<String>> existingIdentifiersByTemplate,
      MetricTemplateInstanceDto instance);

  void fillExistingIdentifiersByTemplateMap(Map<Long, List<String>> existingIdentifiersByTemplate,
      MetricTemplateInstance metricTemplateInstance);

  boolean compareIdentifiers(List<String> identifiersList, String identifier);


  String updateTemplateRepresentation(JSONObject schema);

  MetricTemplateInstance getAsOfDateInstance(Company company, Template template, String category,
      List<Long> visibleScenariosIdList, boolean isWithoutScenarioIncluded);

  void addKeyMetricsInv(MetricsPeriodSummary atEntrySummary, MetricTemplateInstance instance);

  void addMetricElementToBothMaps(String visibiltyField, Map<String, String> labelByKey,
      Map<String, String> groupByKey, JSONArray lastComponents, int i, JSONArray fieldsetComponents,
      int j);

  void addKeyMetrics(MetricsPeriodSummary atEntrySummary, MetricTemplateInstance instance);

  MetricTemplateInstance getAsOfDateInstance(Company company, Template template, String category);


  MetricConfiguration createMetricConfiguration(String category, Company company,
      Parameter categoryParam,
      Set<Long> configTemplateIds);

  TemplatePeriodsTemplatesVisibility getAllMetricRulesByCompany(Long companyId, String category);


  MetricTemplateInstanceData extractLastData(MetricTemplateInstance metricTemplateInstance, Date entreeDate);

  String getDecimalValue(JSONObject data, JSONObject elementSchema);


  Set<Date> extractEntreeDates(List<MetricTemplateInstance> metricTemplateInstances);

  MetricTemplateInstanceReview findLastReviewByInstanceAndDate(
      MetricTemplateInstance metricTemplateInstance,
      Date date);

  Map<Long, Map<String, List<MetricValueDto>>> generateReviewsMap(Long metricTemplateInstanceId,
      boolean isModeInvestor, String visibiltyField);
}
