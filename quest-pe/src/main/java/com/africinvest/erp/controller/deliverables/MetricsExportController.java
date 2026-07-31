package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.TemplateDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.exportExcelCSV.IMetricExportService;
import com.africinvest.erp.service.exportExcelCSV.IMetricTemplateExportService;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/metrics/exports")
public class MetricsExportController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IMetricTemplateExportService metricTemplateExportService;
  private final IMetricExportService metricExportService;

  @PostMapping(value = "/templates/reviews/{companyId}/{category}")
  public ResponseEntity<DocumentDto> exportMetricReviewsTemplate(@PathVariable Long companyId,
      @PathVariable String category, @RequestBody MetricFilterDto filter,
      HttpServletRequest request, HttpServletResponse response) {
    try {
      DocumentDto document = metricTemplateExportService.exportMetricReviewsTemplate(request,
          response, companyId,
          category, filter, QuestAppTypeEnum.ERP);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (IOException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }


  @PostMapping(value = "/templates")
  public ResponseEntity<DocumentDto> exportMetricTemplates(
      @RequestBody List<TemplateDto> templates,
      HttpServletRequest request, HttpServletResponse response) {
    try {
      DocumentDto document = metricTemplateExportService.exportMetricTemplates(request, response,
          templates);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (IOException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

  @PostMapping(value = "/templates/{companyId}/{category}")
  public ResponseEntity<DocumentDto> exportMetricsTemplate(@PathVariable Long companyId,
      @PathVariable String category, @RequestBody MetricFilterDto filter,
      HttpServletRequest request, HttpServletResponse response) {
    try {
      DocumentDto document = metricTemplateExportService.exportMetricsTemplate(request, response,
          companyId,
          category, filter, QuestAppTypeEnum.ERP);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (IOException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

  @PostMapping(value = "/{companyId}")
  public ResponseEntity<DocumentDto> exportMetrics(@PathVariable Long companyId,
      @RequestParam(name = "category", required = false, defaultValue = "Financial") String category,
      @RequestBody MetricFilterDto filter, HttpServletRequest request,
      HttpServletResponse response) {

    try {
      DocumentDto document = metricExportService.exportMetrics(request, response, companyId,
          category,
          filter,
          QuestAppTypeEnum.ERP);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (IOException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }
}
