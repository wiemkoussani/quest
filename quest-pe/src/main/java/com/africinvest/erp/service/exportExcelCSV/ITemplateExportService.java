package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.exception.TemplateInstanceNotFoundException;

public interface ITemplateExportService {

  public DocumentDto exportTemplate(Long templateId)
      throws DocumentNotFoundException, TemplateInstanceNotFoundException;

}
