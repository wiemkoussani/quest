package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import java.util.List;
import java.util.Map;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.ss.usermodel.DataValidation;

public interface IDataValidationService {

  DataValidation generateExcelValidationByField(String field, HSSFRow row, int targetColumn);

  Map<String, List<String>> getLoanDropdownHeadersWithIndirectAddressList(ImportTypeEnum importType);

  Map<String, String> getLoanDropdownHeadersWithAddressList(ImportTypeEnum importType);

  List<TemplateHeader> getTemplateHeaders(ImportTypeEnum importTypeEnum);

  List<String> getStandardHeaders(ImportTypeEnum importTypeEnum, String client);

  Map<String, String> getDropdownHeadersWithAddressList(ImportTypeEnum importTypeEnum, String client);

  Map<String, List<String>> getDropdownHeadersWithIndirectAddressList(ImportTypeEnum importTypeEnum, String client);

  Map<String, String> getTargetSuffixMap(ImportTypeEnum importType);
}
