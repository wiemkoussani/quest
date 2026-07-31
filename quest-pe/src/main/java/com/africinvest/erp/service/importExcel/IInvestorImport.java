package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.investor.ExtractedInvestorDto;
import java.io.File;
import java.io.IOException;
import java.util.List;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

public interface IInvestorImport {

  public void importInvestors(File file, AIUser user) throws IOException;

  List<ExtractedInvestorDto> getInvestorsDynamic(Long id, AIUser user);

  List<EnabledEntity> saveInvestorsDynamic(Long templateId, Long fileId,
      List<ExtractedInvestorDto> entities, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException;
}
