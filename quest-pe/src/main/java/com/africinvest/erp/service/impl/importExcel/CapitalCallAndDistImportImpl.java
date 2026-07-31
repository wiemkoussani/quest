package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.CapitalCallAndDistMapper;
import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.*;
import com.africinvest.erp.dto.importExcel.capitalCallAndDist.ExtractedCapitalCallAndDistDto;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.fund.CapitalCallAndDistRepository;
import com.africinvest.erp.service.Fund.ICapitalCallAndDistService;
import com.africinvest.erp.service.importExcel.ICapitalCallAndDistImport;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.utils.DateUtileService;
import com.africinvest.utils.ImportNotificationUtilService;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.TemplateExportHeaderUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

;

@Service
@RequiredArgsConstructor
public class CapitalCallAndDistImportImpl implements ICapitalCallAndDistImport {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.CAPITALCALL;
  public static final Integer MAX_ROWS = (Integer) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.MAX_ROWS);
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final Integer headerRow = (Integer) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.TEMPLATE_HEADERS_ROW);
  private final CapitalCallAndDistRepository capitalCallAndDistRepository;
  private final DateUtileService dateUtileService;
  private final CapitalCallAndDistImportParameters callAndDistImportParameters;
  private final ImportNotificationUtilService notificationUtil;
  private final IImportService importService;
  private final ICapitalCallAndDistService capitalCallService;
  private final ImportParameters importParameters;
  private final CapitalCallAndDistMapper capitalCallAndDistMapper;
  private final AccessRightsImportParameters accessRightsImportParameters;
  @Value("${application.temporaryFileImport}")
  private String importPath;

  @Override
  @Transactional
  public void importCapitalCallAndDist(File file, AIUser user) throws IOException {
    try {
      LinkedHashMap<CapitalCallAndDist, ImportInfoDto> generatedCapitalCallAndDist = sheetToCapitalCallAndDist(
          new FileInputStream(file), user, false);
      List<CapitalCallAndDist> capitalCallToImport = generatedCapitalCallAndDist.keySet().stream()
          .toList();
      if (!capitalCallToImport.isEmpty()) {
        capitalCallAndDistRepository.saveAll(capitalCallToImport);
        this.notificationUtil.sendSuccessNotification(file.getName(), importTypeEnum, user);
      } else {
        notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException | MandatoryFieldException | IOException | IncorrectException |
             BooleanException | AlreadyExistException | InvalidFormatException | AccessRightsException e) {
      logger.error("An error occurred", e);
    }
    Files.deleteIfExists(file.toPath());
  }

  @Override
  @Transactional
  public List<EnabledEntity> saveCapitalCallAndDistDynamic(Long templateId, Long fileId,
      List<ExtractedCapitalCallAndDistDto> capitalCallsInfo, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException {
    Workbook templateWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(templateId));
    Workbook fileWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(fileId));
    Sheet templateSheet = templateWorkbook.getSheetAt(1);
    ArrayList<Integer> deletedRows = new ArrayList<>();
    for (ExtractedCapitalCallAndDistDto info : capitalCallsInfo) {
      capitalCallService.saveCapitalCallAndDist(info.getEntity());
      deletedRows.add(info.getRow());
    }
    ImportUtils.removeRowsAndShift(templateSheet, fileWorkbook, selectedSheets, selectedColumns,
        deletedRows, enabledEntities);
    importService.writeWorkbooks(templateId, fileId, templateWorkbook, fileWorkbook);
    this.notificationUtil.sendImportNotification(capitalCallsInfo.isEmpty(), importTypeEnum, user);
    return enabledEntities;
  }

  @Override
  public List<ExtractedCapitalCallAndDistDto> getCapitalCallAndDistDynamic(Long id, AIUser user) {
    InputStream fileInputStream = importService.getFileInputStream(id);
    List<ExtractedCapitalCallAndDistDto> capitalCallsToImport = new ArrayList<>();
    try {
      LinkedHashMap<CapitalCallAndDist, ImportInfoDto> generated = this.sheetToCapitalCallAndDist(
          fileInputStream, user, true);
      for (Map.Entry<CapitalCallAndDist, ImportInfoDto> entry : generated.entrySet()) {
        ExtractedCapitalCallAndDistDto extractedCapitalCallAndDistDto = new ExtractedCapitalCallAndDistDto(
            capitalCallAndDistMapper.capitalCallAndDistToCapitalCallAndDistDto(entry.getKey()),
            entry.getValue().getRow(), entry.getValue().getErrors());
        capitalCallsToImport.add(extractedCapitalCallAndDistDto);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException | MandatoryFieldException | IOException | BooleanException |
             IncorrectException | AlreadyExistException | InvalidFormatException | AccessRightsException e) {
      logger.error("An error occurred", e);
    }
    return capitalCallsToImport;
  }

  private LinkedHashMap<CapitalCallAndDist, ImportInfoDto> sheetToCapitalCallAndDist(InputStream fileInputStream,
      AIUser user, boolean isDynamic) throws NotUniqueResultException,
      InvalidContentException, ResultNotFoundException, MandatoryFieldException, SecurityException, IOException, IncorrectException, BooleanException, AlreadyExistException, InvalidFormatException, AccessRightsException {
    Workbook workbook = WorkbookFactory.create(fileInputStream);
    Sheet sheet = ImportUtils.getSheet(workbook, (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    fileInputStream.close();
    workbook.close();
    if (sheet == null) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.WRONG_TEMPLATE, user);
      return new LinkedHashMap<>();
    } else {
      return getAllCapitalCallAndDistFromSheet(sheet, user, isDynamic);
    }
  }

  private LinkedHashMap<CapitalCallAndDist, ImportInfoDto> getAllCapitalCallAndDistFromSheet(
      Sheet sheet, AIUser user, boolean isDynamic)
      throws MandatoryFieldException, ResultNotFoundException, NotUniqueResultException, SecurityException, IOException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    int colNumber = sheet.getRow(headerRow).getLastCellNum();
    LinkedHashMap<CapitalCallAndDist, ImportInfoDto> capitalCallAndDists = new LinkedHashMap<>();
    if (ImportUtils.isSheetEmpty(sheet)) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
    } else {
      List<String> requiredHeaders = TemplateExportHeaderUtils.getRequiredHeaders(
          TemplateExportHeaderUtils.getCapitalCallsHeaders());
      for (int i = headerRow + 1; i <= MAX_ROWS + headerRow + 1; i++) {
        if (!ImportUtils.isRowEmpty(sheet.getRow(i))) {
          List<ImportErrorDto> errorsList = new ArrayList<>();
          CapitalCallAndDist capitalCallAndDist = new CapitalCallAndDist();
          for (int j = 0; j < colNumber; j++) {
            ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
            this.setCapitalCallAndDistFromCell(sheet, info, capitalCallAndDist, requiredHeaders);
          }
          ImportInfoDto importInfo = new ImportInfoDto(i, errorsList);
          capitalCallAndDist.setCreationDate(new Date());
          capitalCallAndDists.put(capitalCallAndDist, importInfo);
        }
      }
    }
    return capitalCallAndDists;
  }

  private void setCapitalCallAndDistFromCell(Sheet sheet, ImportInfo importInfo,
      CapitalCallAndDist capitalCallAndDist, List<String> requiredHeaders)
      throws IOException, ResultNotFoundException, NotUniqueResultException, MandatoryFieldException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(importInfo.getRowNum());
    Cell cell = row.getCell(importInfo.getCellNum());
    String cellValue = ImportUtils.getCellValue(cell);
    String colName = sheet.getRow(headerRow).getCell(importInfo.getCellNum()).getStringCellValue()
        .trim().replace(" (*)", "");
    ImportErrorInfo errorInfo = ImportErrorInfo.builder()
        .importInfo(importInfo).colName(colName).cellValue(cellValue)
        .build();
    importParameters.checkRequiredFields(errorInfo, requiredHeaders);
    if (!cellValue.trim().isEmpty()) {
      if (colName.equalsIgnoreCase("Fund Name")) {
        capitalCallAndDist.setFund(accessRightsImportParameters.getFundCapitalCallRelated(errorInfo));
      } else if (colName.equalsIgnoreCase("Investor Name")) {
        capitalCallAndDist.setInvestor(accessRightsImportParameters.getInvestor(errorInfo));
      } else if (colName.equalsIgnoreCase("Type CashFlow")) {
        capitalCallAndDist.setTypeCashflow(
            callAndDistImportParameters.getCashFlowType(errorInfo));
      } else if (colName.equalsIgnoreCase("Date")) {
        Date date = dateUtileService.getDateValueAndHandleError(errorInfo, cell);
        capitalCallAndDist.setDate(date);
      } else if (colName.equalsIgnoreCase("Amount")) {
        Double doubleVal = importParameters.getNumValue(errorInfo,
            ImportUtils.getNumericValue(cell));
        capitalCallAndDist.setAmount(doubleVal == null ? 0 : doubleVal);
      } else if (colName.equalsIgnoreCase("Description")) {
        capitalCallAndDist.setDescription(cellValue);
      }
    }
  }
}
