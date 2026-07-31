package com.africinvest.erp.service.impl.Reporting;

import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.dto.commons.ChartConfig;
import com.africinvest.erp.dto.commons.ChartSubject;
import com.africinvest.erp.dto.comparator.Xaxe;
import com.africinvest.erp.dto.comparator.Yaxe;
import com.africinvest.erp.dto.financial.FinancialsCustomWidgetConfiguration;
import com.africinvest.erp.dto.reporting.ReportingResultChart;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.repository.parameter.OrderedParameterRepository;
import com.africinvest.erp.service.Reporting.IFinancialsReportingService;
import com.africinvest.utils.IdentifierComparator;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.SimpleDateFormat;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinancialsReportingServiceImpl implements IFinancialsReportingService {

  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;

  private final OrderedParameterRepository orderedParameterRepository;

  @Override
  public List<ReportingResultChart> getData(FinancialsCustomWidgetConfiguration widgetConfig) {
    List<ReportingResultChart> result = new ArrayList<>();
    SimpleDateFormat mdyFormat = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    String minIndentifier = "";
    String maxIndentifier = "";
    if (widgetConfig.getFilter().getDatePeriodFilter().getInterval().getMin() != null) {
      minIndentifier = "CY."
          + mdyFormat.format(widgetConfig.getFilter().getDatePeriodFilter().getInterval().getMin())
          + ".FO";
    }
    if (widgetConfig.getFilter().getDatePeriodFilter().getInterval().getMax() != null) {
      maxIndentifier = "CY."
          + mdyFormat.format(widgetConfig.getFilter().getDatePeriodFilter().getInterval().getMax())
          + ".FO";
    }
    for (ChartConfig aChartConfig : widgetConfig.getChartsDefinition()) {
      Map<String, Xaxe> resultMap = new HashMap<>();
      for (ChartSubject aChartSubject : aChartConfig.getMetrics()) {
        List<MetricTemplateInstance> preResult = (List<MetricTemplateInstance>) metricTemplateInstanceRepository
            .fetchByCompanyAndPeriodAndMetricsByTemplateInstance(
                Collections.singletonList(aChartSubject.getCompanyId()),
                widgetConfig.getFilter().getDatePeriodFilter(),
                Collections.singletonList(aChartSubject.getTemplateInstanceId()))
            .getResults();
        for (MetricTemplateInstance aFilledTemplate : preResult) {
          IdentifierComparator identifierComparator = new IdentifierComparator(
              orderedParameterRepository);
          if (widgetConfig.getFilter().getDatePeriodFilter().getInterval().getMin() != null
              && identifierComparator.compare(minIndentifier,
              aFilledTemplate.getPeriod().getIdentifier()) < 0) {
            continue;
          }
          if (widgetConfig.getFilter().getDatePeriodFilter().getInterval().getMax() != null
              && identifierComparator.compare(aFilledTemplate.getPeriod().getIdentifier(),
              maxIndentifier) < 0) {
            continue;
          }
          JSONObject submission = new JSONObject(aFilledTemplate.getTemplateData().getSubmission());
          Iterator<String> keysItr = submission.keys();
          while (keysItr.hasNext()) {
            String aKey = keysItr.next();
            if (aKey.equals(aChartSubject.getKey())) {
              JSONObject aValueObject = submission.getJSONObject(aKey);
              if (resultMap.get(aFilledTemplate.getPeriod().getIdentifier()) == null) {
                resultMap.put(aFilledTemplate.getPeriod().getIdentifier(),
                    new Xaxe(aFilledTemplate.getPeriod().getIdentifier()));
              }
              Double value = (aValueObject.isNull("_value")
                  || aValueObject.get("_value").toString().equalsIgnoreCase("null")) ? null
                  : aValueObject.getDouble("_value");
              resultMap.get(aFilledTemplate.getPeriod().getIdentifier()).getYAxeList().add(
                  new Yaxe(aChartSubject.getCompanyName(), aChartSubject.getMetricName(), value));
              break;
            }
          }
        }

      }
      ReportingResultChart reportingResultChart = new ReportingResultChart();
      reportingResultChart.setChartType(aChartConfig.getChartType().toString());
      reportingResultChart.setLegend(aChartConfig.getLegend());
      ArrayList<String> sortedMapKey = new ArrayList<>(resultMap.keySet());
      sortedMapKey.sort(new IdentifierComparator(orderedParameterRepository));
      for (String key : sortedMapKey) {
        reportingResultChart.getXAxeList().add(resultMap.get(key));
      }
      result.add(reportingResultChart);
    }
    return result;
  }
}
