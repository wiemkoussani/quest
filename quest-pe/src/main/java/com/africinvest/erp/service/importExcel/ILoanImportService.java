package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.loan.ExtractedLoanDto;
import java.io.File;
import java.io.IOException;
import java.util.List;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

public interface ILoanImportService {

  void importLoan(File file, AIUser user, ImportTypeEnum importType);

  List<ExtractedLoanDto> getLoansDynamic(Long id, AIUser user, ImportTypeEnum importType);

  List<EnabledEntity> saveLoansDynamic(Long templateId, Long fileId,
      List<ExtractedLoanDto> entities, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException;
}
