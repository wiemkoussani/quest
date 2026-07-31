package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.capitalCallAndDist.ExtractedCapitalCallAndDistDto;
import java.io.File;
import java.io.IOException;
import java.util.List;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

public interface ICapitalCallAndDistImport {

  void importCapitalCallAndDist(File file, AIUser user) throws IOException;

  List<ExtractedCapitalCallAndDistDto> getCapitalCallAndDistDynamic(Long id, AIUser user);

  List<EnabledEntity> saveCapitalCallAndDistDynamic(Long templateId, Long fileId,
      List<ExtractedCapitalCallAndDistDto> entities, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException;
}
