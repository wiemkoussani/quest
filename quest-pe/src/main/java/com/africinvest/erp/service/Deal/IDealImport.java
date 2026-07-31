package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.deal.ExtractedDealDto;
import com.africinvest.erp.exception.GlobalFundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.io.File;
import java.io.IOException;
import java.util.List;

public interface IDealImport {

  void importDeals(File file, AIUser user);

  List<ExtractedDealDto> getDealsDynamic(Long id, AIUser user);

  List<EnabledEntity> saveDealsDynamic(Long templateId, Long fileId,
                                       List<ExtractedDealDto> entities, List<EnabledEntity> enabledEntities,
                                       List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException, WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException;
}
