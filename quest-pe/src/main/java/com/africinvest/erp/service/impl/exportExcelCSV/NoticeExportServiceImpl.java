package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.notice.*;
import com.africinvest.erp.enumerations.NoticeSubTypeEnum;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.Commons.IPdfGeneratorService;
import com.africinvest.erp.service.Investor.IInvestorNoticeService;
import com.africinvest.erp.service.exportExcelCSV.INoticeExportService;
import com.africinvest.erp.service.notice.INoticeService;
import com.africinvest.erp.service.notice.INoticesStatsService;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.PdfParagraph;
import com.africinvest.utils.constants.DateFormatConstants;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.VerticalAlignment;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import lombok.RequiredArgsConstructor;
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
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NoticeExportServiceImpl implements INoticeExportService {

  private static List<String> SHAREHOLDING_CUMULATIVE_STATS_TABLE_HEADERS = new ArrayList<String>(
      Arrays.asList(
          "Shares issued", "Nb of shares", "%Shareholding", "Share value per unit",
          "Cumulative Contribution",
          " Recallable", "Non Recallable", "Dividends", "Unfunded Commitment",
          "Net Capital Contribution"));
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final INoticeService noticeService;
  private final INoticesStatsService noticesStatsService;
  private final DocumentRepository documentRepository;
  private final IInvestorNoticeService investorNoticeService;
  private final IPdfGeneratorService pdfGeneratorService;
  private final DocumentMapper documentMapper;
  @Value("${application.temporaryFileImport}")
  private String exportPath;
  @Value("${application.fileUploadPath}")
  private String uploadPath;

  @Override
  public DocumentDto exportNoticeDetails(NoticeFilterDto filter) throws IOException {
    ResultListWrapper<NoticeDto> notices = noticeService.getAllNotices(filter);
    DocumentDto documentDto = new DocumentDto();
    try {
      documentDto = constructRecords((List<NoticeDto>) notices.getResults(), filter.getDrawdowns(),
          filter.getFunds().get(0));
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  private DocumentDto constructRecords(List<NoticeDto> notices, List<DrawdownDto> drawdowns,
      FundNameDto fund)
      throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xlsx";
    String sheetName = "Notices Details";
    SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    XSSFWorkbook wb = new XSSFWorkbook();
    XSSFSheet sheet = wb.createSheet(sheetName);
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
    List<NoticeInvestorDto> investors = investorNoticeService.getInvestorsByFundId(fund.getId());

    /* Style */
    CellStyle grayHeaderStyle = createStyle(wb, HSSFColor.GREY_25_PERCENT.index);
    CellStyle dateHeaderStyle = createStyle(wb, HSSFColor.GREY_50_PERCENT.index);
    CellStyle dateHeaderStyle1 = createStyle(wb, HSSFColor.GREY_25_PERCENT.index);
    CellStyle drawdownHeaderStyle = createStyle(wb, HSSFColor.GREY_40_PERCENT.index);
    CellStyle topHeaderStyle = createStyle(wb, HSSFColor.GREY_25_PERCENT.index);
    CellStyle topShareholdingCumulativeStatsTableHeaderStyle = createStyleWithBorder(wb,
        HSSFColor.LIGHT_CORNFLOWER_BLUE.index);
    CellStyle sheetTitleStyle = createStyle(wb, HSSFColor.LIGHT_YELLOW.index);

    /* sheet title */
    XSSFRow row1 = sheet.createRow(0);
    XSSFCell fundNameCell = row1.createCell(0);
    if (fund.getShortName() == null) {
      fundNameCell.setCellValue(fund.getName());
    } else {
      fundNameCell.setCellValue(fund.getName());
    }
    fundNameCell.setCellStyle(sheetTitleStyle);
    XSSFRow row2 = sheet.createRow(1);
    XSSFCell dateCell = row2.createCell(0);
    dateCell.setCellValue("Date : " + format.format(new Date()));
    dateCell.setCellStyle(sheetTitleStyle);
    XSSFRow row3 = sheet.createRow(2);
    XSSFCell sheetTitleCell = row3.createCell(0);
    sheetTitleCell.setCellValue("Drawdown /Distribution details");
    sheetTitleCell.setCellStyle(sheetTitleStyle);
    /* header investor / commitment% */
    sheet.setColumnWidth(0, 5000);
    sheet.setColumnWidth(1, 4000);
    sheet.setColumnWidth(2, 3000);
    XSSFRow header = createRecordsHeader(sheet, topHeaderStyle);
    //

    float totalCommitment = 0;
    XSSFRow totalRow = sheet.createRow(investors.size() + 7);
    for (int i = 7; i < investors.size() + 7; i++) {
      XSSFRow row = sheet.createRow(i);
      XSSFCell cell = row.createCell(0);
      cell.setCellValue(investors.get(i - 7).getInvestor().getName());
      XSSFCell fieldCell = row.createCell(2);
      fieldCell.setCellValue(df.format(investors.get(i - 7).getStats().getTotalCommitmentPortion()));
      totalCommitment += investors.get(i - 7).getStats().getTotalCommitment();
      XSSFCell commitmentCell = row.createCell(1);
      commitmentCell.setCellValue(df.format(investors.get(i - 7).getStats().getTotalCommitment()));

    }
    XSSFCell totalCommitementPortionCell = totalRow.createCell(2);
    totalCommitementPortionCell.setCellValue("100");
    totalCommitementPortionCell.setCellStyle(grayHeaderStyle);
    XSSFCell totalCommitementCell = totalRow.createCell(1);
    totalCommitementCell.setCellValue(df.format(totalCommitment));
    totalCommitementCell.setCellStyle(grayHeaderStyle);
    XSSFRow dateRow = sheet.createRow(3);
    XSSFRow drawdownRow = sheet.createRow(4);
    XSSFRow statsRow = sheet.createRow(5);
    XSSFCell totalTitle = totalRow.createCell(0);
    totalTitle.setCellValue("Total");
    totalTitle.setCellStyle(grayHeaderStyle);
    int drawDownIndex = 3;
    int nombreOfSubType = 0;
    for (NoticeDto noticeDto : notices) {
      if (drawdowns.size() == 0) {
        drawdowns = noticeDto.getDrawdownList();
      }
      nombreOfSubType = addNoticeDataToSheet(notices, drawdowns, fund, noticeDto, investors, drawDownIndex, nombreOfSubType, dateRow, sheet,
          topHeaderStyle, df, totalRow, grayHeaderStyle, drawdownRow, drawdownHeaderStyle, wb, header, statsRow,
          topShareholdingCumulativeStatsTableHeaderStyle, format, dateHeaderStyle, dateHeaderStyle1);
    }
    return createDocument(filePath, wb, uniqueName);
  }

  public DocumentDto createDocument(String filePath, XSSFWorkbook wb, String uniqueName) throws IOException {
    FileOutputStream fileOut = new FileOutputStream(filePath);
    wb.write(fileOut);
    fileOut.flush();
    fileOut.close();
    Document document = new Document("exportTemplate.csv", uniqueName + ".xlsx", filePath);
    DocumentDto documentDto = documentMapper.documentToDocumentDto(
        documentRepository.save(document));
    return documentDto;
  }

  public XSSFRow createRecordsHeader(XSSFSheet sheet, CellStyle topHeaderStyle) {
    XSSFRow header = sheet.createRow(6);
    XSSFCell headerCell = header.createCell(0);
    headerCell.setCellValue("Investor");
    headerCell.setCellStyle(topHeaderStyle);
    XSSFCell headerCell2 = header.createCell(2);
    headerCell2.setCellValue("Commitment %");
    headerCell2.setCellStyle(topHeaderStyle);
    XSSFCell headerCell3 = header.createCell(1);
    headerCell3.setCellValue("total Commitment");
    headerCell3.setCellStyle(topHeaderStyle);
    sheet.createFreezePane(3, 0);
    return header;
  }

  public int addNoticeDataToSheet(List<NoticeDto> notices, List<DrawdownDto> drawdowns, FundNameDto fund, NoticeDto noticeDto,
      List<NoticeInvestorDto> investors, int drawDownIndex, int nombreOfSubType, XSSFRow dateRow, XSSFSheet sheet, CellStyle topHeaderStyle,
      DecimalFormat df, XSSFRow totalRow, CellStyle grayHeaderStyle, XSSFRow drawdownRow, CellStyle drawdownHeaderStyle, XSSFWorkbook wb,
      XSSFRow header, XSSFRow statsRow, CellStyle topShareholdingCumulativeStatsTableHeaderStyle, SimpleDateFormat format,
      CellStyle dateHeaderStyle, CellStyle dateHeaderStyle1) {
    NoticeStatsDto statsDto = new NoticeStatsDto();
    statsDto.setInvestors(investors);
    statsDto.setFundId(fund.getId());
    statsDto.setIssueDate(noticeDto.getIssueDate());
    statsDto.setNoticeId(noticeDto.getId());
    int dateIndex = drawDownIndex + nombreOfSubType;
    XSSFCell issueDateCell = dateRow.createCell(drawDownIndex + nombreOfSubType);
    for (DrawdownDto drawdownDto : drawdowns) {
      int firstdrwdwIndex = drawDownIndex + nombreOfSubType;
      boolean existSubType = false;
      for (DrawdownSubTypeDto drawdownSubTypeDto : drawdownDto.getDrawdownSubTypeList()) {
        existSubType = true;
        XSSFCell drawdownSubTypeCell = sheet.getRow(6)
            .createCell(drawDownIndex + nombreOfSubType);
        drawdownSubTypeCell.setCellValue(drawdownSubTypeDto.getLabel());
        sheet.setColumnWidth(drawDownIndex + nombreOfSubType, 4000);
        drawdownSubTypeCell.setCellStyle(topHeaderStyle);
        double total = drawdownSubTypeDto.getAmount();
        // loop
        for (DrawdownSubTypeRecordDto drawdownSubTypeRecordDto : drawdownSubTypeDto.getRecords()) {
          for (int j = 7; j < investors.size() + 7; j++) {
            if (investors.get(j - 7).getInvestor().getId()
                .equals(drawdownSubTypeRecordDto.getInvestor().getId())) {
              XSSFCell valueCell = sheet.getRow(j).createCell(drawDownIndex + nombreOfSubType);
              valueCell.setCellValue(df.format(drawdownSubTypeRecordDto.getAmount()));
            }
          }
        }
        XSSFCell totalValue = totalRow.createCell(drawDownIndex + nombreOfSubType);
        totalValue.setCellValue(df.format(total));
        totalValue.setCellStyle(grayHeaderStyle);
        nombreOfSubType++;
      }
      if (!existSubType) {
        nombreOfSubType += 1;
      }
      statsDto.getDrawdowns().add(drawdownDto);
      generateCumulativeStatsValue(drawDownIndex + nombreOfSubType, sheet, statsDto, investors);
      sheet.addMergedRegion(
          new CellRangeAddress(4, 5, firstdrwdwIndex, drawDownIndex + nombreOfSubType - 1));
      XSSFCell drawDownCell = drawdownRow.createCell(firstdrwdwIndex);
      drawDownCell.setCellValue(drawdownDto.getLabel());
      drawDownCell.setCellStyle(drawdownHeaderStyle);
      this.createShareholdingCumulativeStatsTable(drawDownIndex + nombreOfSubType, wb, sheet,
          drawdownRow,
          header, statsRow, totalRow, topShareholdingCumulativeStatsTableHeaderStyle,
          grayHeaderStyle);
      nombreOfSubType += SHAREHOLDING_CUMULATIVE_STATS_TABLE_HEADERS.size();
    }
    if (dateIndex == drawDownIndex + nombreOfSubType - 1) {
      String date = "From " + format.format(noticeDto.getIssueDate()) + " to "
          + format.format(noticeDto.getDueDate());
      issueDateCell.setCellValue(date);
    } else if (nombreOfSubType != 0) {
      sheet.addMergedRegion(
          new CellRangeAddress(3, 3, dateIndex, drawDownIndex + nombreOfSubType - 1));
      String date = "From " + format.format(noticeDto.getIssueDate()) + " to "
          + format.format(noticeDto.getDueDate());
      issueDateCell.setCellValue(date);
      if (notices.indexOf(noticeDto) % 2 == 0) {
        issueDateCell.setCellStyle(dateHeaderStyle);
      } else {
        issueDateCell.setCellStyle(dateHeaderStyle1);
      }
    }
    return nombreOfSubType;
  }

  private void createShareholdingCumulativeStatsTable(int index, XSSFWorkbook wb, XSSFSheet sheet,
      XSSFRow drawdownRow, XSSFRow header, XSSFRow statusRow, XSSFRow totaRow, CellStyle style,
      CellStyle totalStyle) {

    CellStyle blueHeaderStyle = createStyleWithBorder(wb, HSSFColor.CORNFLOWER_BLUE.index);
    XSSFCell shareholdingCell = drawdownRow.createCell(index);
    shareholdingCell.setCellValue("Shareholding");
    shareholdingCell.setCellStyle(blueHeaderStyle);
    sheet.addMergedRegion(new CellRangeAddress(4, 5, index, index + 3));
    XSSFCell cumulativeCell = drawdownRow.createCell(index + 4);
    cumulativeCell.setCellValue("Cumulative");
    cumulativeCell.setCellStyle(blueHeaderStyle);
    sheet.addMergedRegion(new CellRangeAddress(4, 4, index + 4, index + 7));
    XSSFCell cumulativeDistributionCell = statusRow.createCell(index + 5);
    cumulativeDistributionCell.setCellValue("Cumulative Distribution");
    cumulativeDistributionCell.setCellStyle(style);
    sheet.addMergedRegion(new CellRangeAddress(5, 5, index + 5, index + 7));
    XSSFCell statsCell = drawdownRow.createCell(index + 8);
    statsCell.setCellValue("Stats");
    statsCell.setCellStyle(blueHeaderStyle);
    sheet.addMergedRegion(new CellRangeAddress(4, 5, index + 8, index + 9));

    for (int l = 0; l <= SHAREHOLDING_CUMULATIVE_STATS_TABLE_HEADERS.size() - 1; l++) {
      XSSFCell cell = header.createCell(index + l);
      XSSFCell totalCell = totaRow.createCell(index + l);
      totalCell.setCellStyle(totalStyle);
      if (l == 4) {
        sheet.setColumnWidth(index + l, 4000);
        sheet.addMergedRegion(new CellRangeAddress(5, 6, index + 4, index + 4));
        cell = sheet.getRow(5).createCell(index + l);
        cell.setCellValue(SHAREHOLDING_CUMULATIVE_STATS_TABLE_HEADERS.get(l));
        cell.setCellStyle(style);
        continue;
      }
      cell.setCellValue(SHAREHOLDING_CUMULATIVE_STATS_TABLE_HEADERS.get(l));
      cell.setCellStyle(style);
      sheet.setColumnWidth(index + l, 4000);
    }
  }

  public void generateCumulativeStatsValue(int firstIndex, XSSFSheet sheet,
      NoticeStatsDto noticeStatsDto,
      List<NoticeInvestorDto> investors) {
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
    DrawdownDto calculatedCumulativeStatsDto = noticesStatsService.getCumulativeStats(noticeStatsDto);
    DrawdownDto calculatedStatsDto = noticesStatsService.getStats(noticeStatsDto);
    for (int j = 7; j < investors.size() + 7; j++) {
      XSSFCell sharesIssuedValueCell = sheet.getRow(j).createCell(firstIndex);
      sharesIssuedValueCell.setCellValue(0);
      XSSFCell numberOfSharesValueCell = sheet.getRow(j).createCell(firstIndex + 1);
      numberOfSharesValueCell.setCellValue(0);
      XSSFCell percentageShareholdingCell = sheet.getRow(j).createCell(firstIndex + 2);
      percentageShareholdingCell.setCellValue(0);
      XSSFCell shareValuePerUnitValueCell = sheet.getRow(j).createCell(firstIndex + 3);
      shareValuePerUnitValueCell.setCellValue(0);
      final int invIndex = j - 7;
      DrawdownDistributionStatsDto targetStat = calculatedCumulativeStatsDto.getStats().stream()
          .filter(stat -> investors.get(invIndex).getInvestor().getId()
              .equals(stat.getInvestor().getId()))
          .findFirst().orElse(null);
      if (targetStat != null) {
        XSSFCell cumulativeContributionValueCell = sheet.getRow(j).createCell(firstIndex + 4);
        cumulativeContributionValueCell.setCellValue(df.format(
            (targetStat.getCumulativeContribution() == null) ? 0
                : targetStat.getCumulativeContribution()));
        XSSFCell recallableValueCell = sheet.getRow(j).createCell(firstIndex + 5);
        recallableValueCell
            .setCellValue(
                df.format((targetStat.getRecallable() == null) ? 0 : targetStat.getRecallable()));
        XSSFCell nonRecallableValueCell = sheet.getRow(j).createCell(firstIndex + 6);
        nonRecallableValueCell.setCellValue(
            df.format((targetStat.getNonRecallable() == null) ? 0 : targetStat.getNonRecallable()));
        XSSFCell dividendsValueCell = sheet.getRow(j).createCell(firstIndex + 7);
        dividendsValueCell
            .setCellValue(
                df.format((targetStat.getDividends() == null) ? 0 : targetStat.getDividends()));
      }
      targetStat = calculatedStatsDto.getStats().stream()
          .filter(stat -> investors.get(invIndex).getInvestor().getId()
              .equals(stat.getInvestor().getId()))
          .findFirst().orElse(null);
      if (targetStat != null) {
        XSSFCell unfundedCommitmentValueCell = sheet.getRow(j).createCell(firstIndex + 8);
        unfundedCommitmentValueCell.setCellValue(df
            .format((targetStat.getUnfundedCommitment() == null) ? 0
                : targetStat.getUnfundedCommitment()));
        XSSFCell netCapitalContributionValueCell = sheet.getRow(j).createCell(firstIndex + 9);
        netCapitalContributionValueCell.setCellValue(df.format(
            (targetStat.getNetCapitalContribution() == null) ? 0
                : targetStat.getNetCapitalContribution()));
      }
    }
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

  @Override
  @Transactional
  public DocumentDto getNoticeDocument(NoticePdfDataDto noticeData) {
    return noticeData.getType().equals(NoticeSubTypeEnum.DRAWDOWN) ? getDrawdownDocument(noticeData)
        : getDistributionDocument(noticeData);
  }

  public DocumentDto getDrawdownDocument(NoticePdfDataDto noticeData) {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = uploadPath + uniqueName + ".pdf";
    // if notice id not null
    PdfWriter writer;
    SimpleDateFormat formatNowYear = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_DASHED);
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);
    List<PdfParagraph> parags = new ArrayList<PdfParagraph>();
    try {
      // Creating File
      writer = new PdfWriter(filePath);
      PdfDocument pdfDoc = new PdfDocument(writer);
      pdfDoc.addNewPage();
      com.itextpdf.layout.Document document = new com.itextpdf.layout.Document(pdfDoc, PageSize.A4, false);
      document.setCharacterSpacing(1f);

      String issueDate = formatNowYear.format(noticeData.getIssueDate());
      LinkedHashMap<String, Object> paragraphMap = getDrawdownNoticeParagraphMap(noticeData, issueDate);

      parags = pdfGeneratorService.createNoticePdfParagraphs(paragraphMap);

      LinkedHashMap<String, Object> breakDownTableMap = getNoticeBreakDownTableMap(noticeData, numberFormat);
      Table breakdownTable = pdfGeneratorService.createNoticeTable(breakDownTableMap, "breakdown");
      LinkedHashMap<String, Object> breakDownBoldTableMap = getNoticeBreakDownBoldTableMap(noticeData, numberFormat);
      Table breakdownBoldTable = pdfGeneratorService.createNoticeTable(breakDownBoldTableMap,
          "breakdownBold");

      LinkedHashMap<String, Object> accountDetailsTableMap = getNoticeAccountDetailsTableMap(noticeData);
      Table accountDetailsTable = pdfGeneratorService.createNoticeTable(accountDetailsTableMap,
          "accountDetails");

      LinkedHashMap<String, Object> mgtFeesMap = getNoticeMgtFeesMap(noticeData);

      Table mgtFeesTable = pdfGeneratorService.createNoticeTable(mgtFeesMap, "mgtFees");
      /***************************/

      for (PdfParagraph parag : parags) {
        document.add(parag);
        if (parags.indexOf(parag) == 8) {
          document.add(mgtFeesTable);
        }
        if (parags.indexOf(parag) == 9) {
          document.add(breakdownTable);
          document.add(breakdownBoldTable);
        }
        if (parags.indexOf(parag) == 10) {
          document.add(accountDetailsTable);
        }

      }
      Paragraph header = new Paragraph(
          noticeData.getInvestor().getInvestorEntity().getName() + "-" + issueDate)
          .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA)).setFontSize(8);
      for (int i = 1; i <= pdfDoc.getNumberOfPages(); i++) {
        Rectangle pageSize = pdfDoc.getPage(i).getPageSize();
        float x = pageSize.getWidth() / 2;
        float y = pageSize.getBottom() + 20;
        document.showTextAligned(header, x, y, i, TextAlignment.CENTER, VerticalAlignment.BOTTOM,
            0);
      }
      document.close();
    } catch (FileNotFoundException e1) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e1);
    } catch (IOException e) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e);
    }
    Document documentToSave = new Document("NoticeDocument.pdf", uniqueName + ".pdf", filePath);
    return documentMapper.documentToDocumentDto(documentRepository.save(documentToSave));
  }

  private LinkedHashMap<String, Object> getNoticeBreakDownBoldTableMap(NoticePdfDataDto noticeData, NumberFormat numberFormat) {
    LinkedHashMap<String, Object> breakDownBoldTableMap = new LinkedHashMap<>();
    breakDownBoldTableMap.put(
        "A. Undrawn Commitment of Limited Partner following the last Drawdown",
        noticeData.getUndrawnCommitmentFollowingTheLastDrawdown() != null
            ? numberFormat.format(noticeData.getUndrawnCommitmentFollowingTheLastDrawdown())
            : "");
    breakDownBoldTableMap.put("B. Capital Contribution requested under this Drawdown Notice:",
        noticeData.getCapitalContributionRequestedUnderThisDrawdown() != null
            ? numberFormat.format(noticeData.getCapitalContributionRequestedUnderThisDrawdown())
            : "");
    breakDownBoldTableMap.put("C. Net disbursement requested under this Drawdown Notice:",
        noticeData.getNetDisbursementRequestedUnderThisDrawdown() != null
            ? numberFormat.format(noticeData.getNetDisbursementRequestedUnderThisDrawdown())
            : "");
    breakDownBoldTableMap.put(
        "D. Aggregate Capital Contributions of Limited Partner following this Drawdown Notice:",
        noticeData.getAggregateCapitalContributionsFollowingThisDrawdown() != null
            ? numberFormat.format(
            noticeData.getAggregateCapitalContributionsFollowingThisDrawdown())
            : "");
    breakDownBoldTableMap.put(
        "E. Remaining Undrawn Commitment of Limited Partner following this Drawdown Notice:",
        noticeData.getRemainingUndrawnComitmentFollowingThisDrawdown() != null
            ? numberFormat.format(noticeData.getRemainingUndrawnComitmentFollowingThisDrawdown())
            : "");
    breakDownBoldTableMap.put(
        "NET DISBURSEMENT TO BE PAID BY FPS AVERROES FINANCE III TO THE PARTNERSHIP:",
        noticeData.getNetDisbursementRequestedUnderThisDrawdown() != null
            ? numberFormat.format(noticeData.getNetDisbursementRequestedUnderThisDrawdown())
            : "");
    return breakDownBoldTableMap;
  }

  public LinkedHashMap<String, Object> getNoticeAccountDetailsTableMap(NoticePdfDataDto noticeData) {
    LinkedHashMap<String, Object> accountDetailsTableMap = new LinkedHashMap<>();
    accountDetailsTableMap.put("Account Name:", noticeData.getFund().getName());
    accountDetailsTableMap.put("Account Number",
        (noticeData.getBankAccount() != null
            && noticeData.getBankAccount().getIbanNumber() != null)
            ? noticeData.getBankAccount().getIbanNumber()
            : "");
    accountDetailsTableMap.put("DBS Bank Swift Code:",
        (noticeData.getBankAccount() != null
            && noticeData.getBankAccount().getCodeSWIFT() != null)
            ? noticeData.getBankAccount().getCodeSWIFT()
            : "");
    accountDetailsTableMap.put("Beneficiary Bank Name:",
        (noticeData.getBankAccount() != null
            && noticeData.getBankAccount().getBeneficiaryBank() != null)
            ? noticeData.getBankAccount().getBeneficiaryBank()
            : "");
    accountDetailsTableMap.put("Beneficiary Bank Address:",
        (noticeData.getBankAccount() != null && noticeData.getBankAccount().getAdress() != null)
            ? Jsoup.parse(noticeData.getBankAccount().getAdress()).text()
            .replace(
                "\n", "")
            : "");
    if (noticeData.getBankAccount() != null
        && noticeData.getBankAccount().getCorrespondentBank() != null) {
      accountDetailsTableMap.put("Correspondent Bank:",
          Jsoup.parse(noticeData.getBankAccount().getCorrespondentBank()).text());
    }
    if (noticeData.getBankAccount() != null
        && noticeData.getBankAccount().getCorrespondentBankAddress() != null) {
      accountDetailsTableMap.put("Correspondent Bank Address:",
          Jsoup.parse(noticeData.getBankAccount().getCorrespondentBankAddress()).text());
    }
    if (noticeData.getBankAccount() != null
        && noticeData.getBankAccount().getCorrespondentBankCodeSWIFT() != null) {
      accountDetailsTableMap.put("SWIFT CODE Correspondent Bank:",
          Jsoup.parse(noticeData.getBankAccount().getCorrespondentBankCodeSWIFT()).text());
    }
    return accountDetailsTableMap;
  }

  public LinkedHashMap<String, Object> getNoticeMgtFeesMap(NoticePdfDataDto noticeData) {
    LinkedHashMap<String, Object> mgtFeesMap = new LinkedHashMap<>();
    mgtFeesMap.put("", "Header");
    mgtFeesMap.put("Total Capital Call in €", "Header");
    mgtFeesMap.put("Limited Partner’s pro rata share in €", "Header");
    mgtFeesMap.put("Limited Partner's pro rata share in %", "Header");
    mgtFeesMap.put("Remarks", "Header");
    mgtFeesMap.put("A. Breakdown of Investments", noticeData.getInvestmentContributions());
    mgtFeesMap.put("B. Breakdown of expenses:", noticeData.getExpensesContributions());
    mgtFeesMap.put("C. Management Fee", noticeData.getManagementFeesContributions());
    mgtFeesMap.put(
        "D. Detailed breakdown of distributions received and offset against the Capital Contribution requested under this Drawdown Notice.",
        noticeData.getDistributions());
    mgtFeesMap.put("E. Capital Contribution", noticeData.getCapitalContribution());
    return mgtFeesMap;
  }

  public LinkedHashMap<String, Object> getNoticeBreakDownTableMap(NoticePdfDataDto noticeData, NumberFormat numberFormat) {
    LinkedHashMap<String, Object> breakDownTableMap = new LinkedHashMap<>();
    breakDownTableMap.put("Name of Limited Partner",
        noticeData.getInvestor() != null ? noticeData.getInvestor().getInvestorEntity().getName() : "");
    breakDownTableMap.put("Aggregate Fund Commitments as of today:",
        noticeData.getAggregateFundCommitmentsAsOfToday() != null
            ? numberFormat.format(noticeData.getAggregateFundCommitmentsAsOfToday())
            : "");
    breakDownTableMap.put("Aggregate Undrawn Commitments as of today:",
        noticeData.getAggregateUndrawnCommitmentsAsOfToday() != null
            ? numberFormat.format(noticeData.getAggregateUndrawnCommitmentsAsOfToday())
            : "");
    breakDownTableMap.put("Aggregate Undrawn Commitments following this Drawdown Notice:",
        noticeData.getAggregateUndrawnCommitmentsFollowingNotice() != null
            ? numberFormat.format(noticeData.getAggregateUndrawnCommitmentsFollowingNotice())
            : "");
    breakDownTableMap.put(
        "Limited Partner’s Commitment as a percentage of Aggregate Fund Commitments:",
        noticeData.getLimitedPartnersCommitment() != null
            ? numberFormat.format(noticeData.getLimitedPartnersCommitment())
            : "");
    breakDownTableMap.put("", "Amount");
    return breakDownTableMap;
  }

  public LinkedHashMap<String, Object> getDrawdownNoticeParagraphMap(NoticePdfDataDto noticeData, String issueDate) {
    LinkedHashMap<String, Object> paragraphMap = new LinkedHashMap<>();
    paragraphMap.put("Title", "Drawdown Notice");
    paragraphMap.put("SubTitle", noticeData.getFund().getName());
    paragraphMap.put("TitleDate", "Drawdown - " + issueDate);
    paragraphMap.put("Opening", noticeData.getOpening() != null
        ? "\n" + Jsoup.parse(noticeData.getOpening()).text()
        : "");
    paragraphMap.put("Presentation",
        noticeData.getPresentation() != null
            ? "\n" + Jsoup.parse(noticeData.getPresentation()).text()
            : "");
    paragraphMap.put("1. Date of Notice: ",
        noticeData.getDateOfNoticeDate() != null
            ? "\n" + Jsoup.parse(noticeData.getDateOfNoticeDate()).text()
            : "");
    paragraphMap.put("2. Date of Call Deadline:",
        noticeData.getDateOfCallDeadlineDate() != null
            ? "\n" + Jsoup.parse(noticeData.getDateOfCallDeadlineDate()).text()
            : "");
    paragraphMap.put("3. Total amount and purpose of the Capital Call",
        noticeData.getPurposeOpening() != null
            ? "\n" + Jsoup.parse(noticeData.getPurposeOpening()).text()
            : "");
    paragraphMap.put("Purpose",
        noticeData.getPurpose() != null
            ? "\n" + Jsoup.parse(noticeData.getPurpose()).text()
            : "");

    paragraphMap.put("Remark",
        noticeData.getAfterPurpose() != null
            ? Jsoup.parse(noticeData.getAfterPurpose()).text()
            : "");
    paragraphMap.put("Breakdown of Capital Account: ", null);

    paragraphMap.put("4. Account Details:", """
        
        Please transfer the requested amount (in whole) to the following account for receipt (in good funds) on or prior to the Deadline Date:""");
    paragraphMap.put("5. Contact:",
        noticeData.getContacts() != null ? Jsoup.parse(noticeData.getContacts()).text()
            : "");
    org.jsoup.nodes.Document parsedElements = Jsoup.parse("Oumaima");
    parsedElements.outputSettings(
        new org.jsoup.nodes.Document.OutputSettings().prettyPrint(false));
    parsedElements.select("br").append("\\n");
    parsedElements.select("p").prepend("\\n\\n");
    String htmlContent = parsedElements.html().replaceAll("\\\\n", "\n");
    htmlContent = htmlContent.replace("&nbsp;", " ");
    String representation = Jsoup.clean(htmlContent, "", Safelist.none(),
        new org.jsoup.nodes.Document.OutputSettings().prettyPrint(false));
    paragraphMap.put("6. Representations:",
        noticeData.getRepresentation() != null
            ? representation
            : "");
    paragraphMap.put("7.Signature:", "\n Issued on " + issueDate + " by:");
    paragraphMap.put("signatureContact", noticeData.getSignatures());
    return paragraphMap;
  }

  public DocumentDto getDistributionDocument(NoticePdfDataDto noticeData) {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = uploadPath + uniqueName + ".pdf";
    // if notice id not null
    PdfWriter writer;
    SimpleDateFormat formatNowYear = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_DASHED);
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);
    List<PdfParagraph> parags = new ArrayList<PdfParagraph>();
    try {
      // Creating File
      writer = new PdfWriter(filePath);
      PdfDocument pdfDoc = new PdfDocument(writer);
      pdfDoc.addNewPage();
      com.itextpdf.layout.Document document = new com.itextpdf.layout.Document(pdfDoc, PageSize.A4,
          false);
      document.setCharacterSpacing(1f);

      String issueDate = formatNowYear.format(noticeData.getIssueDate());
      LinkedHashMap<String, Object> paragraphMap = getDistributionNoticeParagraphMap(noticeData, issueDate);
      parags = pdfGeneratorService.createNoticePdfParagraphs(paragraphMap);

      LinkedHashMap<String, Object> breakDownTableMap = getBreakdownDistributionBreakDownTableMap(noticeData, numberFormat);
      Table breakdownTable = pdfGeneratorService.createNoticeTable(breakDownTableMap,
          "breakdownDistribution");

      LinkedHashMap<String, Object> distributionTableMap = getNoticeDistributionTableMap(noticeData);

      Table distributionTable = pdfGeneratorService.createNoticeTable(distributionTableMap,
          "distributionTable");
      /***************************/

      // constructing file
      for (PdfParagraph parag : parags) {
        document.add(parag);
        if (parags.indexOf(parag) == 7) {
          document.add(distributionTable);
        }
        if (parags.indexOf(parag) == 8) {
          document.add(breakdownTable);
        }
      }
      Paragraph header = new Paragraph(
          noticeData.getInvestor().getInvestorEntity().getName() + "-" + issueDate)
          .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA)).setFontSize(8);

      for (int i = 1; i <= pdfDoc.getNumberOfPages(); i++) {
        Rectangle pageSize = pdfDoc.getPage(i).getPageSize();
        float x = pageSize.getWidth() / 2;
        float y = pageSize.getBottom() + 20;
        document.showTextAligned(header, x, y, i, TextAlignment.CENTER, VerticalAlignment.BOTTOM,
            0);
      }
      document.close();
    } catch (FileNotFoundException e1) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e1);
    } catch (IOException e) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e);
    }
    Document documentToSave = new Document("NoticeDocument.pdf", uniqueName + ".pdf", filePath);
    return documentMapper.documentToDocumentDto(documentRepository.save(documentToSave));
  }

  public LinkedHashMap<String, Object> getBreakdownDistributionBreakDownTableMap(NoticePdfDataDto noticeData, NumberFormat numberFormat) {
    LinkedHashMap<String, Object> breakDownTableMap = new LinkedHashMap<>();
    breakDownTableMap.put("Name of Investor:", noticeData.getInvestor().getInvestorEntity().getName());
    breakDownTableMap.put("Total Commitments as of today:",
        noticeData.getAggregateFundCommitmentsAsOfToday() != null
            ? numberFormat.format(noticeData.getAggregateFundCommitmentsAsOfToday())
            : "");
    breakDownTableMap.put("Investor’s Commitment as a percentage of Total Commitments:",
        noticeData.getInvestorsCommitmentAsPercentageOfAggregateFundCommitments() != null
            ? numberFormat
            .format(noticeData.getInvestorsCommitmentAsPercentageOfAggregateFundCommitments())
            : "");
    return breakDownTableMap;
  }

  public LinkedHashMap<String, Object> getDistributionNoticeParagraphMap(NoticePdfDataDto noticeData, String issueDate) {
    LinkedHashMap<String, Object> paragraphMap = new LinkedHashMap<>();
    paragraphMap.put("Title", "Distribution Notice");
    paragraphMap.put("SubTitle", noticeData.getFund().getName());
    paragraphMap.put("TitleDate", "Distribution - " + issueDate);
    paragraphMap.put("Opening", noticeData.getOpening() != null
        ? "\n" + Jsoup.parse(noticeData.getOpening()).text()
        : "");
    paragraphMap.put("Presentation",
        noticeData.getPresentation() != null
            ? Jsoup.parse(noticeData.getPresentation()).text()
            : "");
    paragraphMap.put("1. Date of Notice: ",
        noticeData.getDateOfNoticeDate() != null
            ? "\n" + Jsoup.parse(noticeData.getDateOfNoticeDate()).text()
            : "");
    paragraphMap.put("2. Total amount and purpose of the Distribution",
        noticeData.getPurpose() != null
            ? "\n" + Jsoup.parse(noticeData.getPurposeOpening()).text()
            : "");
    paragraphMap.put("Purpose",
        noticeData.getPurpose() != null
            ? "\n" + Jsoup.parse(noticeData.getPurpose()).text()
            : "");
    paragraphMap.put("Breakdown of Capital Account: ", null);
    paragraphMap.put("3.Contact:",
        noticeData.getContacts() != null ? Jsoup.parse(noticeData.getContacts()).text()
            : "");
    paragraphMap.put("4.Signature:", "\n Issued on " + issueDate + " by:");
    paragraphMap.put("signatureContact", noticeData.getSignatures());
    return paragraphMap;
  }

  public LinkedHashMap<String, Object> getNoticeDistributionTableMap(NoticePdfDataDto noticeData) {
    LinkedHashMap<String, Object> distributionTableMap = new LinkedHashMap<>();
    distributionTableMap.put("", "Header");
    distributionTableMap.put("Total Distribution", "Header");
    distributionTableMap.put("Investor’s pro rata share in €", "Header");
    distributionTableMap.put("Investor’s pro rata share in %", "Header");
    distributionTableMap.put("distribution", noticeData.getDistributions());
    return distributionTableMap;
  }
}
