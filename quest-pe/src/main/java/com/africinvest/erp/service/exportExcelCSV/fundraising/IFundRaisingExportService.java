package com.africinvest.erp.service.exportExcelCSV.fundraising;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.FundRaising.FundRaisingExportDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IFundRaisingExportService {

  DocumentDto exportFundRaisings(
      HttpServletRequest request,
      HttpServletResponse response,
      FundRaisingExportDto filter,
      SpecificationConfig specificationConfig);
}
