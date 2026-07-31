package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IFinancialExportService {

  public DocumentDto exportTemplate(HttpServletRequest request, HttpServletResponse response,
      String financialSector)
      throws DocumentNotFoundException;
}
