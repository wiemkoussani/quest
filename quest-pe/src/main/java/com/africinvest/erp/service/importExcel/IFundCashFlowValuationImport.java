package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.fundCashFlow.ExtractedFundCashFlowDto;
import com.africinvest.erp.exception.*;
import java.io.File;
import java.io.IOException;
import java.util.List;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

public interface IFundCashFlowValuationImport {

  void importFundCashFlows(File file, AIUser user, ImportTypeEnum importTypeEnum) throws IOException;

  List<ExtractedFundCashFlowDto> getFundCashFlowsDynamic(Long id, AIUser user, ImportTypeEnum importTypeEnum);

  List<EnabledEntity> saveFundCashFlowsDynamic(Long templateId, Long fileId,
      List<ExtractedFundCashFlowDto> entities, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets, List<String> selectedColumns, AIUser user, ImportTypeEnum importTypeEnum)
      throws IOException, InvalidFormatException;

  List<String> getCashFlowFieldsLabels();

  List<CashflowFields> getCashFlowFields();
}
