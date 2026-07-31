package com.africinvest.erp.controller.portfolio;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.actionPlan.ActionPlanExportDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.exportExcelCSV.esg.IESGActionPlanExportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/portfolios/action-plans/export")
public class PortfolioESGActionPlanExportController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IESGActionPlanExportService esgActionPlanExportService;

  @PostMapping(value = "/all")
  @ResponseStatus(value = HttpStatus.OK)
  @PreAuthorize(value = "hasPermission(#user,'exportActionPlansToExcel')")
  public @ResponseBody ResponseEntity<DocumentDto> exportAllActionPlans(HttpServletRequest request,
      HttpServletResponse response) {
    try {
      DocumentDto document = esgActionPlanExportService.exportAllESGActionPlans(request, response);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping()
  @ResponseStatus(value = HttpStatus.OK)
  @PreAuthorize(value = "hasPermission(#user,'exportActionPlansToExcel')")
  public @ResponseBody ResponseEntity<DocumentDto> exportActionPlans(HttpServletRequest request,
      HttpServletResponse response,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody ActionPlanExportDto actionPlanExportDto) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    DocumentDto document = esgActionPlanExportService.exportEnhancedActionPlans(request, response, actionPlanExportDto,
        specificationConfig);
    return new ResponseEntity<>(document, HttpStatus.OK);
  }
}
