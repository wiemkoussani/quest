package com.africinvest.erp.service.exportExcelCSV.investor;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.Investors.InvestorsExportDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IInvestorExportService {

  public DocumentDto exportAllInvestors(HttpServletRequest request, HttpServletResponse response)
      throws DocumentNotFoundException;

  public DocumentDto exportInvestors(
      HttpServletRequest request,
      HttpServletResponse response,
      InvestorsExportDto investorFilterDto,
      SpecificationConfig specConfig)
      throws DocumentNotFoundException;

  public DocumentDto exportInvestorTemplate();
}
