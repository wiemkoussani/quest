package com.africinvest.erp.service.exportExcelCSV.contcts;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.crm.ContactExportDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IContactExportService {

  DocumentDto exportAllContacts(HttpServletRequest request, HttpServletResponse response)
      throws DocumentNotFoundException;

  DocumentDto exportFiltredContacts(
      HttpServletRequest request,
      HttpServletResponse response,
      ContactExportDto contactExportDto,
      SpecificationConfig specConfig)
      throws DocumentNotFoundException;

  DocumentDto exportContactTemplate();
}
