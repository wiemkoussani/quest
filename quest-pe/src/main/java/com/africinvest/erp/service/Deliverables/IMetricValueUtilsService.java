package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.deliverable.TemplateData;
import com.africinvest.erp.dto.deliverables.MetricForexRateInfoDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

public interface IMetricValueUtilsService {

  MetricValueDto createMetricValue(String templateName, JSONArray components, int i,
      JSONArray fieldsetComponents, int j);

  MetricValueDto persistNewFormulaValue(MetricValueDto metricDto, TemplateData data,
      JSONObject submission,
      double calculatedValue);

  MetricValueDto persistFormulaValueNull(MetricValueDto metricDto, TemplateData data,
      JSONObject submission);

  //Extract Data from Metric
  MetricValueDto extractMetric(JSONObject submission, JSONObject component,
      Map<String, String> labelByKey,
      boolean adaptable, MetricForexRateInfoDto forexRateInfo);
}
