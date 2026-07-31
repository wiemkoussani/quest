package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.fund.ExtractedFundDto;
import java.io.File;
import java.io.IOException;
import java.util.List;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

public interface IFundImport {

  void importFunds(File file, AIUser user) throws IOException;

  List<ExtractedFundDto> getFundsDynamic(Long id, AIUser user);

  List<EnabledEntity> saveFundsDynamic(Long templateId, Long fileId,
      List<ExtractedFundDto> entities, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException;
}
