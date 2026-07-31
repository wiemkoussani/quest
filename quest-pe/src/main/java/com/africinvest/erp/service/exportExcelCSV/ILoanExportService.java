package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;

public interface ILoanExportService {

  DocumentDto exportLoanTemplate(ImportTypeEnum importType);
}
