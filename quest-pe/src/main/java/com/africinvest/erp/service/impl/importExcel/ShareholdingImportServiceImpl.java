package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ShareholdingMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.CapTable;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.shareholding.Shareholder;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.*;
import com.africinvest.erp.dto.importExcel.capTable.CapTableAndOperations;
import com.africinvest.erp.dto.importExcel.capTable.ExtractedCapTableDto;
import com.africinvest.erp.dto.shareholding.AddNewOperationDto;
import com.africinvest.erp.dto.shareholding.CapTableDTO;
import com.africinvest.erp.dto.shareholding.ShareholderDto2;
import com.africinvest.erp.dto.shareholding.ShareholdingImportPayload;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.enumerations.ShareholdingEventTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CapTableRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.shareholding.ShareholderRepository;
import com.africinvest.erp.repository.task.NotificationRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.erp.service.importExcel.IShareholdingImportService;
import com.africinvest.erp.service.shareholding.IShareholdingOperationService;
import com.africinvest.utils.DateUtileService;
import com.africinvest.utils.ImportNotificationUtilService;
import com.africinvest.utils.ImportUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.Map.Entry;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ShareholdingImportServiceImpl implements IShareholdingImportService {

  private final static int firstShareholderIndex = 12;
  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.SHAREHOLDING;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IShareholdingOperationService shareholdingOperationService;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final ShareholderRepository shareholderRepository;
  private final CompanyRepository companyRepository;
  private final CapTableRepository capTableRepository;
  private final NotificationRepository notificationRepository;
  private final IPushNotificationService pushNotificationService;
  private final IDynamicErrorHandling errorHandler;
  private final IImportService importService;
  private final ImportNotificationUtilService notificationUtil;
  private final ShareholdingMapper shareholdingMapper;
  private final DateUtileService dateUtileService;
  private final AfricinvestEntityMapper africinvestEntityMapper;

  @Value("${application.temporaryFileImport}")
  private String importPath;

  @Override
  @Transactional
  public void importShareholding(MultipartFile multipartFile, AIUser user, String capTableName,
      Long companyId) throws IOException {
    File file = new File(importPath + multipartFile.getOriginalFilename());
    multipartFile.transferTo(file);
    try {
      List<CapTableAndOperations> capTablesToImport = this.importFile(new FileInputStream(file), capTableName, companyId,
          user, false).keySet().stream().toList();
      for (CapTableAndOperations capTableAndOperations : capTablesToImport) {
        if (this.persistCapTable(capTableAndOperations, user)) {
          this.sendSuccessNotification(file.getName(), user);
        }
      }
    } catch (Exception e) {
      logger.error("An error occurred", e);
    }
    Files.deleteIfExists(file.toPath());
  }

  @Override
  public List<ExtractedCapTableDto> getCapTablesDynamic(Long id, String capTableName,
      Long companyId, AIUser user) {
    InputStream fileInputStream = importService.getFileInputStream(id);
    LinkedHashMap<CapTableAndOperations, ImportInfoDto> generatedCapTables;
    List<ExtractedCapTableDto> capTablesToImport = new ArrayList<>();
    try {
      generatedCapTables = this.importFile(fileInputStream, capTableName, companyId, user, true);
      for (Map.Entry<CapTableAndOperations, ImportInfoDto> entry : generatedCapTables.entrySet()) {
        ExtractedCapTableDto extractedCapTable = new ExtractedCapTableDto(entry.getKey(),
            entry.getValue().getSheetName(), entry.getValue().getErrors());
        capTablesToImport.add(extractedCapTable);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException | MandatoryFieldException | IOException | BooleanException |
             IncorrectException | AlreadyExistException | AccessRightsException e) {
      logger.error("An error occurred", e);
    }
    return capTablesToImport;
  }

  @Override
  public List<EnabledEntity> saveCaptablesDynamic(Long templateId,
      List<ExtractedCapTableDto> entities, List<EnabledEntity> enabledEntities, AIUser user)
      throws IOException, InvalidFormatException, FundNotFoundException {
    for (ExtractedCapTableDto capTableInfo : entities) {
      this.persistCapTable(capTableInfo.getEntity(), user);
    }
    this.notificationUtil.sendImportNotification(entities.isEmpty(), importTypeEnum, user);
    return enabledEntities;
  }

  public boolean persistCapTable(CapTableAndOperations capTableAndOperations, AIUser user) {
    CapTable capTable = capTableRepository.getReferenceById(capTableAndOperations.getCapTable().getId());
    List<AddNewOperationDto> operations = capTableAndOperations.getOperations();
    AfricinvestEntityEnumType entityType = AfricinvestEntityEnumType.COMPANY;
    List<ShareholdingEvent> shareholdingEvents = new ArrayList<>();
    int eventIndex = 0;
    for (AddNewOperationDto addNewOperationDto : operations) {
      try {
        shareholdingOperationService.addOperation(capTable.getCapitalization().getCompany().getId(),
            addNewOperationDto, entityType, capTable.getName());
        eventIndex++;
      } catch (Exception e) {
        String description = this.eventTypeEnumToString(addNewOperationDto.getEventType()) +
            " column: " + (char) (eventIndex + 'B') + " is not accepted.";
        this.sendErrorNotification(description, user);
        return false;
      }
    }
    ShareholdingImportPayload importPayload = new ShareholdingImportPayload(
        capTable.getShareholders(), shareholdingEvents);
    capTable.getShareholdingEvents().addAll(importPayload.getShareholdingEvents());
    capTable.getShareholders().addAll(importPayload.getShareholders());
    return true;
  }

  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public void sendErrorNotification(String description, AIUser user) {
    Notification notification = new Notification("Import Shareholding",
        NotificationStatusEnum.ERROR, user,
        description);
    new Thread(() -> notificationRepository.save(notification)).start();
    pushNotificationService.pushToUser(user.getId() + QuestAppTypeEnum.ERP.toString(), "Import Notification",
        "Failed: " + description);
  }

  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public void sendSuccessNotification(String fileName, AIUser user) {
    Notification notification = new Notification("Import Shareholding",
        NotificationStatusEnum.SUCCESS, user);
    notification.setDescription("The import of " + fileName + " has been successfully made!");
    notificationRepository.save(notification);
    this.pushNotificationService.pushToUserAfterTransactionCommit(user.getId() + QuestAppTypeEnum.ERP.toString(),
        "Import Notification", "Import Shareholding Succeeded");
  }


  public LinkedHashMap<CapTableAndOperations, ImportInfoDto> importFile(InputStream fileInputStream,
      String capTableName, Long companyId, AIUser user, boolean isDynamic)
      throws IOException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, ResultNotFoundException, AlreadyExistException, InvalidContentException, AccessRightsException {
    Workbook workbook = new XSSFWorkbook(fileInputStream);
    LinkedHashMap<CapTableAndOperations, ImportInfoDto> capTables = new LinkedHashMap<>();
    for (int i = 1; i < workbook.getNumberOfSheets(); i++) {
      Sheet sheet = workbook.getSheetAt(i);
      if (!sheet.getSheetName()
          .equals(ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME))) {
        notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.WRONG_TEMPLATE,
            user);
      } else {
        Entry<CapTableAndOperations, List<ImportErrorDto>> capTableInfo = this.getCapTable(
            sheet, capTableName, companyId, user, isDynamic);
        ImportInfoDto importInfoDto = new ImportInfoDto(0, capTableInfo.getValue());
        capTables.put(capTableInfo.getKey(), importInfoDto);
      }
    }
    fileInputStream.close();
    workbook.close();
    return capTables;
  }

  public Entry<CapTableAndOperations, List<ImportErrorDto>> getCapTable(Sheet sheet,
      String capTableName, Long companyId, AIUser user, boolean isDynamic)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Company company = companyRepository.getReferenceById(companyId);
    CapTable capTable = capTableRepository.findByNameAndCompany(capTableName, company).orElse(null);
    CapTableDTO capTableDTO = new CapTableDTO();
    List<AddNewOperationDto> operations = new ArrayList<>();
    List<ImportErrorDto> errorsList = new ArrayList<>();
    if (capTable != null) {
      ImportTempInfo tempInfo = new ImportTempInfo(capTable.getName(), isDynamic, errorsList, user);
      operations = this.getOperations(sheet, capTable, tempInfo);
      capTableDTO = shareholdingMapper.captableToCapTableDto(capTable);
    } else {
      String description = "CapTable Not found.";
      this.sendErrorNotification(description, user);
    }
    return Map.entry(new CapTableAndOperations(capTableDTO, operations), errorsList);
  }

  public List<AddNewOperationDto> getOperations(Sheet sheet, CapTable capTable,
      ImportTempInfo tempInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Shareholder> shareholders = capTable.getShareholders();
    List<Shareholder> newShareholders = this.getShareholders(sheet, capTable, shareholders,
        tempInfo);
    shareholders.addAll(newShareholders);
    List<AddNewOperationDto> operations = new ArrayList<>();
    for (int eventIndex = 1; eventIndex <= this.getLastEventIndex(sheet); eventIndex++) {
      AddNewOperationDto addNewOperationDto = this.createAddNewOperationParams(sheet, eventIndex,
          shareholders, newShareholders, tempInfo);
      operations.add(addNewOperationDto);
    }
    return operations;
  }

  public short getLastEventIndex(Sheet sheet) {
    for (int i = 1; i <= sheet.getRow(0).getLastCellNum(); i++) {
      if (sheet.getRow(0).getCell(i) == null || sheet.getRow(0).getCell(i).getStringCellValue()
          .equals("") || sheet.getRow(0).getCell(i).getStringCellValue() == null) {
        return (short) (i - 1);
      }
    }
    return sheet.getRow(0).getLastCellNum();
  }

  public List<Shareholder> getShareholders(Sheet sheet, CapTable capTable,
      List<Shareholder> capTableShareHolders, ImportTempInfo tempInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Shareholder> result = new ArrayList<>();
    for (int shareholderIndex = firstShareholderIndex; shareholderIndex <= getLastShareholderIndex(
        sheet); shareholderIndex++) {
      Shareholder shareholder = new Shareholder();
      shareholder.setCapTable(capTable);
      String shareHolderName = ImportUtils.getCellValue(sheet.getRow(shareholderIndex).getCell(0));
      List<AfricinvestEntitySummary> africinvestEntitySummaries = africinvestEntitySummaryRepository
          .findByWordSearch(shareHolderName);
      if (africinvestEntitySummaries.size() > 1) {
        this.generateImportError(sheet, shareholderIndex, 0, "Shareholder", shareHolderName,
            tempInfo, ImportErrorType.DUPLICATED);
      }
      if (africinvestEntitySummaries.isEmpty()) {
        this.generateImportError(sheet, shareholderIndex, 0, "Shareholder", shareHolderName,
            tempInfo, ImportErrorType.NOTFOUND);
      }
      shareholder.setShareholderDetails(africinvestEntitySummaries.get(0));
      if (this.containsShareHolder(capTableShareHolders, shareholder) == null) {
        shareholder = shareholderRepository.save(shareholder);
        result.add(shareholder);
      }
    }
    return result;
  }

  public Shareholder containsShareHolder(List<Shareholder> shareHolders, Shareholder shareholder) {
    for (Shareholder element : shareHolders) {
      if (element.getShareholderDetails().equals(shareholder.getShareholderDetails())) {
        return element;
      }
    }
    return null;
  }

  public AddNewOperationDto createAddNewOperationParams(Sheet sheet, int eventIndex,
      List<Shareholder> shareholders, List<Shareholder> newShareholders, ImportTempInfo tempInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    AddNewOperationDto result = new AddNewOperationDto();
    result.setEventType(eventTypeToEnum(ImportUtils.getCellValue(getCellByIndexAndName(sheet, eventIndex, "Shareholding Events"))));
    Cell dateCell = getCellByIndexAndName(sheet, eventIndex, "Date (dd/mm/yyyy)");
    ImportErrorInfo errorInfo = this.setError(dateCell.getRowIndex(), dateCell.getColumnIndex(), "Date", ImportUtils.getCellValue(dateCell),
        tempInfo);
    Date date = dateUtileService.getDateValueAndHandleError(errorInfo, dateCell);
    result.setEventDate(date);
    if (result.getEventDate() == null) {
      shareholderRepository.deleteAll(newShareholders);
      this.generateImportError(sheet, dateCell.getRowIndex(), eventIndex, "Date", "", tempInfo, ImportErrorType.REQUIRED);
    }
    result.setAmount(ImportUtils.getNumericValue(getCellByIndexAndName(sheet, eventIndex, "Amount")));
    result.setCapitalStock(ImportUtils.getNumericValue(getCellByIndexAndName(sheet, eventIndex, "Capital Stock")));
    result.setDescription(ImportUtils.getCellValue(getCellByIndexAndName(sheet, eventIndex, "Comment")));
    Double sharesIssued = ImportUtils.getNumericValue(getCellByIndexAndName(sheet, eventIndex, "Shares Issued"));
    Cell splitCoeffCell = getCellByIndexAndName(sheet, eventIndex, "Split Coefficient");
    result.setSplitCoeff(ImportUtils.getNumericValue(splitCoeffCell));
    if (result.getEventType() == ShareholdingEventTypeEnum.SPLIT && (result.getSplitCoeff() == null || result.getSplitCoeff() == 0)) {
      shareholderRepository.deleteAll(newShareholders);
      this.generateImportError(sheet, splitCoeffCell != null ? splitCoeffCell.getRowIndex() : null, eventIndex, "Split Coefficient", "",
          tempInfo, ImportErrorType.REQUIRED);
    }
    if (result.getAmount() != null && sharesIssued != null && sharesIssued != 0) {
      result.setConversionPrice(result.getAmount() / sharesIssued);
    }
    if (result.getEventType() == ShareholdingEventTypeEnum.STOCK) {
      updateAddNewOperationParamsForStockShareholdingEvent(sheet, eventIndex, shareholders, result);
    } else if (result.getEventType() == ShareholdingEventTypeEnum.CASHOUT) {
      updateAddNewOperationParamsForCashoutShareholdingEvent(sheet, eventIndex, shareholders, result);
    } else if (result.getEventType() == ShareholdingEventTypeEnum.TRANSFER) {
      updateAddNewOperationParamsForTransferShareholdingEvent(sheet, eventIndex, shareholders, newShareholders, tempInfo, result,
          sharesIssued);
    } else if (result.getEventType() == ShareholdingEventTypeEnum.CONVERSION
        || result.getEventType() == ShareholdingEventTypeEnum.INCREASE
        || result.getEventType() == ShareholdingEventTypeEnum.INCORPORATION) {
      updateAddNewOperationParamsForOtherShareholdingEvents(sheet, eventIndex, shareholders, result);
    }
    return result;
  }

  public void updateAddNewOperationParamsForOtherShareholdingEvents(Sheet sheet, int eventIndex, List<Shareholder> shareholders,
      AddNewOperationDto result) {
    for (int shareholderIndex = firstShareholderIndex;
        shareholderIndex <= getLastShareholderIndex(sheet); shareholderIndex++) {
      if (getNumericValueNullSafe(sheet.getRow(shareholderIndex).getCell(eventIndex)) == null) {
        continue;
      }
      ShareholderDto2 shareholderDto2 = this.getShareholderDtoFromName(sheet, shareholders, eventIndex, shareholderIndex);
      result.getIncreaseShareholder().add(shareholderDto2);
    }
  }

  public void updateAddNewOperationParamsForTransferShareholdingEvent(Sheet sheet, int eventIndex, List<Shareholder> shareholders,
      List<Shareholder> newShareholders,
      ImportTempInfo tempInfo, AddNewOperationDto result, Double sharesIssued)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Cell fromCell = getCellByIndexAndName(sheet, eventIndex, "From");
    result.setTransferForm(this.getShareholderDtoFromCell(shareholders, fromCell));
    if (result.getTransferForm() == null) {
      shareholderRepository.deleteAll(newShareholders);
      this.generateImportError(sheet, fromCell != null ? fromCell.getRowIndex() : null, eventIndex, "Shareholder From", "", tempInfo,
          ImportErrorType.NOTFOUND);
    }
    Cell toCell = getCellByIndexAndName(sheet, eventIndex, "To");
    result.setTransferTo(this.getShareholderDtoFromCell(shareholders, toCell));
    if (result.getTransferTo() == null) {
      shareholderRepository.deleteAll(newShareholders);
      this.generateImportError(sheet, toCell != null ? toCell.getRowIndex() : null, eventIndex, "Shareholder To", "", tempInfo,
          ImportErrorType.NOTFOUND);
    }
    result.setTransferSharesCount(sharesIssued);
    if (result.getTransferSharesCount() == null || result.getTransferSharesCount() == 0) {
      shareholderRepository.deleteAll(newShareholders);
      this.generateImportError(sheet, toCell != null ? toCell.getRowIndex() : null, eventIndex, "Shares Issued", "", tempInfo,
          ImportErrorType.REQUIRED);
    }
  }

  public void updateAddNewOperationParamsForCashoutShareholdingEvent(Sheet sheet, int eventIndex, List<Shareholder> shareholders,
      AddNewOperationDto result) {
    for (int shareholderIndex = firstShareholderIndex; shareholderIndex <= getLastShareholderIndex(sheet); shareholderIndex++) {
      if (getNumericValueNullSafe(sheet.getRow(shareholderIndex).getCell(eventIndex)) == null) {
        continue;
      }
      ShareholderDto2 shareholderDto2 = this.getShareholderDtoFromName(sheet, shareholders, eventIndex, shareholderIndex);
      result.getStockShareholders().add(shareholderDto2);
    }
  }

  public void updateAddNewOperationParamsForStockShareholdingEvent(Sheet sheet, int eventIndex, List<Shareholder> shareholders,
      AddNewOperationDto result) {
    for (int shareholderIndex = firstShareholderIndex; shareholderIndex <= getLastShareholderIndex(sheet); shareholderIndex++) {
      ShareholderDto2 shareholderDto2 = this.getShareholderDtoFromName(sheet, shareholders, eventIndex, shareholderIndex);
      result.getStockShareholders().add(shareholderDto2);
    }
  }

  public ImportErrorInfo setError(int row, int cell, String colName, String cellValue,
      ImportTempInfo tempInfo) {
    ImportInfo importInfo = new ImportInfo(importTypeEnum, tempInfo.isDynamic(),
        tempInfo.getErrorsList(), row, cell, tempInfo.getUser());
    return ImportErrorInfo.builder().importInfo(importInfo).colName(colName).cellValue(cellValue)
        .build();
  }

  public void generateImportError(Sheet sheet, Integer row, int cell, String colName,
      String cellValue,
      ImportTempInfo tempInfo, ImportErrorType errorType)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    if (row != null) {
      ImportErrorInfo errorInfo = this.setError(row, cell, colName, cellValue, tempInfo);
      errorInfo.setErrorType(errorType);
      errorHandler.handleError(errorInfo);
    }
  }

  public Cell getCellByIndexAndName(Sheet sheet, int eventIndex, String name) {
    for (int i = 0; i < firstShareholderIndex - 1; i++) {
      Cell cell = sheet.getRow(i).getCell(0);
      if (cell != null && getStringValueNullSafe(cell).equals(name)) {
        return sheet.getRow(i).getCell(eventIndex);
      }
    }
    return null;
  }

  public ShareholderDto2 getShareholderDtoFromCell(List<Shareholder> shareholders, Cell cell) {
    ShareholderDto2 result = new ShareholderDto2();
    for (Shareholder shareholder : shareholders) {
      if (Objects.equals(shareholder.getShareholderDetails().getName(),
          getStringValueNullSafe(cell))) {
        result.setId(shareholder.getId());
        result.setShareholderInfo(
            africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(shareholder.getShareholderDetails()));
        return result;
      }
    }
    return null;
  }

  public ShareholderDto2 getShareholderDtoFromName(Sheet sheet, List<Shareholder> shareholders,
      int eventIndex, int shareholderIndex) {
    ShareholderDto2 result = new ShareholderDto2();
    for (Shareholder shareholder : shareholders) {
      if (Objects.equals(shareholder.getShareholderDetails().getName(),
          getStringValueNullSafe(sheet.getRow(shareholderIndex).getCell(0)))) {
        result.setId(shareholder.getId());
        result.setShareholderInfo(
            africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(shareholder.getShareholderDetails()));
      }
    }
    Double sharesCount = getNumericValueNullSafe(
        sheet.getRow(shareholderIndex).getCell(eventIndex));
    result.setSharesCount(sharesCount);
    return result;
  }

  public int getLastShareholderIndex(Sheet sheet) {
    int result = firstShareholderIndex;
    while (result <= sheet.getLastRowNum()) {
      Cell cell = sheet.getRow(result).getCell(0);
      if (!ImportUtils.getCellValue(cell).isEmpty() && result < sheet.getLastRowNum()) {
        result++;
      } else if (ImportUtils.getCellValue(cell).isEmpty()) {
        result--;
        break;
      } else {
        break;
      }
    }
    return result;
  }

  public ShareholdingEventTypeEnum eventTypeToEnum(String stringCellValue) {
    switch (stringCellValue) {
      case "Existing structure":
        return ShareholdingEventTypeEnum.STOCK;
      case "Shares transfer":
        return ShareholdingEventTypeEnum.TRANSFER;
      case "Shares split":
        return ShareholdingEventTypeEnum.SPLIT;
      case "Capital decrease":
        return ShareholdingEventTypeEnum.CASHOUT;
      case "Capital Increase - Conversion":
        return ShareholdingEventTypeEnum.CONVERSION;
      case "Capital Increase - New Money":
        return ShareholdingEventTypeEnum.INCREASE;
      case "Capital Increase - Reserves":
        return ShareholdingEventTypeEnum.INCORPORATION;
      default:
        return null;
    }
  }

  public String eventTypeEnumToString(ShareholdingEventTypeEnum eventTypeEnum) {
    switch (eventTypeEnum) {
      case STOCK:
        return "Existing structure";
      case TRANSFER:
        return "Shares transfer";
      case SPLIT:
        return "Shares split";
      case CASHOUT:
        return "Capital decrease";
      case CONVERSION:
        return "Capital Increase - Conversion";
      case INCREASE:
        return "Capital Increase - New Money";
      case INCORPORATION:
        return "Capital Increase - Reserves";
      default:
        return null;
    }
  }

  public Double getNumericValueNullSafe(Cell cell) {
    if (cell == null) {
      return null;
    }
    return cell.getNumericCellValue();
  }

  public String getStringValueNullSafe(Cell cell) {
    if (cell == null) {
      return null;
    }
    return cell.getStringCellValue();
  }
}
