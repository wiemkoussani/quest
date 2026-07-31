package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleFilter;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleItem;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.exportExcelCSV.IInvestorCashflowScheduleExportService;
import com.africinvest.erp.service.impl.Investor.InvestorCashflowScheduleServiceImpl;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.apache.poi.hssf.usermodel.HSSFDataFormat;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InvestorCashflowScheduleExportServiceImpl implements
    IInvestorCashflowScheduleExportService {

  private static final List<String> HEADERS = Arrays.asList("Date ", "Contribution", "Rec. Dist",
      "Non Rec. Dist",
      "EQ. CF", "NAV", "Overall CF", "Eff. IRR", "DPI", "Net Proc", "CI Eligible", "NPV", "FV",
      "CF ov. HR",
      "CBM", "CF", "Tot. CI", "% CBM", "CI CF Date", "Cont/Dist Label", "Cont/Dist Label ",
      "Cont/Dist Category");
  private final DocumentRepository documentRepository;
  private final InvestorCashflowScheduleServiceImpl investorCashflowScheduleService;
  private final DocumentMapper documentMapper;
  @Value("${application.temporaryFileImport}")
  private String exportPath;

  @Override
  public DocumentDto exportInvestorCashflowSchedule(InvestorCashflowScheduleFilter filter)
      throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xlsx";
    String sheetName = "Notices Details";
    SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    XSSFWorkbook wb = new XSSFWorkbook();
    XSSFSheet sheet = wb.createSheet(sheetName);
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
    List<InvestorCashflowScheduleItem> investorCfScheduleItems = (List<InvestorCashflowScheduleItem>) investorCashflowScheduleService
        .simulateInvestorCashflowSchedule(filter).getResults();
    Map<String, Object> totals = investorCashflowScheduleService.simulateInvestorCashflowSchedule(filter).getTotals();

    CellStyle grayHeaderStyle = createStyle(wb, HSSFColor.GREY_25_PERCENT.index);
    CellStyle cellStyle = createStyleWithBorder(wb, HSSFColor.WHITE.index);
    CellStyle percentageCellStyle = createStyleWithBorder(wb, HSSFColor.WHITE.index);
    percentageCellStyle.setDataFormat(wb.createDataFormat().getFormat("0.00%"));
    CellStyle topShareholdingCumulativeStatsTableHeaderStyle = createStyleWithBorder(wb, HSSFColor.LIGHT_CORNFLOWER_BLUE.index);
    sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, HEADERS.size() - 1));

    XSSFRow title = sheet.createRow(0);
    XSSFCell fundNameCell = title.createCell(0);
    fundNameCell.setCellValue("Investor Cashflow Schedule");
    fundNameCell.setCellStyle(grayHeaderStyle);

    createHeaderRow(sheet, topShareholdingCumulativeStatsTableHeaderStyle);
    int i = 2;
    cellStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("#,##0.00"));
    for (InvestorCashflowScheduleItem scheduleItem : investorCfScheduleItems) {

      i = createRowFromInvestorCashflowScheduleItem(scheduleItem, sheet, i, cellStyle, format, percentageCellStyle, df);
    }

    topShareholdingCumulativeStatsTableHeaderStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("#,##0.00"));

    createTotalsRow(sheet, i, topShareholdingCumulativeStatsTableHeaderStyle, totals);

    FileOutputStream fileOut = new FileOutputStream(filePath);
    wb.write(fileOut);
    fileOut.flush();
    fileOut.close();
    Document document = new Document("cashflowschedule.xlsx", uniqueName + ".xlsx", filePath);
    DocumentDto documentDto = documentMapper.documentToDocumentDto(
        documentRepository.save(document));
    return documentDto;
  }

  public void createTotalsRow(XSSFSheet sheet, int i, CellStyle topShareholdingCumulativeStatsTableHeaderStyle,
      Map<String, Object> totals) {
    XSSFRow row = sheet.createRow(i);
    XSSFCell cell = row.createCell(0);
    cell.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
    cell.setCellValue("Total");
    createCell(row, 1, topShareholdingCumulativeStatsTableHeaderStyle, (Double) totals.get("contribution"));
    createCell(row, 2, topShareholdingCumulativeStatsTableHeaderStyle, (Double) totals.get("recDistribution"));
    createCell(row, 3, topShareholdingCumulativeStatsTableHeaderStyle, (Double) totals.get("nonRecDistribution"));
    createCell(row, 4, topShareholdingCumulativeStatsTableHeaderStyle, (Double) totals.get("equalization"));
    createCell(row, 5, topShareholdingCumulativeStatsTableHeaderStyle, (Double) totals.get("nav"));
    createCell(row, 6, topShareholdingCumulativeStatsTableHeaderStyle, (Double) totals.get("overallAmount"));
    XSSFCell cell7 = row.createCell(7);
    cell7.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
    XSSFCell cell8 = row.createCell(8);
    cell8.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
    createCell(row, 9, topShareholdingCumulativeStatsTableHeaderStyle, (Double) totals.get("netProceds"));
    XSSFCell cell10 = row.createCell(10);
    cell10.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
    XSSFCell cell11 = row.createCell(11);
    cell11.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
    XSSFCell cell12 = row.createCell(12);
    cell12.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
    XSSFCell cell13 = row.createCell(13);
    cell13.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
    XSSFCell cell14 = row.createCell(14);
    cell14.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
    if (totals.get("cbm") != null) {
      cell14.setCellValue((Double) totals.get("cbm"));
    }
    createCell(row, 15, topShareholdingCumulativeStatsTableHeaderStyle, (Double) totals.get("cfToInvestor"));
    XSSFCell cell16 = row.createCell(16);
    cell16.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
    if (totals.get("totalCarriedInterest") != null) {
      cell16.setCellValue((Double) totals.get("totalCarriedInterest"));
    }
    XSSFCell cell17 = row.createCell(17);
    cell17.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
    XSSFCell cell18 = row.createCell(18);
    cell18.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
    XSSFCell cell19 = row.createCell(19);
    cell19.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
    XSSFCell cell20 = row.createCell(20);
    cell20.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
    XSSFCell cell21 = row.createCell(21);
    cell21.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
  }

  public void createHeaderRow(XSSFSheet sheet, CellStyle topShareholdingCumulativeStatsTableHeaderStyle) {
    XSSFRow HeaderRow = sheet.createRow(1);
    for (String columnTitle : HEADERS) {
      XSSFCell cell = HeaderRow.createCell(HEADERS.indexOf(columnTitle));
      cell.setCellValue(columnTitle);
      cell.setCellStyle(topShareholdingCumulativeStatsTableHeaderStyle);
      sheet.setColumnWidth(HEADERS.indexOf(columnTitle), 3000);
    }
  }

  public int createRowFromInvestorCashflowScheduleItem(InvestorCashflowScheduleItem scheduleItem, XSSFSheet sheet, int i,
      CellStyle cellStyle, SimpleDateFormat format,
      CellStyle percentageCellStyle, DecimalFormat df) {
    XSSFRow row = sheet.createRow(i);
    XSSFCell cell = row.createCell(0);
    cell.setCellStyle(cellStyle);
    String date = format.format(scheduleItem.getDate());
    cell.setCellValue(date);
    createCell(row, 1, cellStyle, (scheduleItem.getContribution()));
    createCell(row, 2, cellStyle, (scheduleItem.getRecDistribution()));
    createCell(row, 3, cellStyle, (scheduleItem.getNonRecDistribution()));
    createCell(row, 4, cellStyle, (scheduleItem.getEqualization()));
    createCell(row, 5, cellStyle, (scheduleItem.getNav()));
    createCell(row, 6, cellStyle, (scheduleItem.getOverallAmount()));
    XSSFCell cell7 = row.createCell(7);
    cell7.setCellStyle(percentageCellStyle);
    if (scheduleItem.getEffectiveIRR() != null) {
      cell7.setCellValue(scheduleItem.getEffectiveIRR());
    }
    XSSFCell cell8 = row.createCell(8);
    cell8.setCellStyle(cellStyle);
    if (scheduleItem.getDpi() != null) {
      cell8.setCellValue((scheduleItem.getDpi()));
    }
    createCell(row, 9, cellStyle, (scheduleItem.getNetProceds()));
    XSSFCell cell10 = row.createCell(10);
    cell10.setCellStyle(cellStyle);
    String isCarriedInterestEligibility = scheduleItem.isCarriedInterestEligibility() == false ? "false" : "true";
    cell10.setCellValue(isCarriedInterestEligibility);
    createCell(row, 11, cellStyle, (scheduleItem.getNpv()));
    XSSFCell cell12 = row.createCell(12);
    cell12.setCellStyle(cellStyle);
    if (scheduleItem.getFv() != null) {
      cell12.setCellValue((scheduleItem.getFv()));
    }
    createCell(row, 13, cellStyle, (scheduleItem.getCashflowToOvercomeHR()));
    XSSFCell cell14 = row.createCell(14);
    cell14.setCellStyle(cellStyle);
    cell14.setCellValue(df.format(scheduleItem.getCbm()));
    createCell(row, 15, cellStyle, (scheduleItem.getCfToInvestor()));
    createCell(row, 16, cellStyle, (scheduleItem.getTotalCarriedInterest()));
    createCell(row, 17, cellStyle, (scheduleItem.getCbmPercentage()));
    XSSFCell cell18 = row.createCell(18);
    cell18.setCellStyle(cellStyle);
    if (scheduleItem.getCfciDate() != null) {
      cell18.setCellValue((scheduleItem.getCfciDate()));
    }
    XSSFCell cell19 = row.createCell(19);
    cell19.setCellStyle(cellStyle);
    cell19.setCellValue(scheduleItem.getDrawdownName());
    XSSFCell cell20 = row.createCell(20);
    cell20.setCellStyle(cellStyle);
    cell20.setCellValue(scheduleItem.getDrawdownSubTypeName());
    XSSFCell cell21 = row.createCell(21);
    cell21.setCellStyle(cellStyle);
    cell21.setCellValue(scheduleItem.getDrawdownSubTypeCategory());
    i++;
    return i;
  }

  public void createCell(XSSFRow row, int columnIndex, CellStyle cellStyle, double scheduleItem) {
    XSSFCell cell1 = row.createCell(columnIndex);
    cell1.setCellStyle(cellStyle);
    cell1.setCellValue(scheduleItem);
  }

  public CellStyle createStyle(XSSFWorkbook wb, short colorIndex) {
    CellStyle style = wb.createCellStyle();
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setFillForegroundColor(colorIndex);
    return style;
  }

  public CellStyle createStyleWithBorder(XSSFWorkbook wb, short colorIndex) {
    CellStyle style = wb.createCellStyle();
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setFillForegroundColor(colorIndex);
    style.setBorderBottom(BorderStyle.THIN);
    style.setBorderTop(BorderStyle.THIN);
    style.setBorderRight(BorderStyle.THIN);
    style.setBorderLeft(BorderStyle.THIN);
    return style;
  }
}
