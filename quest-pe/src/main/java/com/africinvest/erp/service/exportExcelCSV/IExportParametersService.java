package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import java.util.List;
import java.util.Map;

public interface IExportParametersService {

  Map<String, List<String>> generateParamsMapByType(ImportTypeEnum importTypeEnum, String client);

}
