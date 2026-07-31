package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.converters.mappers.grantmanagement.ImportExceptionsHistoryMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.grantManagement.ImportExceptionsHistory;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.grantmanagement.ImportExceptionsHistoryDto;
import com.africinvest.erp.dto.grantmanagement.ImportExceptionsHistoryFilter;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.ImportExceptionsTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.ImportHistoryFinalStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.ImportedFolderTypeEnum;
import com.africinvest.erp.exception.GrantManagement.RequiredFieldEmptyException;
import com.africinvest.erp.repository.grantmanagement.ImportExceptionsHistoryRepository;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import com.africinvest.erp.service.grantmanagement.imports.IFolderManagement;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class ImportExceptionsHistoryServiceImpl implements IImportExceptionHistoryService {

  private final ImportExceptionsHistoryRepository importExceptionsHistoryRepository;
  private final ImportExceptionsHistoryMapper importExceptionsHistoryMapper;
  private final IFolderManagement folderManagementService;
  private final GrantImportNotificationUtils grantImportNotificationUtils;


  @Override
  public ImportExceptionsHistory save(ImportExceptionsHistory importExceptionsHistory) {
    return importExceptionsHistoryRepository.save(importExceptionsHistory);
  }

  @Override
  public ImportExceptionsHistory createMissingRequiredFileException(GrantStatusEnum status) {
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    String folderName = folderManagementService.getFolderName(status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.MISSING_REQUIRED_FILE;
    String missingFilesNames = folderManagementService.findMissingFilesIfExists(status).toString();
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, missingFilesNames, null, folderName, null, null, null);
  }

  @Override
  public ImportExceptionsHistory createMissingRequiredFieldException(GrantStatusEnum status, int requiredField, ImportTypeEnum relatedEntity, String filePath) {
    String benefitDecisionNumber = null;
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    String folderName = folderManagementService.getFolderName(status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.MISSING_REQUIRED_FIELD;
    try {
      benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
      grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
      return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, Integer.toString(requiredField), relatedEntity, folderName, Objects.requireNonNullElse(benefitDecisionNumber, ""), null, null);
    } catch (RequiredFieldEmptyException rq) {
      grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
      importExceptionsHistoryRepository.save(new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, Integer.toString(requiredField), relatedEntity, folderName, Objects.requireNonNullElse(benefitDecisionNumber, ""), null, null));
      throw new RequiredFieldEmptyException(" benefit decision number empty field");
    }
  }

  @Override
  public ImportExceptionsHistory createParameterNotFoundException(GrantStatusEnum status, int requiredField, ImportTypeEnum relatedEntity, String filePath) {
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    String folderName = folderManagementService.getFolderName(status);
    String benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.PARAMETER_NOT_FOUND;
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, Integer.toString(requiredField), relatedEntity, folderName, benefitDecisionNumber, null, null);
  }

  @Override
  public ImportExceptionsHistory createDuplicatedParameterException(GrantStatusEnum status, int requiredField, ImportTypeEnum relatedEntity, String filePath) {
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    String folderName = folderManagementService.getFolderName(status);
    String benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.DUPLICATED_PARAMETER;
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, Integer.toString(requiredField), relatedEntity, folderName, benefitDecisionNumber, null, null);
  }

  @Override
  public ImportExceptionsHistory createSuccessHistory(GrantStatusEnum status, String filePath) {
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    String folderName = folderManagementService.getFolderName(status);
    String benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    grantImportNotificationUtils.sendGrantSuccessNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, null, ImportHistoryFinalStatusEnum.SUCCESS, null, null, folderName, benefitDecisionNumber, null, null);
  }

  @Override
  public ImportExceptionsHistory createDataFormatException(GrantStatusEnum status, int field, String expectedFormat, ImportTypeEnum relatedEntity, String filePath) {
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    String folderName = folderManagementService.getFolderName(status);
    String benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.DATA_FORMAT_INVALID;
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, Integer.toString(field), relatedEntity, folderName, benefitDecisionNumber, null, expectedFormat);
  }

  @Override
  public ImportExceptionsHistory createLengthFieldValueException(GrantStatusEnum status, int field, int foundLength, ImportTypeEnum relatedEntity, String filePath) {
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    String folderName = folderManagementService.getFolderName(status);
    String benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.DATA_FORMAT_INVALID;
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, Integer.toString(field), relatedEntity, folderName, benefitDecisionNumber, foundLength, null);
  }

  @Override
  public ImportExceptionsHistory createDateFieldValueException(GrantStatusEnum status, int field, Date date, ImportTypeEnum relatedEntity, String filePath) {
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    String folderName = folderManagementService.getFolderName(status);
    String benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.DATA_VALUE_INVALID;
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, Integer.toString(field), relatedEntity, folderName, benefitDecisionNumber, null, null);
  }

  @Override
  public ImportExceptionsHistory createOnGoingProcessException(String filePath, GrantStatusEnum status) {
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    String folderName = folderManagementService.getFolderName(status);
    String benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.ONGOING_PROCESS;
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, null, null, folderName, benefitDecisionNumber, null, null);
  }

  @Override
  public ImportExceptionsHistory createInvalidEntityRelationException(GrantStatusEnum status, ImportTypeEnum type, String details, String filePath) {
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    String folderName = folderManagementService.getFolderName(status);
    String benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.INVALID_ENTITY_RELATION;
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, details, type, folderName, benefitDecisionNumber, null, null);
  }

  @Override
  public ImportExceptionsHistory createTooManyAccessAttemptsException(GrantStatusEnum status) {
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    String folderName = folderManagementService.getFolderName(status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.FOLDER_ACCESS_ATTEMPTS_EXCEEDED;
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, null, null, folderName, null, null, null);
  }

  @Override
  public ImportExceptionsHistory createFolderWithUnknownPrefixException() {
    String folderName = folderManagementService.getFolderName(null);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.FOLDER_WITH_UNKNOWN_PREFIX;
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, null);
    return new ImportExceptionsHistory(new Date(), null, null, exceptionType, ImportHistoryFinalStatusEnum.FAILED, null, null, folderName, null, null, null);
  }

  @Override
  public ImportExceptionsHistory createMissingDecisionFolder(GrantStatusEnum status, String filePath) {
    String folderName = folderManagementService.getFolderName(status);
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.DECISION_FOLDER_NOT_YET_TREATED;
    String benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, null, null, folderName, benefitDecisionNumber, null, null);
  }

  @Override
  public ImportExceptionsHistory createMissingFirstUnlockRequestFolder(GrantStatusEnum status, String filePath) {
    String folderName = folderManagementService.getFolderName(status);
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.FIRST_UNLOCK_REQUEST_NOT_YET_TREATED;
    String benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, null, null, folderName, benefitDecisionNumber, null, null);
  }

  @Override
  public ImportExceptionsHistory createModifyCompanyWithInvestorCategoryException(GrantStatusEnum status, ImportTypeEnum importTypeEnum, String filePath) {
    String folderName = folderManagementService.getFolderName(status);
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.MODIFY_COMPANY_WITH_CATEGORY_INVESTOR_NOT_ALLOWED;
    String benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, null, null, folderName, benefitDecisionNumber, null, null);
  }

  @Override
  public ImportExceptionsHistory createModifyCompanyWithSicarTypeException(GrantStatusEnum status, ImportTypeEnum importTypeEnum, String filePath) {
    String folderName = folderManagementService.getFolderName(status);
    ImportedFolderTypeEnum folderType = folderManagementService.getFolderType(status);
    ImportExceptionsTypeEnum exceptionType = ImportExceptionsTypeEnum.MODIFY_COMPANY_WITH_TYPE_SICAR_NOT_ALLOWED;
    String benefitDecisionNumber = GrantImportUtils.getBenefitDecisionNumberFromSheet(filePath, status);
    grantImportNotificationUtils.sendGrantFailureNotification(folderName, status);
    return new ImportExceptionsHistory(new Date(), status, folderType, exceptionType, ImportHistoryFinalStatusEnum.FAILED, null, null, folderName, benefitDecisionNumber, null, null);

  }

  @Override
  public List<ImportExceptionsHistoryDto> findAll() {
    return importExceptionsHistoryMapper.importExceptionsHistoryListToImportExceptionsHistoryDtoList(importExceptionsHistoryRepository.findAll());
  }

  @Override
  public ResultListWrapper<ImportExceptionsHistoryDto> getHistoryPage(ImportExceptionsHistoryFilter filter, PageRequest page,
                                                                      SpecificationConfig specificationConfig) {

    List<ImportExceptionsHistory> histories = importExceptionsHistoryRepository.findAllByOrderByReceptionDateDesc(page).getContent();
    Long count = importExceptionsHistoryRepository.count();
    List<ImportExceptionsHistoryDto> dtos = importExceptionsHistoryMapper.importExceptionsHistoryListToImportExceptionsHistoryDtoList(histories);
    return new ResultListWrapper<>(count, dtos);
  }


}
