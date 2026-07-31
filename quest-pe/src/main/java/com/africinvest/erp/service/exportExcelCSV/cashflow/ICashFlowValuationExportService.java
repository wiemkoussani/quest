package com.africinvest.erp.service.exportExcelCSV.cashflow;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.cashflow.CashflowExportDto;
import com.africinvest.erp.dto.fund.FundCashflowFilterDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface ICashFlowValuationExportService {

  DocumentDto exportFundCashFlowTemplate();

  DocumentDto exportFundValuationTemplate();

  DocumentDto exportCashFlows(
      HttpServletRequest request,
      HttpServletResponse response,
      FundCashflowFilterDto filter,
      SpecificationConfig specificationConfig);

  DocumentDto exportEnhanced(
      HttpServletRequest request,
      HttpServletResponse response,
      CashflowExportDto filter,
      SpecificationConfig specificationConfig);
}
