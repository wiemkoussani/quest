package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.company.ExtractedCompanyDto;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.FundNotFoundException;
import com.africinvest.erp.exception.GlobalFundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import java.io.File;
import java.io.IOException;
import java.util.List;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

public interface ICompanyImport {

  void importCompanies(File file, AIUser user) throws IOException;

  List<ExtractedCompanyDto> getCompaniesDynamic(Long id, AIUser user);

  List<EnabledEntity> saveCompaniesDynamic(Long templateId, Long fileId,
      List<ExtractedCompanyDto> entities, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException, WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException, AfricinvestEntitySummaryNotFoundException, FundNotFoundException;
}
