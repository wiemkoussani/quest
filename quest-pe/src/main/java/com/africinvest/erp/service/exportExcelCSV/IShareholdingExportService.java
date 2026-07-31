package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.DocumentNotFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IShareholdingExportService {

  public DocumentDto exportShareholdingByDeal(HttpServletRequest request,
                                              HttpServletResponse response, Long dealId)
      throws DocumentNotFoundException, CompanyNotFoundException, DealNotFoundException;

  public DocumentDto getCapTableDocument(Long entityId, AfricinvestEntityEnumType entityType,
                                         boolean isLastEventOnly,
                                         String fundName, String companyName, String name)
      throws DealNotFoundException, CompanyNotFoundException;

  DocumentDto exportTemplate() throws InterruptedException;
}
