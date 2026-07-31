package com.africinvest.erp.service.ai.chart;

import com.africinvest.erp.dto.ai.chart.ChartGenerationResponse;

import java.security.Principal;
import java.util.Map;

public interface IAiChartService {


  /**
   * Customizes an existing chart based on a user query.
   *
   * @param principal the currently authenticated user
   * @param chart     the existing chart configuration object to customize
   * @param userQuery a query string describing how the chart should be modified
   * @return an Object representing the updated chart configuration
   */
  Map<String, Object> customizeChart(Principal principal, Object chart, String userQuery);

  /**
   * Generates a chart based on the user query.
   *
   * @param principal the currently authenticated user
   * @param userQuery a user query to filter or customize chart data
   * @return an Object representing the chart configuration (usually a Highcharts options object)
   */
  ChartGenerationResponse generateChartPipeline(Principal principal, String userQuery);


}
