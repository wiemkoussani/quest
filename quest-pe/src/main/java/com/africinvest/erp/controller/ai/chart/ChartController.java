package com.africinvest.erp.controller.ai.chart;

import com.africinvest.erp.dto.ai.chart.ChartGenerationResponse;
import com.africinvest.erp.service.ai.chart.IAiChartService;
import java.security.Principal;
import java.util.Map;

import com.africinvest.utils.response.CustomerResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/charts")
public class ChartController {

    private final IAiChartService aiChartService;

  public ChartController(IAiChartService aiChartService) {
      this.aiChartService = aiChartService;
  }


  @GetMapping
  public CustomerResponse<ChartGenerationResponse> getChartFromCompanyMetrics(
          @RequestParam("userQuery") String userQuery,
          Principal principal) {
      return new CustomerResponse<>(aiChartService.generateChartPipeline(principal,userQuery), HttpStatus.OK);
  }

  @PutMapping(value = "/custom")
  public CustomerResponse<Map<String, Object>> getCustomChart(
          @RequestBody Object chart,
          @RequestParam("user_query") String userQuery,
          Principal principal) {
      return new CustomerResponse<>(aiChartService.customizeChart(principal, chart, userQuery), HttpStatus.OK);
  }
}
