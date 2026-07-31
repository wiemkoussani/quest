package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.CellTypeEnum;
import com.africinvest.erp.dto.importExcel.ImportErrorType;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.notice.noticeFromFile.DrawDistDto;
import com.africinvest.erp.dto.importExcel.notice.noticeFromFile.NoticeFileInfoDto;
import com.africinvest.erp.dto.importExcel.notice.noticeFromFile.NoticeMainInfoDto;
import com.africinvest.erp.dto.importExcel.notice.noticeFromFile.SubtypeDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.notice.*;
import com.africinvest.erp.enumerations.InvestorCashflowTypeEnum;
import com.africinvest.erp.enumerations.NoticeSubTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.repository.parameter.InvestorCashflowTypeRepository;
import com.africinvest.erp.service.Investor.IInvestorNoticeService;
import com.africinvest.erp.service.exportExcelCSV.INoticeTemplateExportService;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.ImportNotificationUtilService;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.TemplateExportHeaderUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.ss.util.DateFormatConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NoticeTemplateExportServiceImpl implements INoticeTemplateExportService {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.NOTICE;
  private static final int BASE_PARAM_ROW_COUNT = 16;
  private static final int BASE_PARAM_ROW_COUNT_2 = 29;
  public static final int DEFAULT_COLUMN_WIDTH = 5000;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final FundRepository fundRepository;
  private final DataValidationServiceImpl dataValidationService;
  private final IInvestorNoticeService investorNoticeService;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final ImportNotificationUtilService notificationUtil;
  private final FundShareholdingRepository fundShareholdingRepository;
  private final InvestorCashflowTypeRepository investorCashflowTypeRepository;
  private final DocumentMapper documentMapper;
  private final DocumentRepository documentRepository;
  @Value("${application.temporaryFileImport}")
  private String exportPath;

  public DocumentDto exportNoticeTemplate(NoticeImportTemplateDto configDto, AIUser user)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Fund fund = fundRepository.findById(configDto.getFundId()).orElse(null);
    if (fund == null) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.FUNDNOTFOUND, user);
      return null;
    } else {
      List<NoticeInvestorDto> noticeInvestorDto = investorNoticeService.getNoticeInvestorsByFundId(
          new NoticePDFInfoDto(), fund.getId());
      String type = (String) ImportUtils.getImportInfo(importTypeEnum,
          ImportInfoEnum.TEMPLATE_TYPE);
      assert type != null;
      Workbook workbook = templateGenerationService.createWorkbook(type);
      this.createTemplateParamSheet(workbook, noticeInvestorDto);
      for (NoticeImportConfigurationDto noticeConfiguration : configDto.getNoticeConfigurations()) {
        this.createTemplateSheet(workbook, noticeConfiguration.getName(), fund.getShortName(),
            noticeInvestorDto, null);
      }
      return templateGenerationService.exportTemplate(
          (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_NAME), type,
          workbook);
    }
  }

  public DocumentDto generateNoticeTemplateFromFile(Long fundId,
      List<NoticeFileInfoDto> noticeFileInfoList, AIUser user)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<NoticeInvestorDto> noticeInvestorDto = investorNoticeService.getNoticeInvestorsByFundId(
        new NoticePDFInfoDto(), fundId);
    String type = (String) ImportUtils.getImportInfo(importTypeEnum,
        ImportInfoEnum.TEMPLATE_TYPE);
    assert type != null;
    Workbook workbook = templateGenerationService.createWorkbook(type);
    this.createTemplateParamSheet(workbook, noticeInvestorDto);
    if (noticeFileInfoList.isEmpty()) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.NOTICESNOTFOUND, user);
      fundRepository.findById(fundId)
          .ifPresent(fund -> this.createTemplateSheet(workbook, "Notice", fund.getShortName(),
              noticeInvestorDto, null));
    } else {
      for (NoticeFileInfoDto noticeFileInfo : noticeFileInfoList) {
        NoticeMainInfoDto mainInfo = noticeFileInfo.getMainInfo();
        this.createTemplateSheet(workbook, mainInfo.getSubject(), mainInfo.getFundName(),
            noticeInvestorDto, noticeFileInfo);
      }
    }
    return templateGenerationService.exportTemplate(
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_NAME), type,
        workbook);
  }

  private void createTemplateParamSheet(Workbook workbook,
      List<NoticeInvestorDto> noticeInvestors) {
    Map<String, List<String>> params = dataValidationService.generateNoticeParamsMapByType();
    Sheet sheet = templateGenerationService.createParamSheet(workbook, "ParamSheet");
    templateGenerationService.addParameters(workbook, sheet, params);
    this.createInvestorsTable(sheet, noticeInvestors, params.size());
  }

  private void createInvestorsTable(Sheet sheet, List<NoticeInvestorDto> noticeInvestors,
      int params) {
    Row firstRow = sheet.getRow(0);
    firstRow.createCell(params).setCellValue("Investors");
    firstRow.createCell(params + 1).setCellValue("Total");
    firstRow.createCell(params + 2).setCellValue("Percentage");
    for (int i = 0; i < noticeInvestors.size(); i++) {
      NoticeInvestorDto shareholding = noticeInvestors.get(i);
      Row row = sheet.getRow(i + 1);
      row.createCell(params).setCellValue(shareholding.getInvestor().getName());
      row.createCell(params + 1).setCellValue(shareholding.getStats().getTotalCommitment());
      row.createCell(params + 2).setCellValue(shareholding.getStats().getTotalCommitmentPortion());
    }
  }

  private void createTemplateSheet(Workbook workbook, String noticeName, String fundName,
      List<NoticeInvestorDto> noticeInvestors, NoticeFileInfoDto noticeInfo) {
    Sheet sheet = workbook.createSheet(noticeName.replaceAll("[^a-zA-Z0-9]", ""));
    templateGenerationService.setColumnsWidth(sheet, DEFAULT_COLUMN_WIDTH);
    CellStyle borderStyle = templateGenerationService.createBorderCellStyle(workbook);
    CellStyle borderCentredStyle = templateGenerationService.createCenterBorderCellStyle(workbook);
    CellStyle mergedStyle = templateGenerationService.createCenterBorderCellStyle(workbook);
    CellStyle dateStyle = templateGenerationService.createDateCellStyle(workbook);
    CellStyle sepNumberStyle = templateGenerationService.createSepBorderNumericStyle(workbook);
    CellStyle[] styles = new CellStyle[]{borderStyle, borderCentredStyle, mergedStyle, dateStyle,
        sepNumberStyle};
    int row = 0;
    this.createRows(sheet, noticeInvestors.size());
    int infoRows = this.createInfoTable(workbook, sheet, fundName, noticeInfo, styles, row);
    this.createNoticeTable(workbook, sheet, noticeInvestors, noticeInfo, styles, infoRows);
  }

  private int createInfoTable(Workbook workbook, Sheet sheet, String fundName,
      NoticeFileInfoDto noticeInfo, CellStyle[] styles, int row) {
    NoticeMainInfoDto mainInfo =
        noticeInfo == null ? new NoticeMainInfoDto() : noticeInfo.getMainInfo();
    templateGenerationService.addBorderMergedRegion(sheet, 0, 0, 0, 1);
    this.createCell(workbook, sheet, row, 0, "Notice Info", CellTypeEnum.STRING, styles[1], true);
    row++;
    this.createCell(workbook, sheet, row, 0, "Fund", CellTypeEnum.STRING, styles[1], true);
    this.createCell(workbook, sheet, row, 1, fundName, CellTypeEnum.STRING, styles[1], false);
    row++;
    this.createCell(workbook, sheet, row, 0, "Subject (*)", CellTypeEnum.STRING, styles[1], true);
    this.createCell(workbook, sheet, row, 1, mainInfo.getSubject(), CellTypeEnum.STRING, styles[1],
        false);
    row++;
    this.createCell(workbook, sheet, row, 0, "Issue Date (*)", CellTypeEnum.STRING, styles[1],
        true);
    this.createCell(workbook, sheet, row, 1, mainInfo.getDueDate(), CellTypeEnum.DATE, styles[1],
        false);
    row++;
    this.createCell(workbook, sheet, row, 0, "Due Date (*)", CellTypeEnum.STRING, styles[1], true);
    this.createCell(workbook, sheet, row, 1, mainInfo.getIssueDate(), CellTypeEnum.DATE, styles[1],
        false);
    row++;
    this.createCell(workbook, sheet, row, 0, "Purpose", CellTypeEnum.STRING, styles[1], true);
    this.createCell(workbook, sheet, row, 1, mainInfo.getPurpose(), CellTypeEnum.STRING, styles[1],
        false);
    row++;
    return row;
  }

  private int createNoticeTable(Workbook workbook, Sheet sheet, List<NoticeInvestorDto> investors,
      NoticeFileInfoDto noticeInfo, CellStyle[] styles, int infoRows) {
    int row = infoRows + 1;
    int dDRows = this.createDrawDistCells(workbook, sheet, noticeInfo, styles, row);
    int portionRows = this.createSubTypesCells(workbook, sheet, noticeInfo, styles, dDRows);
    this.createInvestorCells(workbook, sheet, investors, noticeInfo, styles, portionRows);
    return row;
  }

  private int createDrawDistCells(Workbook workbook, Sheet sheet, NoticeFileInfoDto noticeInfo,
      CellStyle[] styles, int row) {
    DrawDistDto drawdown = noticeInfo == null ? new DrawDistDto() : noticeInfo.getDrawdown();
    DrawDistDto distribution =
        noticeInfo == null ? new DrawDistDto() : noticeInfo.getDistribution();
    DataValidationHelper dvHelper = sheet.getDataValidationHelper();
    templateGenerationService.addBorderMergedRegion(sheet, row, row, 0, 2);
    this.createCell(workbook, sheet, row, 0, "Drawdowns/Distributions", CellTypeEnum.STRING,
        styles[1], true);
    templateGenerationService.addBorderMergedRegion(sheet, row + 1, row + 2, 0, 2);
    this.createCell(workbook, sheet, row, 3, "Type (*)", CellTypeEnum.STRING, styles[0], true);
    for (int i = 4; i < sheet.getRow(row).getLastCellNum(); i++) {
      String cellValue = this.getDrawDownInfo(drawdown, distribution, i - 4, "type");
      this.createCell(workbook, sheet, row, i, cellValue, CellTypeEnum.STRING, styles[1], false);
      templateGenerationService.setAddressList(sheet, dvHelper, "DrawDist", row, row,i);
    }
    row++;
    this.createCell(workbook, sheet, row, 3, "Label", CellTypeEnum.STRING, styles[0], true);
    for (int i = 4; i < sheet.getRow(row).getLastCellNum(); i++) {
      String cellValue = this.getDrawDownInfo(drawdown, distribution, i - 4, "label");
      this.createCell(workbook, sheet, row, i, cellValue, CellTypeEnum.STRING, styles[1], false);
    }
    row++;
    this.createCell(workbook, sheet, row, 3, "N° of SubTypes (*)", CellTypeEnum.STRING, styles[0],
        true);
    for (int i = 4; i < sheet.getRow(row).getLastCellNum(); i++) {
      String cellValue = this.getDrawDownInfo(drawdown, distribution, i - 4, "number");
      this.createCell(workbook, sheet, row, i, cellValue, CellTypeEnum.NUMBER, styles[1], false);
      templateGenerationService.setAddressList(sheet, dvHelper, "numbers", row,row,i);
    }
    row++;
    return row;
  }

  private String getDrawDownInfo(DrawDistDto drawdown, DrawDistDto distribution, int i,
      String type) {
    if (drawdown.getSubtypesList() != null && !drawdown.getSubtypesList().isEmpty()
        && i == drawdown.getColumn()) {
      if (Objects.equals(type, "type") || Objects.equals(type, "label")) {
        return "Drawdown";
      } else if (Objects.equals(type, "number")) {
        return String.valueOf(drawdown.getSubtypesList().size());
      } else {
        return null;
      }
    } else if (distribution.getSubtypesList() != null && !distribution.getSubtypesList().isEmpty()
        && i == distribution.getColumn()) {
      if (Objects.equals(type, "type") || Objects.equals(type, "label")) {
        return "Distribution";
      } else if (Objects.equals(type, "number")) {
        return String.valueOf(distribution.getSubtypesList().size());
      } else {
        return null;
      }
    } else {
      return null;
    }
  }

  private int createSubTypesCells(Workbook workbook, Sheet sheet, NoticeFileInfoDto noticeInfo,
      CellStyle[] styles, int row) {
    List<SubtypeDto> subTypes = this.getSubTypes(noticeInfo);
    DataValidationHelper dvHelper = sheet.getDataValidationHelper();
    templateGenerationService.addBorderMergedRegion(sheet, row, row, 0, 2);
    this.createCell(workbook, sheet, row, 0, "SubTypes", CellTypeEnum.STRING, styles[1], true);
    templateGenerationService.addBorderMergedRegion(sheet, row + 1, row + 4, 0, 2);
    this.createCell(workbook, sheet, row, 3, "Type (*)", CellTypeEnum.STRING, styles[0], true);
    for (int i = 4; i < sheet.getRow(row).getLastCellNum(); i++) {
      String cellValue = this.getSubTypeInfo(subTypes, i - 4, "type");
      this.createCell(workbook, sheet, row, i, cellValue, CellTypeEnum.STRING, styles[1], false);
      templateGenerationService.setAddressList(sheet, dvHelper, "portionType", row, row,i);
    }
    row++;
    this.createCell(workbook, sheet, row, 3, "Label", CellTypeEnum.STRING, styles[0], true);
    for (int i = 4; i < sheet.getRow(row).getLastCellNum(); i++) {
      String cellValue = this.getSubTypeInfo(subTypes, i - 4, "label");
      this.createCell(workbook, sheet, row, i, cellValue, CellTypeEnum.STRING, styles[1], false);
    }
    row++;
    this.createCell(workbook, sheet, row, 3, "Amount", CellTypeEnum.STRING, styles[0], true);
    for (int i = 4; i < sheet.getRow(row).getLastCellNum(); i++) {
      this.createCell(workbook, sheet, row, i, null, CellTypeEnum.NEGNUMBER, styles[4], false);
    }
    row++;
    this.createCell(workbook, sheet, row, 3, "Company", CellTypeEnum.STRING, styles[0], true);
    for (int i = 4; i < sheet.getRow(row).getLastCellNum(); i++) {
      String cellValue = this.getSubTypeInfo(subTypes, i - 4, "company");
      this.createCell(workbook, sheet, row, i, cellValue, CellTypeEnum.STRING, styles[1], false);
      templateGenerationService.setAddressList(sheet, dvHelper, "company", row,row,i);
    }
    row++;
    this.createCell(workbook, sheet, row, 3, "Allocation Type", CellTypeEnum.STRING, styles[0],
        true);
    for (int i = 4; i < sheet.getRow(row).getLastCellNum(); i++) {
      String cellValue = this.getSubTypeInfo(subTypes, i - 4, "allocationType");
      this.createCell(workbook, sheet, row, i, cellValue, CellTypeEnum.STRING, styles[1], false);
      templateGenerationService.setAddressList(sheet, dvHelper, "allocation", row, row,i);
    }
    row++;
    return row;
  }

  private List<SubtypeDto> getSubTypes(NoticeFileInfoDto noticeInfo) {
    if (noticeInfo != null) {
      List<SubtypeDto> drawSubtypes = noticeInfo.getDrawdown().getSubtypesList();
      List<SubtypeDto> distSubtypes = noticeInfo.getDistribution().getSubtypesList();
      return Stream.concat(drawSubtypes.stream(), distSubtypes.stream()).toList();
    } else {
      return Collections.emptyList();
    }
  }

  private String getSubTypeInfo(List<SubtypeDto> subTypes, int i, String type) {
    if (subTypes != null && !subTypes.isEmpty()) {
      for (SubtypeDto subtype : subTypes) {
        if (i == subtype.getColumn()) {
          if (Objects.equals(type, "type")) {
            return subtype.getType();
          } else if (Objects.equals(type, "company")) {
            return subtype.getCompany();
          } else if (Objects.equals(type, "label")) {
            return subtype.getLabel();
          } else if (Objects.equals(type, "allocationType")) {
            return subtype.getAllocationType();
          } else {
            return null;
          }
        }
      }
    }
    return null;
  }

  private int createInvestorCells(Workbook workbook, Sheet sheet, List<NoticeInvestorDto> investors,
      NoticeFileInfoDto noticeInfo, CellStyle[] styles, int row) {
    List<SubtypeDto> subTypes = this.getSubTypes(noticeInfo);
    int invSize = investors.size();
    templateGenerationService.addBorderMergedRegion(sheet, row, row, 0, 1);
    this.createCell(workbook, sheet, row, 0, "Investors", CellTypeEnum.STRING, styles[1], true);
    this.createCell(workbook, sheet, row, 2, "Total Commitments", CellTypeEnum.STRING, styles[0],
        true);
    this.createCell(workbook, sheet, row, 3, "Commitments %", CellTypeEnum.STRING, styles[0], true);
    templateGenerationService.addBorderMergedRegion(sheet, row, row, 4,
        sheet.getRow(row).getLastCellNum() - 1);
    this.createCell(workbook, sheet, row, 4, null, CellTypeEnum.STRING, styles[0], true);
    row++;
    for (int i = row; i < row + invSize; i++) {
      int j = i - row;
      NoticeInvestorDto investor = investors.get(j);
      String investorName = investor.getInvestor().getName();
      String totalComm = this.formatNumber(investor.getStats().getTotalCommitment());
      String perComm = this.formatNumber(investor.getStats().getTotalCommitmentPortion());
      templateGenerationService.addBorderMergedRegion(sheet, i, i, 0, 1);
      this.createCell(workbook, sheet, i, 0, investorName, CellTypeEnum.STRING, styles[1], false);
      this.createCell(workbook, sheet, i, 2, totalComm, CellTypeEnum.NUMBER, styles[1], false);
      this.createCell(workbook, sheet, i, 3, perComm, CellTypeEnum.NUMBER, styles[1], false);
      for (int k = 4; k < sheet.getRow(i).getLastCellNum(); k++) {
        String cellValue = this.getCommitement(subTypes, k - 4, investorName);
        this.createCell(workbook, sheet, i, k, cellValue, CellTypeEnum.NEGNUMBER, styles[4], false);
      }
    }
    return row;
  }

  private String getCommitement(List<SubtypeDto> subTypes, int i, String investorName) {
    if (subTypes != null && !subTypes.isEmpty()) {
      for (SubtypeDto subtype : subTypes) {
        LinkedHashMap<String, String> subRecords = subtype.getRecords();
        if (i == subtype.getColumn() && subRecords != null && !subRecords.isEmpty()) {
          return subRecords.entrySet().stream()
              .filter(entry -> investorName.equals(entry.getKey()))
              .findFirst().map(Map.Entry::getValue)
              .orElse(null);
        }
      }
    }
    return null;
  }

  private String formatNumber(double number) {
    return "%,.2f".formatted(number).replace(",", " ")
        .replace(".", ",");
  }

  private Cell createCell(Workbook workbook, Sheet sheet, int rowNumber, int cellNumber,
      String cellValue, CellTypeEnum cellType, CellStyle style, boolean grayed) {
    Cell cell = sheet.getRow(rowNumber).getCell(cellNumber);
    if (grayed || cellType.equals(CellTypeEnum.DATE)) {
      CellStyle newStyle = workbook.createCellStyle();
      newStyle.cloneStyleFrom(style);
      if (grayed) {
        newStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        newStyle.setFillForegroundColor(HSSFColor.HSSFColorPredefined.GREY_25_PERCENT.getIndex());
      }
      if (cellType.equals(CellTypeEnum.DATE)) {
        String excelFormatPattern = DateFormatConverter.convert(Locale.FRANCE, DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
        newStyle.setDataFormat(workbook.createDataFormat().getFormat(excelFormatPattern));
      }
      cell.setCellStyle(newStyle);
    } else {
      cell.setCellStyle(style);
    }
    if (cellValue != null) {
      cell.setCellValue(cellValue);
    }
    if (cellType.equals(CellTypeEnum.NUMBER)) {
      DataValidationHelper dvHelper = sheet.getDataValidationHelper();
      templateGenerationService.setNumericCell(sheet, dvHelper, rowNumber,rowNumber, cellNumber);
    } else if (cellType.equals(CellTypeEnum.NEGNUMBER)) {
      if (cellValue != null) {
        double numericValue = Double.parseDouble(
            cellValue.replaceAll("[\s+]", "").replace(",", "."));
        cell.setCellValue(numericValue);
      }
      DataValidationHelper dvHelper = sheet.getDataValidationHelper();
      templateGenerationService.setNegativeNumericCell(sheet, dvHelper, rowNumber,rowNumber, cellNumber);
    }
    return cell;
  }

  private void createRows(Sheet sheet, int investors) {
    for (int i = 0; i < BASE_PARAM_ROW_COUNT + investors; i++) {
      Row row = sheet.createRow(i);
      for (int j = 0; j < 64; j++) {
        row.createCell(j);
      }
    }
  }


  public DocumentDto exportNoticeTemplate(HttpServletRequest request, HttpServletResponse response,
      NoticeImportTemplateDto configDto) throws DocumentNotFoundException {
    Fund fund = fundRepository.findById(configDto.getFundId()).orElse(null);
    List<FundShareholding> fundShareholdings = fundShareholdingRepository.findByFundId(
        fund.getId());
    List<NoticeInvestorDto> noticeInvestorDto = investorNoticeService.getNoticeInvestorsByFundId(
        new NoticePDFInfoDto(), fund.getId());
    List<InvestorDto> investors = noticeInvestorDto.stream()
        .map(noticeInvestor -> noticeInvestor.getInvestor()).collect(Collectors.toList());
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xls";
    HSSFWorkbook wb = new HSSFWorkbook();
    createParamSheet(wb, configDto.getNoticeConfigurations());
    for (NoticeImportConfigurationDto config : configDto.getNoticeConfigurations()) {
      createSheetFromConfig(wb, fund, config, fundShareholdings, investors);
    }
    wb.setSheetHidden(0, true);
    wb.setActiveSheet(1);
    DocumentDto documentDto = null;
    try {
      FileOutputStream fileOut = new FileOutputStream(filePath);
      wb.write(fileOut);
      fileOut.flush();
      fileOut.close();
      Document document = new Document("NoticeTemplate.xls", uniqueName + ".xls", filePath);
      documentDto = documentMapper.documentToDocumentDto(documentRepository.save(document));
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;

  }

  private void createSheetFromConfig(HSSFWorkbook wb, Fund fund,
      NoticeImportConfigurationDto configurationDto,
      List<FundShareholding> fundShareholdings, List<InvestorDto> invetors) {
    HSSFSheet sheet = wb.createSheet(configurationDto.getName());
    sheet.protectSheet("password");// to be tested
    HSSFCell headerCell = null;
    CellStyle style = wb.createCellStyle();
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setLocked(false);
    CellStyle lockedStyle = wb.createCellStyle();
    lockedStyle.setAlignment(HorizontalAlignment.CENTER);
    CellStyle numberStyle = wb.createCellStyle();
    numberStyle.setAlignment(HorizontalAlignment.CENTER);
    numberStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("#,##0.00"));
    numberStyle.setLocked(false);
    List<String> headers = TemplateExportHeaderUtils.getNoticeInfoHeaders();
    createSheetHeader(fund, headers, sheet, lockedStyle, style);
    sheet.setColumnWidth(0, DEFAULT_COLUMN_WIDTH);
    sheet.setColumnWidth(1, DEFAULT_COLUMN_WIDTH);
    int baseTableIndex = headers.size() + 2;
    sheet.addMergedRegion(new CellRangeAddress(baseTableIndex, baseTableIndex, 0, 1));
    sheet.addMergedRegion(new CellRangeAddress(baseTableIndex + 1, baseTableIndex + 4, 0, 1));
    sheet.addMergedRegion(new CellRangeAddress(baseTableIndex, baseTableIndex, 2, 3)); //, 2
    int baseColMergeIndex = 3;
    int totalMergedColumnCount = 0;
    for (NoticeImportBlocDto bloc : configurationDto.getBlocs()) {
      sheet.addMergedRegion(
          new CellRangeAddress(baseTableIndex, baseTableIndex, baseColMergeIndex + 1,
              baseColMergeIndex + bloc.getNbOfSubTypes() + 1));//0, -1
      baseColMergeIndex += bloc.getNbOfSubTypes();
      totalMergedColumnCount += bloc.getNbOfSubTypes();
    }
    HSSFRow HeaderRow = createTableHeader(configurationDto, sheet, baseTableIndex, lockedStyle, style);
    sheet.setColumnWidth(2, DEFAULT_COLUMN_WIDTH);
    DataValidation validation = null;
    baseColMergeIndex = 3;

    addValidationToSheet(configurationDto, sheet, baseColMergeIndex, totalMergedColumnCount);
    baseColMergeIndex = 3;
    for (int i = baseColMergeIndex; i < baseColMergeIndex + totalMergedColumnCount; i++) {
      headerCell = HeaderRow.createCell(i);
      headerCell.setCellStyle(style);
      sheet.setColumnWidth(i, DEFAULT_COLUMN_WIDTH);
    }
    int index;
    baseColMergeIndex = 3;
    for (int k = baseTableIndex + 1; k < baseTableIndex + 5; k++) {
      HeaderRow = sheet.getRow(k);
      for (int i = baseColMergeIndex; i < baseColMergeIndex + totalMergedColumnCount; i++) {
        headerCell = HeaderRow.createCell(i);
        if (k != baseTableIndex + 3) {
          headerCell.setCellStyle(style);
        }
        if (k == baseTableIndex + 3) {
          headerCell.setCellStyle(numberStyle);
        }
      }
    }
    for (InvestorDto investor : invetors) {
      index = baseTableIndex + 5 + invetors.indexOf(investor);
      sheet.addMergedRegion(new CellRangeAddress(index, index, 0, 1));
      HeaderRow = sheet.createRow(index);
      headerCell = HeaderRow.createCell(0);
      headerCell.setCellValue(investor.getInvestorEntity().getName());
      headerCell.setCellStyle(lockedStyle);
      for (int i = baseColMergeIndex; i < baseColMergeIndex + totalMergedColumnCount; i++) {
        headerCell = HeaderRow.createCell(i);
        headerCell.setCellStyle(numberStyle);
      }
    }

  }

  public void addValidationToSheet(NoticeImportConfigurationDto configurationDto, HSSFSheet sheet, int baseColMergeIndex,
      int totalMergedColumnCount) {
    DataValidation validation;
    int previousBlocSize = 0;
    for (NoticeImportBlocDto bloc : configurationDto.getBlocs()) {
      DataValidationHelper dvHelper = sheet.getDataValidationHelper();
      DataValidationConstraint dvConstraint = dvHelper.createFormulaListConstraint("companies");
      CellRangeAddressList addressList = new CellRangeAddressList(10, 10, 3,
          baseColMergeIndex + totalMergedColumnCount - 1);
      validation = dvHelper.createValidation(dvConstraint, addressList);
      validation.setShowErrorBox(true);
      validation.createErrorBox("Invalid Data", "Please provide valid data from the list.");
      sheet.addValidationData(validation);

      dvConstraint = dvHelper.createFormulaListConstraint(
          bloc.getType().equals(NoticeSubTypeEnum.DRAWDOWN) ? "drawdownTypes"
              : "distributionTypes");
      addressList = new CellRangeAddressList(8, 8, baseColMergeIndex + previousBlocSize,
          baseColMergeIndex + previousBlocSize + bloc.getNbOfSubTypes() - 1);
      validation = dvHelper.createValidation(dvConstraint, addressList);
      validation.setShowErrorBox(true);
      validation.createErrorBox("Invalid Data", "Please provide valid data from the list.");
      sheet.addValidationData(validation);
      /*
       * validation =
       * dataValidationService.generateExcelNoticeValidationByField("Company",
       * sheet.getRow(10), baseColMergeIndex + totalMergedColumnCount);
       * sheet.addValidationData(validation);
       */
      previousBlocSize += bloc.getNbOfSubTypes();
    }
  }

  public HSSFRow createTableHeader(NoticeImportConfigurationDto configurationDto, HSSFSheet sheet, int baseTableIndex,
      CellStyle lockedStyle,
      CellStyle style) {
    int baseColMergeIndex;
    HSSFCell headerCell;
    HSSFRow HeaderRow = sheet.createRow(baseTableIndex);
    headerCell = HeaderRow.createCell(0);
    headerCell.setCellValue("Investors");
    headerCell.setCellStyle(lockedStyle);
    baseColMergeIndex = 3;
    for (NoticeImportBlocDto bloc : configurationDto.getBlocs()) {
      headerCell = HeaderRow.createCell(baseColMergeIndex);
      headerCell.setCellStyle(style);
      headerCell.setCellValue(
          bloc.getType().toString().charAt(0) + bloc.getType().toString().substring(1)
              .toLowerCase());
      sheet.setColumnWidth(baseColMergeIndex, DEFAULT_COLUMN_WIDTH);
      baseColMergeIndex += bloc.getNbOfSubTypes();
    }
    HeaderRow = sheet.createRow(baseTableIndex + 1);
    headerCell = HeaderRow.createCell(2);
    headerCell.setCellValue("Label (*)");
    headerCell.setCellStyle(style);
    HeaderRow = sheet.createRow(baseTableIndex + 2);
    headerCell = HeaderRow.createCell(2);
    headerCell.setCellValue("Type (*)");
    headerCell.setCellStyle(style);
    HeaderRow = sheet.createRow(baseTableIndex + 3);
    headerCell = HeaderRow.createCell(2);
    headerCell.setCellValue("Amount");
    headerCell.setCellStyle(style);
    HeaderRow = sheet.createRow(baseTableIndex + 4);
    headerCell = HeaderRow.createCell(2);
    headerCell.setCellValue("Company");
    headerCell.setCellStyle(style);
    return HeaderRow;
  }

  public void createSheetHeader(Fund fund, List<String> headers, HSSFSheet sheet, CellStyle lockedStyle, CellStyle style) {
    HSSFCell headerCell;
    for (String header : headers) {
      HSSFRow headersRow = sheet.createRow(headers.indexOf(header));
      headerCell = headersRow.createCell(0);
      headerCell.setCellValue(header);
      headerCell.setCellStyle(lockedStyle);
      headerCell = headersRow.createCell(1);
      headerCell.setCellStyle((headers.indexOf(header) == 0) ? lockedStyle : style);
      if (headers.indexOf(header) == 0) {
        headerCell.setCellValue(fund.getShortName());
      }
    }
  }

  private void createParamSheet(HSSFWorkbook workbook,
      List<NoticeImportConfigurationDto> configurationDto) {
    HSSFSheet sheet = workbook.createSheet("ParamSheet");
    HSSFRow row = sheet.createRow(BASE_PARAM_ROW_COUNT_2);
    int baseColumnCount = createParamSheetHeader(configurationDto, row, sheet);
    // HSSFRow row;
    Name namedRange;
    String colLetter;
    String reference;

    int c = baseColumnCount;
    int r = 70;
    for (String key : dataValidationService.generateCompanyNames()) {
      row = sheet.getRow(r);
      if (row == null) {
        row = sheet.createRow(r);
      }
      r++;
      row.createCell(c).setCellValue(key);
    }
    colLetter = CellReference.convertNumToColString(c);
    namedRange = workbook.createName();
    namedRange.setNameName("companies");
    reference = "ParamSheet!$" + colLetter + "$71:$" + colLetter + "$" + r;
    namedRange.setRefersToFormula(reference);

    r = 0;
    for (String key : investorCashflowTypeRepository
        .findNoticeCodesByActiveTrueAndCashflowType(InvestorCashflowTypeEnum.CAPITAL_CALL)) {
      row = sheet.getRow(r);
      if (row == null) {
        row = sheet.createRow(r);
      }
      r++;
      row.createCell(c).setCellValue(key);
    }
    colLetter = CellReference.convertNumToColString(c);
    namedRange = workbook.createName();
    namedRange.setNameName("drawdownTypes");
    reference = "ParamSheet!$" + colLetter + "$1:$" + colLetter + "$" + r;
    namedRange.setRefersToFormula(reference);
    c++;

    r = 0;
    for (String key : investorCashflowTypeRepository
        .findNoticeCodesByActiveTrueAndCashflowType(InvestorCashflowTypeEnum.DISTRIBUTION)) {
      row = sheet.getRow(r);
      if (row == null) {
        row = sheet.createRow(r);
      }
      r++;
      row.createCell(c).setCellValue(key);
    }
    colLetter = CellReference.convertNumToColString(c);
    namedRange = workbook.createName();
    namedRange.setNameName("distributionTypes");
    reference = "ParamSheet!$" + colLetter + "$1:$" + colLetter + "$" + r;
    namedRange.setRefersToFormula(reference);
    c++;
  }

  public int createParamSheetHeader(List<NoticeImportConfigurationDto> configurationDto, HSSFRow row, HSSFSheet sheet) {
    HSSFCell headerCell = null;
    headerCell = row.createCell(0);
    headerCell.setCellValue("Notice");
    headerCell = row.createCell(1);
    headerCell.setCellValue("nbOfBlocs");
    int baseRowCount = BASE_PARAM_ROW_COUNT_2 + 1;
    for (NoticeImportConfigurationDto config : configurationDto) {
      row = sheet.createRow(baseRowCount + configurationDto.indexOf(config));
      headerCell = row.createCell(0);
      headerCell.setCellValue(config.getName());
      headerCell = row.createCell(1);
      headerCell.setCellValue(config.getBlocs().size());
    }
    baseRowCount = configurationDto.size() + BASE_PARAM_ROW_COUNT_2 + 3;
    int baseColumnCount = 0;
    for (NoticeImportConfigurationDto config : configurationDto) {
      for (NoticeImportBlocDto bloc : config.getBlocs()) {
        row = sheet.getRow(baseRowCount + config.getBlocs().indexOf(bloc));
        if (row == null) {
          row = sheet.createRow(baseRowCount + config.getBlocs().indexOf(bloc));
        }
        headerCell = row.createCell(baseColumnCount);
        headerCell.setCellValue(bloc.getType().toString());
        headerCell = row.createCell(baseColumnCount + 1);
        headerCell.setCellValue(bloc.getNbOfSubTypes());
      }
      baseRowCount = configurationDto.size() + BASE_PARAM_ROW_COUNT_2 + 3;
      baseColumnCount += 3;
    }
    return baseColumnCount;
  }

}