package com.africinvest.erp.service.exportExcelCSV.fees;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.FeesFilterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.fees.FeesExportDto;
import com.africinvest.erp.dto.exportCSVExcel.fees.FeesHistoryExportDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IFeesExportService {

  public DocumentDto exportFiltredFees(HttpServletRequest request, HttpServletResponse response,
      FeesFilterDto feesFilterDto) throws DocumentNotFoundException;

  public DocumentDto exportAllFees(HttpServletRequest request, HttpServletResponse response)
      throws DocumentNotFoundException;

  public DocumentDto exportRegisterFees(Long feesId) throws DocumentNotFoundException;

  DocumentDto exportEnhancedFees(
      HttpServletRequest request,
      HttpServletResponse response,
      FeesExportDto feesExportDto,
      SpecificationConfig specificationConfig);

  public DocumentDto exportAllRegisterFees() throws DocumentNotFoundException;

  public DocumentDto exportFiltredRegisterFees(HttpServletRequest request,
      HttpServletResponse response,
      FeesFilterDto feesFilterDto) throws DocumentNotFoundException;

  DocumentDto exportFeesHistory(HttpServletRequest request, HttpServletResponse response, FeesHistoryExportDto feesHistoryExportDto,
      Long feeID);
}
