package com.africinvest.erp.service.exportExcelCSV.capitalCall;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.capitalCall.CapitalCallExportDto;
import com.africinvest.erp.dto.fund.CapitalCallAndDistFilter;
import com.africinvest.erp.exception.DocumentNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface ICapitalCallAndDistExportService {

  public DocumentDto exportAllCapitalCallAndDists(
      HttpServletRequest request, HttpServletResponse response) throws DocumentNotFoundException;

  public DocumentDto exportFiltredCapitalCallAndDists(
      HttpServletRequest request,
      HttpServletResponse response,
      CapitalCallAndDistFilter capitalCallAndDistFilter,
      String searchTerm)
      throws DocumentNotFoundException;

  DocumentDto exportCapitalCallAndDistTemplate();

  public DocumentDto exportEnhancedCapitalCallAndDists(
      HttpServletRequest request,
      HttpServletResponse response,
      CapitalCallExportDto capitalCallExportDto,
      SpecificationConfig specificationConfig);
}
