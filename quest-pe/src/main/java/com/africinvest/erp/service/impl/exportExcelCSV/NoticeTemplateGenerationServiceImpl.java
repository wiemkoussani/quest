package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.notice.noticeFromFile.DrawDistDto;
import com.africinvest.erp.dto.importExcel.notice.noticeFromFile.NoticeFileInfoDto;
import com.africinvest.erp.dto.importExcel.notice.noticeFromFile.NoticeMainInfoDto;
import com.africinvest.erp.dto.importExcel.notice.noticeFromFile.SubtypeDto;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.service.exportExcelCSV.INoticeTemplateExportService;
import com.africinvest.erp.service.exportExcelCSV.INoticeTemplateGenerationService;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.utils.ImportUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NoticeTemplateGenerationServiceImpl implements INoticeTemplateGenerationService {

  public static final int SUB_TYPE_SUBSTRING_LIMIT = 3;
  public static final int SUBTYPE_LABEL_POSITION = 2;
  public static final int STARTING_ROW_INDEX = 2;
  public static final int MAIN_INFO_SUBSTRING_LIMIT = 3;
  public static final int PURPOSE_SUBSTRING_POSITION = 2;
  private final IImportService importService;
  private final INoticeTemplateExportService noticeTemplateExportService;
  private final FundRepository fundRepository;

  public DocumentDto generateTemplateFromFile(InputStream fileInputStream, Long templateId, Long fundId, AIUser user)
      throws InvalidFormatException, IOException, InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Workbook fileWorkbook = WorkbookFactory.create(fileInputStream);
    List<NoticeFileInfoDto> notices = this.generateNoticesFromFile(fileWorkbook, fundId);
    DocumentDto template = this.getTemplateDocument(templateId, fundId, notices, user);
    fileWorkbook.close();
    return template;
  }

  private List<NoticeFileInfoDto> generateNoticesFromFile(Workbook fileWorkbook, Long fundId) {
    List<NoticeFileInfoDto> notices = new ArrayList<>();
    for (int i = 0; i < fileWorkbook.getNumberOfSheets(); i++) {
      Sheet sheet = fileWorkbook.getSheetAt(i);
      Row firstRow = sheet.getRow(0);
      if (firstRow != null && firstRow.getCell(0) != null && firstRow.getCell(0)
          .getStringCellValue().equalsIgnoreCase("Investor")) {
        this.generateNoticesFromSheet(sheet, notices, fundId);
      }
    }
    return notices;
  }

  private void generateNoticesFromSheet(Sheet sheet, List<NoticeFileInfoDto> notices, Long fundId) {
    Row firstRow = sheet.getRow(0);
    Row secondRow = sheet.getRow(1);
    int j = 0;
    int drawDistNumber;
    while (j < firstRow.getLastCellNum()) {
      Cell header = firstRow.getCell(j);
      if (this.isHeaderVerified(header)) {
        NoticeFileInfoDto noticeInfo = new NoticeFileInfoDto();
        List<SubtypeDto> drawdownSubs = new ArrayList<>();
        List<SubtypeDto> distributionSubs = new ArrayList<>();
        noticeInfo.setMainInfo(this.getMainInfo(header, fundId));
        drawDistNumber = this.getDrawDistNumber(firstRow, j);
        for (int k = j; k < j + drawDistNumber; k++) {
          if (this.isDrawDistVerified(secondRow.getCell(k))) {
            if (this.isDrawDown(sheet, k)) {
              drawdownSubs.add(this.getSubType(sheet, k));
            } else {
              distributionSubs.add(this.getSubType(sheet, k));
            }
          }
        }
        j += drawDistNumber;
        noticeInfo.setDrawdown(new DrawDistDto(0, drawdownSubs));
        noticeInfo.setDistribution(drawdownSubs.isEmpty() ? new DrawDistDto(0, distributionSubs)
            : new DrawDistDto(drawdownSubs.size(), distributionSubs));
        this.setSubtypesColumn(noticeInfo);
        notices.add(noticeInfo);
      } else {
        j++;
      }
    }
  }

  private SubtypeDto getSubType(Sheet sheet, int col) {
    SubtypeDto subtype = new SubtypeDto();
    LinkedHashMap<String, String> subRecords = new LinkedHashMap<>();
    Row secondRow = sheet.getRow(1);
    String value = ImportUtils.formatCellValue(secondRow.getCell(col));
    List<String> substrings = new ArrayList<>(List.of(value.split("-")));
    while (substrings.size() < SUB_TYPE_SUBSTRING_LIMIT) {
      substrings.add("");
    }
    subtype.setType(substrings.get(0).trim());
    subtype.setCompany(substrings.get(1).trim());
    subtype.setLabel(substrings.get(SUBTYPE_LABEL_POSITION).trim());
    subtype.setAllocationType("Manually");
    for (int i = STARTING_ROW_INDEX; i < sheet.getLastRowNum(); i++) {
      Row row = sheet.getRow(i);
      if (row != null && row.getCell(col) != null && row.getCell(col).getCellTypeEnum().equals(
          CellType.NUMERIC) && !this.isCellEmpty(row.getCell(0))) {
        subRecords.put(ImportUtils.formatCellValue(row.getCell(0)),
            ImportUtils.formatNumberCellValue(row.getCell(col)));
      }
    }
    subtype.setRecords(subRecords);
    return subtype;
  }

  private void setSubtypesColumn(NoticeFileInfoDto noticeInfo) {
    List<SubtypeDto> drawSubtypes = noticeInfo.getDrawdown().getSubtypesList();
    List<SubtypeDto> distSubtypes = noticeInfo.getDistribution().getSubtypesList();
    if (!drawSubtypes.isEmpty()) {
      for (int i = 0; i < drawSubtypes.size(); i++) {
        drawSubtypes.get(i).setColumn(i);
      }
    }
    if (!distSubtypes.isEmpty()) {
      for (int i = 0; i < distSubtypes.size(); i++) {
        distSubtypes.get(i).setColumn(drawSubtypes.size() + i);
      }
    }
  }

  private boolean isDrawDown(Sheet sheet, int col) {
    int total = 0;
    for (int i = STARTING_ROW_INDEX; i < sheet.getLastRowNum(); i++) {
      Row row = sheet.getRow(i);
      if (row != null && row.getCell(col) != null && row.getCell(col).getCellTypeEnum().equals(
          CellType.NUMERIC)) {
        total += row.getCell(col).getNumericCellValue();
      }
    }
    return total >= 0;
  }

  private int getDrawDistNumber(Row firstRow, int j) {
    int number = 1;
    for (int i = j + 1; i < firstRow.getLastCellNum(); i++) {
      if (!this.isCellEmpty(firstRow.getCell(i))) {
        return number;
      } else {
        number++;
      }
    }
    return number;
  }

  private boolean isCellEmpty(Cell cell) {
    return cell == null || ImportUtils.formatCellValue(cell).trim().isEmpty();
  }


  private NoticeMainInfoDto getMainInfo(Cell header, Long fundId) {
    NoticeMainInfoDto mainInfo = new NoticeMainInfoDto();
    mainInfo.setFundName(fundRepository.getById(fundId).getShortName());
    String value = ImportUtils.formatCellValue(header);
    List<String> substrings = new ArrayList<>(List.of(value.split("-")));
    while (substrings.size() < MAIN_INFO_SUBSTRING_LIMIT) {
      substrings.add("");
    }
    mainInfo.setSubject(substrings.get(0).trim());
    mainInfo.setDueDate(substrings.get(1).trim());
    mainInfo.setIssueDate(substrings.get(1).trim());
    mainInfo.setPurpose(substrings.get(PURPOSE_SUBSTRING_POSITION).trim());
    return mainInfo;
  }


  private boolean isHeaderVerified(Cell header) {
    String value = ImportUtils.formatCellValue(header);
    return !value.isEmpty() && (value.contains("Drawdown") || value.contains("Distribution") || (
        value.contains("-") && value.contains("/")));
  }

  private boolean isDrawDistVerified(Cell header) {
    String value = ImportUtils.formatCellValue(header);
    return !(value.trim().isEmpty() || value.trim().equalsIgnoreCase("Total") || value.trim()
        .equalsIgnoreCase("Number of Shares"));
  }


  private DocumentDto getTemplateDocument(Long templateId, Long fundId,
      List<NoticeFileInfoDto> notices, AIUser user)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    DocumentDto template = importService.getDocument(templateId);
    return template == null ? noticeTemplateExportService.generateNoticeTemplateFromFile(fundId,
        notices, user) : template;
  }
}
