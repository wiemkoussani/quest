package com.africinvest.erp.service.grantmanagement;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.grantManagement.ImportExceptionsHistory;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.grantmanagement.ImportExceptionsHistoryDto;
import com.africinvest.erp.dto.grantmanagement.ImportExceptionsHistoryFilter;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import org.springframework.data.domain.PageRequest;

import java.util.Date;
import java.util.List;

public interface IImportExceptionHistoryService {

  ImportExceptionsHistory save(ImportExceptionsHistory importExceptionsHistory);

  ImportExceptionsHistory createMissingRequiredFileException(GrantStatusEnum status);

  ImportExceptionsHistory createMissingRequiredFieldException(GrantStatusEnum status, int requiredField, ImportTypeEnum type, String filePath);

  ImportExceptionsHistory createParameterNotFoundException(GrantStatusEnum status, int requiredField, ImportTypeEnum type, String filePath);

  ImportExceptionsHistory createDuplicatedParameterException(GrantStatusEnum status, int requiredField, ImportTypeEnum type, String filePath);

  ImportExceptionsHistory createSuccessHistory(GrantStatusEnum status, String filePath);

  ImportExceptionsHistory createDataFormatException(GrantStatusEnum status, int field, String expectedFormat, ImportTypeEnum relatedEntity, String filePath);

  ImportExceptionsHistory createLengthFieldValueException(GrantStatusEnum status, int field, int foundLength, ImportTypeEnum relatedEntity, String filePath);

  ImportExceptionsHistory createDateFieldValueException(GrantStatusEnum status, int field, Date date, ImportTypeEnum relatedEntity, String filePath);

  List<ImportExceptionsHistoryDto> findAll();

  ResultListWrapper<ImportExceptionsHistoryDto> getHistoryPage(ImportExceptionsHistoryFilter filter, PageRequest page, SpecificationConfig specificationConfig);

  ImportExceptionsHistory createOnGoingProcessException(String filePath, GrantStatusEnum status);

  ImportExceptionsHistory createInvalidEntityRelationException(GrantStatusEnum status, ImportTypeEnum type, String details, String filePath);

  ImportExceptionsHistory createTooManyAccessAttemptsException(GrantStatusEnum status);

  ImportExceptionsHistory createFolderWithUnknownPrefixException();

  ImportExceptionsHistory createMissingDecisionFolder(GrantStatusEnum status, String filePath);

  ImportExceptionsHistory createMissingFirstUnlockRequestFolder(GrantStatusEnum status, String filePath);

  ImportExceptionsHistory createModifyCompanyWithInvestorCategoryException(GrantStatusEnum status, ImportTypeEnum importTypeEnum, String filePath);

  ImportExceptionsHistory createModifyCompanyWithSicarTypeException(GrantStatusEnum status, ImportTypeEnum importTypeEnum, String filePath);
}
