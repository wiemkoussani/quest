package com.africinvest.erp.service.exportExcelCSV.esg;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.actionPlan.ActionPlanExportDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IESGActionPlanExportService {

  public DocumentDto exportAllESGActionPlans(HttpServletRequest request,
      HttpServletResponse response)
      throws DocumentNotFoundException;

  DocumentDto exportEnhancedActionPlans(
      HttpServletRequest request,
      HttpServletResponse response,
      ActionPlanExportDto filter,
      SpecificationConfig specificationConfig);

}
