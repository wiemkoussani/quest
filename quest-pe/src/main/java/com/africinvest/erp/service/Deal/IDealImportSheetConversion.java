package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.importExcel.ImportInfoDto;
import com.africinvest.erp.exception.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

public interface IDealImportSheetConversion {

  LinkedHashMap<CompanyDealTeamWrapperDto, ImportInfoDto> sheetToDeals(InputStream fileInputStream,
      AIUser user, boolean isDynamic)
      throws NotUniqueResultException, ResultNotFoundException, InvalidContentException, SecurityException, IOException, MandatoryFieldException, IncorrectException, BooleanException, AlreadyExistException, InvalidFormatException, WorkflowDefinitionNotFoundException, AccessRightsException;

}
