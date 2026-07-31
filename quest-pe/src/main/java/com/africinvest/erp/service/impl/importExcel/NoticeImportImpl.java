package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.NoticeMapper;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.notice.*;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.*;
import com.africinvest.erp.dto.importExcel.notice.ExtractedNoticeDto;
import com.africinvest.erp.dto.notice.NoticeInvestorDto;
import com.africinvest.erp.dto.notice.NoticePDFInfoDto;
import com.africinvest.erp.dto.notice.NoticeValidationDto;
import com.africinvest.erp.enumerations.InvestorCashflowTypeEnum;
import com.africinvest.erp.enumerations.NoticeSubTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.repository.notice.DrawdownSubTypeRecordRepository;
import com.africinvest.erp.repository.notice.DrawdownSubTypeRepository;
import com.africinvest.erp.service.Investor.IInvestorNoticeService;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.erp.service.importExcel.INoticeImport;
import com.africinvest.erp.service.notice.INoticeService;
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
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NoticeImportImpl implements INoticeImport {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.NOTICE;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final ImportNotificationUtilService notificationUtil;
  private final INoticeService noticeService;
  private final DrawdownSubTypeRepository drawdownSubTypeRepository;
  private final DrawdownSubTypeRecordRepository drawdownSubTypeRecordRepository;
  private final IInvestorNoticeService investorNoticeService;
  private final NoticeMapper noticeMapper;
  private final NoticeImportParameters noticeImportParams;
  private final FundShareholdingRepository fundShareholdingRepository;
  private final IImportService importService;

  @Override
  @Transactional
  public void importNotices(File file, AIUser user) throws IOException {
    try {
      List<Notice> noticesToImport = this.fileToNotices(new FileInputStream(file), user, false).keySet().stream()
          .toList();
      if (!noticesToImport.isEmpty()) {
        for (Notice noticeToImport : noticesToImport) {
          noticeService.saveNotice(noticeMapper.noticeToNoticeDto(noticeToImport));
        }
        this.notificationUtil.sendSuccessNotification(file.getName(), importTypeEnum, user);
      } else {
        notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException | MandatoryFieldException | IOException | BooleanException |
             IncorrectException | AlreadyExistException | AccessRightsException e) {
      logger.error("An error occurred", e);
    } catch (InvalidFormatException e) {
      throw new RuntimeException(e);
    }
    Files.deleteIfExists(file.toPath());
  }

  @Override
  public List<ExtractedNoticeDto> getNoticesDynamic(Long id, AIUser user) {
    InputStream fileInputStream = importService.getFileInputStream(id);
    LinkedHashMap<Notice, ImportInfoDto> generatedNotices;
    List<ExtractedNoticeDto> noticesToImport = new ArrayList<>();
    try {
      generatedNotices = this.fileToNotices(fileInputStream, user, true);
      for (Map.Entry<Notice, ImportInfoDto> entry : generatedNotices.entrySet()) {
        ExtractedNoticeDto extractedNotice = new ExtractedNoticeDto(
            noticeMapper.noticeToNoticeDto(entry.getKey()), entry.getValue().getSheetName(),
            entry.getValue().getErrors());
        noticesToImport.add(extractedNotice);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException | MandatoryFieldException | IOException | BooleanException |
             IncorrectException | AlreadyExistException | InvalidFormatException | AccessRightsException e) {
      logger.error("An error occurred", e);
    }
    return noticesToImport;
  }

  @Override
  public List<EnabledEntity> saveNoticesDynamic(Long templateId, Long fileId,
      List<ExtractedNoticeDto> entities, List<EnabledEntity> enabledEntities, AIUser user)
      throws IOException, InvalidFormatException, FundNotFoundException {
    Workbook templateWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(templateId));
    for (ExtractedNoticeDto noticeInfo : entities) {
      noticeService.saveNotice(noticeInfo.getEntity());
    }
    for (EnabledEntity enabledEntity : enabledEntities) {
      Sheet sheet = templateWorkbook.getSheet(enabledEntity.getSheetName());
      if (sheet != null) {
        templateWorkbook.removeSheetAt(templateWorkbook.getSheetIndex(sheet));
      }
    }
    importService.writeWorkbook(templateId, templateWorkbook);
    return enabledEntities;
  }

  public LinkedHashMap<Notice, ImportInfoDto> fileToNotices(InputStream fileInputStream, AIUser user,
      boolean isDynamic)
      throws IOException, InvalidFormatException, InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    LinkedHashMap<Notice, ImportInfoDto> notices = new LinkedHashMap<>();
    Workbook workbook = WorkbookFactory.create(fileInputStream);
    Set<Date> dueDates = new HashSet<>();
    for (int i = 1; i < workbook.getNumberOfSheets(); i++) {
      Sheet sheet = workbook.getSheetAt(i);
      if (sheet != null) {
        String sheetName = sheet.getSheetName();
        String noticeName = sheetName + ": ";
        Entry<Notice, List<ImportErrorDto>> noticeInfo = this.getNoticeFromSheet(sheet, user,
            noticeName, dueDates, isDynamic);
        ImportInfoDto importInfoDto = new ImportInfoDto(sheetName, noticeInfo.getValue());
        notices.put(noticeInfo.getKey(), importInfoDto);
      }
    }
    fileInputStream.close();
    workbook.close();
    return notices;
  }

  private Entry<Notice, List<ImportErrorDto>> getNoticeFromSheet(Sheet sheet, AIUser user,
      String noticeName, Set<Date> dueDates, boolean isDynamic)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Notice notice = new Notice();
    if (ImportUtils.isSheetEmpty(sheet)) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
    } else {
      List<ImportErrorDto> errorsList = new ArrayList<>();
      ImportTempInfo tempInfo = new ImportTempInfo(noticeName, isDynamic, errorsList, user);
      Fund fund = noticeImportParams.getFund(sheet, 1, 1, noticeName + "Fund", tempInfo);
      if (fund != null) {
        this.setNotice(sheet, tempInfo, notice, fund);
        noticeImportParams.checkDateExistenceInFile(notice.getDueDate(), dueDates, tempInfo);
        return Map.entry(notice, tempInfo.getErrorsList());
      }
    }
    return Map.entry(notice, new ArrayList<>());
  }

  private void setNotice(Sheet sheet, ImportTempInfo tempInfo, Notice notice, Fund fund)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<NoticeInvestorDto> noticeInvestorDtos = investorNoticeService.getNoticeInvestorsByFundId(
        new NoticePDFInfoDto(), fund.getId());
    List<Investor> contributors = this.setContributors(notice, fund);
    int infoRow = this.setNoticeInfo(sheet, notice, fund, tempInfo);
    List<Drawdown> drawDistList = new ArrayList<>();
    int i = 4; //first col number
    int subTypesNumber = 0;
    int dDRow = infoRow + 1; //7
    int dDSize = 3;
    int sTRow = dDRow + dDSize;
    int sTSize = 5;
    int rRow = sTRow + sTSize + 1;
    Row drawDistRow = sheet.getRow(dDRow);
    while (i < drawDistRow.getLastCellNum()) { //iterating on column
      if (!noticeImportParams.isSubColumnEmpty(sheet, i, dDRow, dDRow + dDSize)) {
        Drawdown drawdown = new Drawdown();
        for (int j = dDRow; j < sTRow - 1; j++) { //iterating on first 4 rows
          this.setDrawdownDistribution(sheet, dDRow, j, i, drawdown, tempInfo);
        }
        subTypesNumber = noticeImportParams.getSubTypesNumber(sheet, sTRow - 1, i,
            tempInfo.getSheetName() + "N° of SubTypes", tempInfo);
        if (subTypesNumber != 0) {
          Set<DrawdownSubType> subTypes = new LinkedHashSet<>();
          for (int k = 0; k < subTypesNumber; k++) { //iterating on same column
            DrawdownSubType subType = new DrawdownSubType();
            Set<DrawdownSubTypeRecord> records = new HashSet<>();
            subType.setOrderInDrawdown(k);
            for (int j = sTRow; j < rRow + contributors.size();
                j++) { //iterating on last 5 rows
              this.setDrawDistSubTypes(sheet, sTRow, j, i + k, subType, records, contributors,
                  noticeInvestorDtos, tempInfo);
            }
            noticeImportParams.setSubTypeLabel(subType);
            subType.setAmount(noticeImportParams.getSubTypeAmount(subType.getAmount(), records));
            subType.setRecords(records);
            subTypes.add(subType);
          }
          drawdown.setDate(notice.getDueDate());
          drawdown.setDrawdownSubTypeList(subTypes);
          i += subTypesNumber; // moving
        } else {
          i++;
        }
        drawDistList.add(drawdown);
      } else {
        break;
      }
    }
    notice.setDrawdownList(drawDistList);
    for (Drawdown drawdown : drawDistList) {
      this.setDrawdownNbOfSharesByInvestor(drawdown, notice.getFund());
    }
  }

  private List<Investor> setContributors(Notice notice, Fund fund) {
    List<Investor> contributors = new ArrayList<>();
    List<FundShareholding> fundShareholdings = fundShareholdingRepository.findByFundId(
        fund.getId());
    fundShareholdings.forEach(shareHold -> contributors.add(shareHold.getInvestor()));
    notice.setContributors(contributors);
    return contributors;
  }

  private int setNoticeInfo(Sheet sheet, Notice notice, Fund fund, ImportTempInfo tempInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String name = tempInfo.getSheetName();
    int row = 2;
    notice.setFund(fund);
    notice.setSubject(noticeImportParams.getSubject(sheet, 2, 1, "Subject", tempInfo));
    row++;
    Date issueDate = noticeImportParams.getDate(sheet, row, 1, name + "Issue Date", tempInfo, true);
    notice.setIssueDate(issueDate);
    row++;
    Date dueDate = noticeImportParams.getDate(sheet, row, 1, name + "Due Date", tempInfo, true);
    NoticeValidationDto validationDto = new NoticeValidationDto(fund.getId(), dueDate);
    noticeImportParams.validateDate(sheet, row, 1, name + "Due Date", tempInfo,
        noticeService.fundAndDueDateValidation(validationDto));
    notice.setDueDate(dueDate);
    row++;
    notice.setPurpose(ImportUtils.getCellValue(sheet.getRow(row).getCell(1)));
    row++;
    return row;
  }

  private void setDrawdownDistribution(Sheet sheet, int dDRow, int row, int col, Drawdown drawdown,
      ImportTempInfo tempInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String name = tempInfo.getSheetName();
    Cell cell = sheet.getRow(row).getCell(col);
    if (row == dDRow) {
      NoticeSubTypeEnum type = noticeImportParams.
          getDDType(sheet, row, col, name + "Draw/Dist Type", tempInfo);
      drawdown.setType(type);
    } else if (row == dDRow + 1) {
      drawdown.setLabel(noticeImportParams.getDDLabel(cell, drawdown));
    }
  }

  private void setDrawDistSubTypes(Sheet sheet, int sTRow, int row, int col,
      DrawdownSubType subType, Set<DrawdownSubTypeRecord> records, List<Investor> contributors,
      List<NoticeInvestorDto> noticeInvestorDtos, ImportTempInfo tempInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String name = tempInfo.getSheetName();
    Row selectedRow = sheet.getRow(row);
    if (selectedRow != null) {
      Cell cell = selectedRow.getCell(col);
      if (row == sTRow) {
        subType.setInvestorCashflowType(
            noticeImportParams.getSubTypeType(sheet, row, col, name + "SubType", tempInfo));
      } else if (row == sTRow + 1) {
        subType.setLabel(ImportUtils.getCellValue(cell));
      } else if (row == sTRow + 2) {
        Double number = ImportUtils.getNumericValue(cell);
        subType.setAmount(number == null ? 0 : number);
      } else if (row == sTRow + 3) {
        subType.setCompany(
            noticeImportParams.getCompany(sheet, row, col, name + "Company", tempInfo));
      } else if (row == sTRow + 4) {
        subType.setAllocationType(noticeImportParams.getAllocationType(sheet, row, col));
      } else if (row > sTRow + 5) {
        Investor investor = noticeImportParams.findInvestor(sheet, row, contributors);
        if (investor != null) {
          DrawdownSubTypeRecord subTypeRecord = new DrawdownSubTypeRecord();
          subTypeRecord.setInvestor(investor);
          subTypeRecord.setDrawdownSubType(subType);
          subTypeRecord.setAmountPercentage(
              noticeImportParams.getRecordAmountPercentage(investor, noticeInvestorDtos));
          subTypeRecord.setAmount(
              noticeImportParams.getRecordAmount(sheet, row, col, subType.getAllocationType(),
                  subTypeRecord.getAmountPercentage(),
                  subType.getAmount()));
          subTypeRecord.setChecked(true);
          records.add(subTypeRecord);
        }
      }
    }
  }

  private void setDrawdownNbOfSharesByInvestor(Drawdown drawdown, Fund fund) {
    Map<Investor, Double> totalAmountByInvestor = new HashMap<>();
    drawdown.getDrawdownSubTypeList().stream().flatMap(subType -> subType.getRecords().stream())
        .forEach(subRecord -> {
          if (!totalAmountByInvestor.containsKey(subRecord.getInvestor())) {
            totalAmountByInvestor.put(subRecord.getInvestor(),
                (subRecord.getDrawdownSubType().getInvestorCashflowType() != null
                    && !subRecord.getDrawdownSubType().getInvestorCashflowType().getType()
                    .equals(InvestorCashflowTypeEnum.DISTRIBUTION_OF_CURRENT_PROCEEDS))
                    ? subRecord.getAmount()
                    : 0.0);
          } else {
            Double sum = totalAmountByInvestor.get(subRecord.getInvestor())
                + ((subRecord.getDrawdownSubType().getInvestorCashflowType() != null
                && subRecord.getDrawdownSubType().getInvestorCashflowType().getCategory() != null
                && !subRecord.getDrawdownSubType().getInvestorCashflowType().getType()
                .equals(InvestorCashflowTypeEnum.DISTRIBUTION_OF_CURRENT_PROCEEDS))
                ? subRecord.getAmount()
                : 0.0);
            totalAmountByInvestor.put(subRecord.getInvestor(), sum);
          }
        });
    List<DrawdownDistributionStats> stats = new ArrayList<>();
    Double shareValuePerUnit =
        (fund.getShareValuePerUnit() != null) ? fund.getShareValuePerUnit() : 0.0;
    totalAmountByInvestor.forEach((key, value) -> {
      DrawdownDistributionStats stat = new DrawdownDistributionStats();
      double sharesIssued =
          (shareValuePerUnit.compareTo(0.0) != 0) ? (value / shareValuePerUnit) : 0.0;
      stat.setSharesIssued(Double.parseDouble(
          String.valueOf((int) sharesIssued)));
      stat.setInvestor(key);
      stat.setDrawdown(drawdown);
      stats.add(stat);
    });
    drawdown.setStats(new HashSet<>(stats));
  }

}
