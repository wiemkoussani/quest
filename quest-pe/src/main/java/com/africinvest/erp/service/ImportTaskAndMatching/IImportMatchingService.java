package com.africinvest.erp.service.ImportTaskAndMatching;

import com.africinvest.erp.dto.ImportTaskAndMatching.ImportMatchingDto;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import java.util.List;

public interface IImportMatchingService {

  ImportMatchingDto saveImportMatching(ImportMatchingDto importMatchingDto);

  ImportMatchingDto getImportMatching(String name);

  List<ImportMatchingDto> getImportMatchings();

  List<ImportMatchingDto> getImportMatchingsByType(ImportTypeEnum type);

  void deleteImportMatching(Long id);

  void deleteImportMatchings();
}
