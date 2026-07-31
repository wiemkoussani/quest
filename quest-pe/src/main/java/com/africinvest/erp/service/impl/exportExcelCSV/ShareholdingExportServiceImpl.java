package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.SPVMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.shareholding.Shareholding;
import com.africinvest.erp.domain.shareholding.ShareholdingSPV;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.shareholding.*;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ShareholdingEventTypeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.Company.ICompanyShareholdingService;
import com.africinvest.erp.service.exportExcelCSV.IShareholdingExportService;
import com.africinvest.erp.service.shareholding.IShareholdingService;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ShareholdingExportServiceImpl implements IShareholdingExportService {

  private static final int colEndIndex = 100;
  private static final int rowEndIndex = 100;
  private final static int firstShareholderIndex = 12;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final DocumentRepository documentRepository;
  private final ICompanyShareholdingService companyShareholdingService;
  private final DealRepository dealRepository;
  private final SPVMapper spvMapper;
  private final SPVRepository spvRepository;
  private final IShareholdingService shareholdingService;
  private final IAfricinvestEntityService africinvestEntityService;
  private final CompanyRepository companyRepository;
  private final CompanyMapper companyMapper;
  private final DocumentMapper documentMapper;
  @Value("${application.temporaryFileImport}")
  private String exportPath;
  private SortedMap<Date, List<ShareholderDto>> shareholdingByDate = new TreeMap<>();

  public DocumentDto constructShareholdingRecords(
      SortedMap<Date, List<ShareholderDto>> shareholdingByDate,
      ShareholdingStatsDto shareholdingStat) {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xlsx";

    XSSFWorkbook wbObj = new XSSFWorkbook();
    String[] headers = new String[]{"Name", "Shareholding type", "Date", "Nb of shares", "Hold",
        "Expected", "Vote rights number"};
    DateFormat dateFormatTitle = new SimpleDateFormat("dd-M-yyyy");
    DateFormat dateFormat = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);

    XSSFCellStyle boldGreyStyle = wbObj.createCellStyle();
    XSSFFont greyFont = wbObj.createFont();
    greyFont.setBold(true);
    greyFont.setColor(IndexedColors.BLACK.getIndex());
    boldGreyStyle.setFont(greyFont);
    boldGreyStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
    for (Date date : shareholdingByDate.keySet()) {
      Double totalSharesCount = 0.0;
      Double totalSharesNbStat = 0.0;
      XSSFSheet sheet = wbObj.createSheet(dateFormatTitle.format(date));
      XSSFRow rowHeader = sheet.createRow(0);

      for (int rn = 0; rn < headers.length; rn++) {
        rowHeader.createCell(rn).setCellValue(headers[rn]);
        sheet.setColumnWidth(rn, 6000);
      }
      sheet.setColumnWidth(0, 7000);
      int row = 0;
      for (ShareholderDto shareholder : shareholdingByDate.get(date)) {
        totalSharesCount += shareholder.getSharesCount();
      }
      totalSharesNbStat = shareholdingStat.getTotalNbOfShares();
      for (ShareholderDto shareholder : shareholdingByDate.get(date)) {
        row++;
        XSSFRow rowObj = sheet.createRow(row);
        String shareholderDate = dateFormat.format(shareholder.getDate());
        shareholder.setShareholder(
            shareholder.getShareholder() != null && shareholder.getShareholder().getId() == 0 ? null
                : shareholder.getShareholder());
        shareholder.setHold(
            Math.round(shareholder.getSharesCount() / totalSharesNbStat * 100 * 100) / 100d);
        rowObj.createCell(0).setCellValue(shareholder.getShareholder() == null ? "Other shareholder"
            : shareholder.getShareholder().getName());
        rowObj.createCell(1).setCellValue(shareholder.getType().getValue());
        rowObj.createCell(2).setCellValue(shareholderDate == null ? "-" : shareholderDate);
        rowObj.createCell(3).setCellValue(shareholder.getSharesCount());
        rowObj.createCell(4).setCellValue(shareholder.getHold() + "%");
        rowObj.createCell(5).setCellValue(shareholder.getExpected());
        rowObj.createCell(6).setCellValue(shareholder.getVoteRightNumber());
        int subRow = row;
        for (ShareholderDto subShareholder : getOrdredSpvShareholdersByShareholding(shareholder)) {
          subRow = addShareholderRecord(shareholder, subShareholder, subRow, sheet, dateFormat);
        }
        row += getOrdredSpvShareholdersByShareholding(shareholder).size();
      }
      row++;
      XSSFRow rowObj = sheet.createRow(row);
      double totalHold = shareholdingStat.getTotalNbOfShares() > 0
          ? Math.round(totalSharesCount / totalSharesNbStat * 100 * 100) / 100d
          : 0d;
      rowObj.createCell(0).setCellValue("");
      rowObj.createCell(1).setCellValue("");
      rowObj.createCell(2).setCellValue("");
      XSSFCell totalSharesCell = rowObj.createCell(3);
      totalSharesCell.setCellValue(totalSharesCount);
      totalSharesCell.setCellStyle(boldGreyStyle);
      XSSFCell totalHoldCell = rowObj.createCell(4);
      totalHoldCell.setCellValue(totalHold + "%");
      totalHoldCell.setCellStyle(boldGreyStyle);
      rowObj.createCell(5).setCellValue("");
    }
    return createFile(filePath, wbObj, "exportShareholding.xlsx", uniqueName);
  }

  public int addShareholderRecord(ShareholderDto shareholder, ShareholderDto subShareholder, int subRow, XSSFSheet sheet,
      DateFormat dateFormat) {
    String shareholderDate;
    subRow++;
    XSSFRow subObj = sheet.createRow(subRow);
    shareholderDate = dateFormat.format(subShareholder.getDate());
    String name = subShareholder.getShareholder() == null ? "Other shareholder"
        : subShareholder.getShareholder().getName();
    subObj.createCell(0).setCellValue(shareholder.getShareholder().getName() + " : " + name);
    subObj.createCell(1).setCellValue(subShareholder.getType().getValue());
    subObj.createCell(2).setCellValue(shareholderDate == null ? "-" : shareholderDate);
    subObj.createCell(3).setCellValue(subShareholder.getSharesCount());
    subObj.createCell(4)
        .setCellValue(Math.round(subShareholder.getSharesCount()
            / shareholder.getTotalSubShareholdersSharesCount() * shareholder.getHold() * 100)
            / 100d + "%");
    subObj.createCell(5).setCellValue(subShareholder.getExpected());
    return subRow;
  }

  public DocumentDto exportShareholdingByDeal(HttpServletRequest request,
      HttpServletResponse response, Long dealId)
      throws DocumentNotFoundException, DealNotFoundException, CompanyNotFoundException {
    DocumentDto documentDto = new DocumentDto();
    HashMap<Long, Date> shareholderIdToRecentDate = new HashMap<>();
    HashMap<Long, ShareholderDto> shareholderToShareholding = new HashMap<>();
    shareholdingByDate.clear();
    List<ShareholderDto> shareholders = getCompanyShareholders(dealId);
    ShareholdingStatsDto shareholdingStat = companyShareholdingService.getCompanyShareholdingStats(
        dealId, null);
    for (Date filtredDate : shareholdingByDate.keySet()) {
      for (ShareholderDto shareholding : shareholders) {
        if (shareholding.getDate() == filtredDate.getTime()
            || shareholding.getDate() < filtredDate.getTime()) {
          if (shareholding.getShareholder() == null) {
            shareholding.setShareholder(new AfricinvestEntityDto());
            shareholding.getShareholder().setId(0L);
          }
          if (shareholderIdToRecentDate.containsKey(shareholding.getShareholder().getId())) {
            if (shareholding.getDate() > shareholderIdToRecentDate
                .get(shareholding.getShareholder().getId()).getTime()) {
              shareholderIdToRecentDate.put(shareholding.getShareholder().getId(),
                  new Date(shareholding.getDate()));
              shareholderToShareholding.put(shareholding.getShareholder().getId(), shareholding);
            }
          } else {
            shareholderIdToRecentDate.put(shareholding.getShareholder().getId(),
                new Date(shareholding.getDate()));
            shareholderToShareholding.put(shareholding.getShareholder().getId(), shareholding);
          }
        }
      }
      shareholdingByDate.put(filtredDate, new ArrayList(shareholderToShareholding.values()));
    }
    return constructShareholdingRecords(shareholdingByDate, shareholdingStat);
  }

  public List<ShareholderDto> getOrdredSpvShareholdersByShareholding(ShareholderDto shareholdingdto) {
    Shareholding shareholding = companyMapper.shareholderDtoToShareholder(shareholdingdto);
    return companyShareholdingService.getOrdredSpvShareholdersByShareholding(shareholding);
  }

  public List<ShareholderDto> getCompanyShareholders(Long id)
      throws DealNotFoundException, CompanyNotFoundException {
    List<ShareholderDto> shareholderDtos = new ArrayList<>();
    Deal deal = dealRepository.findById(id).orElse(null);
    if (deal == null) {
      throw new DealNotFoundException();
    } else {
      if (deal.getCompany() == null) {
        throw new CompanyNotFoundException();
      } else {
        ShareholderDto shareholderDto;
        for (Shareholding shareholding : deal.getCompany().getShareholdings()) {
          if (!shareholdingByDate.containsKey(shareholding.getDate())) {
            shareholdingByDate.put(shareholding.getDate(), new ArrayList<>());
          }
          shareholderDto = companyMapper.shareholdingToShareHolderDto(shareholding);
          if (shareholding.getShareholder() != null
              && AfricinvestEntityEnumType.SPV.equals(shareholding.getShareholder().getType())) {
            List<ShareholdingSPV> subShareholding = spvRepository
                .findById(shareholding.getShareholder().getId()).orElse(null).getShareholdingsSPV();
            shareholderDto.setTotalSubShareholdersSharesCount(0d);
            double totalSharesCount = 0d;
            for (ShareholdingSPV shareholdingSpv : subShareholding) {
              if (shareholdingSpv.getDate().getTime() <= shareholding.getDate().getTime()) {
                shareholderDto.getSubSpvShareholders()
                    .add(spvMapper.shareholdingSPVToShareHolderDto(shareholdingSpv));
                totalSharesCount += shareholdingSpv.getSharesCount();
              }
            }
            shareholderDto.setTotalSubShareholdersSharesCount(totalSharesCount);
          }
          shareholderDtos.add(shareholderDto);
        }
      }
    }
    return shareholderDtos;
  }

  public DocumentDto getCapTableDocument(Long dealId, AfricinvestEntityEnumType entityType,
      boolean isLastEventOnly, String fundName, String companyName, String name)
      throws DealNotFoundException, CompanyNotFoundException {
    ShareholdingTableDto shareholdingTableDto = shareholdingService.getEntityShareholding(dealId,
        null, entityType, false, name);
    CaptableSheet captableSheet = getCaptableSheet(fundName,
        companyName, shareholdingTableDto);
    /* content */
    for (ShareholdingEventDto eventDto : shareholdingTableDto.getEvents()) {
      addShareholdingEvent(eventDto, captableSheet, shareholdingTableDto);
    }
    return createFile(captableSheet.filePath(), captableSheet.wb(), "capTable", captableSheet.uniqueName());
  }

  public DocumentDto createFile(String path, XSSFWorkbook sheet, String name, String uniqueName) {
    DocumentDto documentDto = null;
    try {
      FileOutputStream fileOut = new FileOutputStream(path);
      sheet.write(fileOut);
      fileOut.flush();
      fileOut.close();
      Document document = new Document(name, uniqueName + ".xlsx", path);
      documentDto = documentMapper.documentToDocumentDto(documentRepository.save(document));
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  public void addShareholdingEvent(ShareholdingEventDto eventDto, CaptableSheet captableSheet, ShareholdingTableDto shareholdingTableDto) {
    updateEventDateHeaderRow(eventDto, captableSheet, shareholdingTableDto);
    updateHeaderRow(eventDto, captableSheet, shareholdingTableDto);
    for (ShareholderDto2 shareholder : shareholdingTableDto.getShareholders()) {
      addShareholdingEventShareholdingRecord(eventDto, captableSheet, shareholdingTableDto, shareholder);
    }
    updateTotalRow(eventDto, captableSheet, shareholdingTableDto);
    updateAmountRow(eventDto, captableSheet, shareholdingTableDto);
    updateInvestmentStatsTitleRow(eventDto, captableSheet, shareholdingTableDto);
    updatePreEventRow(eventDto, captableSheet, shareholdingTableDto);
    updatePostEventRow(eventDto, captableSheet, shareholdingTableDto);
    addTotalSharesPostEventCell(eventDto, captableSheet, shareholdingTableDto);
  }

  private void updateHeaderRow(ShareholdingEventDto eventDto, CaptableSheet captableSheet, ShareholdingTableDto shareholdingTableDto) {
    XSSFCell cell2 = captableSheet.headerRow().createCell(
        1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    cell2.setCellValue("Shares");
    cell2.setCellStyle(captableSheet.headerStyle2());
    captableSheet.sheet().addMergedRegion(
        new CellRangeAddress(5, 5, 1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3,
            shareholdingTableDto.getEvents().indexOf(eventDto) * 3 + 2));
    XSSFCell cell3 = captableSheet.headerRow().createCell(
        3 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    cell3.setCellValue("%");
    cell3.setCellStyle(captableSheet.headerStyle2());
  }

  private void updateEventDateHeaderRow(ShareholdingEventDto eventDto, CaptableSheet captableSheet,
      ShareholdingTableDto shareholdingTableDto) {
    XSSFCell eventTypeCell = captableSheet.eventDateHeaderRow()
        .createCell(1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    eventTypeCell.setCellValue(
        eventTypeEnumToLabel(eventDto.getEventType()) + "  " + captableSheet.format().format(eventDto.getDate()));
    captableSheet.sheet().addMergedRegion(
        new CellRangeAddress(4, 4, 1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3,
            shareholdingTableDto.getEvents().indexOf(eventDto) * 3 + 3));
    eventTypeCell.setCellStyle(captableSheet.headerStyle());
  }

  private void updateAmountRow(ShareholdingEventDto eventDto, CaptableSheet captableSheet, ShareholdingTableDto shareholdingTableDto) {
    XSSFCell amountCell = captableSheet.amountRow().createCell(
        1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    amountCell.setCellValue(captableSheet.df().format(eventDto.getAmount()));
    captableSheet.sheet().addMergedRegion(new CellRangeAddress(shareholdingTableDto.getShareholders().size() + 7,
        shareholdingTableDto.getShareholders().size() + 7,
        1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3,
        shareholdingTableDto.getEvents().indexOf(eventDto) * 3 + 3));
  }

  private void updatePostEventRow(ShareholdingEventDto eventDto, CaptableSheet captableSheet, ShareholdingTableDto shareholdingTableDto) {
    XSSFCell investmentValuationPostEventCell = captableSheet.postEventRow()
        .createCell(1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    investmentValuationPostEventCell.setCellValue(
        captableSheet.df().format(eventDto.getPostInvestmentValuation()));
    captableSheet.sheet().addMergedRegion(new CellRangeAddress(shareholdingTableDto.getShareholders().size() + 10,
        shareholdingTableDto.getShareholders().size() + 11,
        1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3,
        1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3));
    XSSFCell priceSharePostEventCell = captableSheet.postEventRow()
        .createCell(2 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    priceSharePostEventCell.setCellValue(captableSheet.df().format(eventDto.getPostSharePrice()));
    captableSheet.sheet().addMergedRegion(new CellRangeAddress(shareholdingTableDto.getShareholders().size() + 10,
        shareholdingTableDto.getShareholders().size() + 11,
        2 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3,
        shareholdingTableDto.getEvents().indexOf(eventDto) * 3 + 2));
  }

  private void updateInvestmentStatsTitleRow(ShareholdingEventDto eventDto, CaptableSheet captableSheet,
      ShareholdingTableDto shareholdingTableDto) {
    XSSFCell investmentValuationCell = captableSheet.investmentStatsTitleRow()
        .createCell(1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    investmentValuationCell.setCellValue("Investment Valuation");
    investmentValuationCell.setCellStyle(captableSheet.headerStyle2());
    captableSheet.sheet().setColumnWidth(1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3, 3300);
    XSSFCell priceShareCell = captableSheet.investmentStatsTitleRow()
        .createCell(2 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    priceShareCell.setCellValue("Price/Share");
    priceShareCell.setCellStyle(captableSheet.headerStyle2());
    captableSheet.sheet().setColumnWidth(2 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3, 3000);
    XSSFCell totalSharesCell = captableSheet.investmentStatsTitleRow()
        .createCell(3 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    totalSharesCell.setCellValue("Total Shares");
    totalSharesCell.setCellStyle(captableSheet.headerStyle2());
    captableSheet.sheet().setColumnWidth(3 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3, 4000);
  }

  private void updateTotalRow(ShareholdingEventDto eventDto, CaptableSheet captableSheet, ShareholdingTableDto shareholdingTableDto) {
    XSSFCell cell4 = captableSheet.totalRow().createCell(
        1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    cell4.setCellValue(captableSheet.df().format(eventDto.getTotalShares()));
    captableSheet.sheet().addMergedRegion(new CellRangeAddress(shareholdingTableDto.getShareholders().size() + 6,
        shareholdingTableDto.getShareholders().size() + 6,
        1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3,
        shareholdingTableDto.getEvents().indexOf(eventDto) * 3 + 2));
    cell4.setCellStyle(captableSheet.headerStyle2());
    XSSFCell cell5 = captableSheet.totalRow().createCell(
        3 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    cell5.setCellValue(eventDto.getTotalSharesPercentage() / 100);
    cell5.setCellStyle(captableSheet.percentageCellStyle());
  }

  private void updatePreEventRow(ShareholdingEventDto eventDto, CaptableSheet captableSheet, ShareholdingTableDto shareholdingTableDto) {
    XSSFCell investmentValuationPreEventCell = captableSheet.preEventRow()
        .createCell(1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    if (eventDto.getPreInvestmentValuation() == null) {
      investmentValuationPreEventCell.setCellValue("-");
    } else {
      investmentValuationPreEventCell.setCellValue(
          captableSheet.df().format(eventDto.getPreInvestmentValuation()));
    }
    XSSFCell priceSharePreEventCell = captableSheet.preEventRow()
        .createCell(2 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    if (eventDto.getPreSharePrice() == null) {
      priceSharePreEventCell.setCellValue("-");
    } else {
      priceSharePreEventCell.setCellValue(captableSheet.df().format(eventDto.getPreSharePrice()));
    }
    XSSFCell totalSharesPreEventCell = captableSheet.preEventRow()
        .createCell(3 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    if (eventDto.getPreTotalShares() == null) {
      totalSharesPreEventCell.setCellValue("-");
    } else {
      totalSharesPreEventCell.setCellValue(captableSheet.df().format(eventDto.getPreTotalShares()));
    }
  }

  public void addTotalSharesPostEventCell(ShareholdingEventDto eventDto, CaptableSheet captableSheet,
      ShareholdingTableDto shareholdingTableDto
  ) {
    Formatter formatter = new Formatter();
    XSSFCell totalSharesPostEventCell = captableSheet.postEventRow()
        .createCell(3 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    String newShareIssued = formatter.format(Locale.US, "%,.2f", eventDto.getPostTotalShares()).toString();
    captableSheet.sheet().addMergedRegion(new CellRangeAddress(shareholdingTableDto.getShareholders().size() + 10,
        shareholdingTableDto.getShareholders().size() + 11,
        3 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3,
        shareholdingTableDto.getEvents().indexOf(eventDto) * 3 + 3));
    if (eventDto.getNewShareIssued() != null && eventDto.getNewShareIssued() != 0) {
      formatter = new Formatter();
      if (eventDto.getNewShareIssued() < 0) {
        newShareIssued = newShareIssued + "\n (-"
            + formatter.format(Locale.US, "%,.2f", eventDto.getNewShareIssued()).toString() + ")";
      } else {
        newShareIssued = newShareIssued + "\n (+"
            + formatter.format(Locale.US, "%,.2f", eventDto.getNewShareIssued()).toString() + ")";
      }
    }
    totalSharesPostEventCell.setCellValue(newShareIssued);
    totalSharesPostEventCell.setCellStyle(captableSheet.wrapTextStyle());
  }

  public void addShareholdingEventShareholdingRecord(ShareholdingEventDto eventDto, CaptableSheet captableSheet,
      ShareholdingTableDto shareholdingTableDto,
      ShareholderDto2 shareholder) {
    ShareholdingRecordDto shareholdingRecordDto = eventDto.getShareholdingRecords().stream()
        .filter(s -> s.getShareholder().getShareholderInfo().getId().equals(shareholder.getShareholderInfo().getId()))
        .collect(Collectors.toList()).get(0);
    XSSFCell cell4 = captableSheet.sheet().getRow(6 + shareholdingTableDto.getShareholders().indexOf(shareholder))
        .createCell(1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    cell4.setCellValue(captableSheet.df().format(shareholdingRecordDto.getNumberOfShares()));
    captableSheet.sheet().addMergedRegion(
        new CellRangeAddress(6 + shareholdingTableDto.getShareholders().indexOf(shareholder),
            6 + shareholdingTableDto.getShareholders().indexOf(shareholder),
            1 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3,
            shareholdingTableDto.getEvents().indexOf(eventDto) * 3 + 2));
    XSSFCell cell5 = captableSheet.sheet().getRow(6 + shareholdingTableDto.getShareholders().indexOf(shareholder))
        .createCell(3 + shareholdingTableDto.getEvents().indexOf(eventDto) * 3);
    cell5.setCellValue(shareholdingRecordDto.getSharesPercentage() / 100);
    cell5.setCellStyle(captableSheet.percentageCellStyle2());
  }

  public CaptableSheet getCaptableSheet(String fundName, String companyName, ShareholdingTableDto shareholdingTableDto) {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xlsx";
    String sheetName = "capTable";
    SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    XSSFWorkbook wb = new XSSFWorkbook();
    XSSFSheet sheet = wb.createSheet(sheetName);
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
    String title = companyName + "_" + fundName;
    CellStyle sheetTitleStyle = createStyle(wb, HSSFColor.LIGHT_YELLOW.index);
    CellStyle percentageCellStyle = createStyleWithBorder(wb, HSSFColor.LIGHT_CORNFLOWER_BLUE.index);
    CellStyle percentageCellStyle2 = createStyleWithBorder(wb, HSSFColor.WHITE.index);
    percentageCellStyle.setDataFormat(wb.createDataFormat().getFormat("0.00%"));
    percentageCellStyle2.setDataFormat(wb.createDataFormat().getFormat("0.00%"));
    CellStyle headerStyle = createStyleWithBorder(wb, HSSFColor.CORNFLOWER_BLUE.index);
    CellStyle headerStyle2 = createStyleWithBorder(wb, HSSFColor.LIGHT_CORNFLOWER_BLUE.index);
    CellStyle wrapTextStyle = wb.createCellStyle();
    wrapTextStyle.setWrapText(true);
    sheet.setColumnWidth(0, 5000);
    XSSFRow row1 = sheet.createRow(0);
    XSSFCell fundNameCell = row1.createCell(0);
    fundNameCell.setCellValue(title);
    fundNameCell.setCellStyle(sheetTitleStyle);
    XSSFRow row2 = sheet.createRow(1);
    XSSFCell dateCell = row2.createCell(0);
    dateCell.setCellValue("Date : " + format.format(new Date()));
    dateCell.setCellStyle(sheetTitleStyle);
    XSSFRow row3 = sheet.createRow(2);
    XSSFCell sheetTitleCell = row3.createCell(0);
    sheetTitleCell.setCellValue("CapTable details");
    sheetTitleCell.setCellStyle(sheetTitleStyle);
    /* Shareholder names */
    XSSFRow eventDateHeaderRow = sheet.createRow(4);
    XSSFRow headerRow = sheet.createRow(5);
    XSSFCell shareholderHeaderCell = headerRow.createCell(0);
    shareholderHeaderCell.setCellValue(" Shareholders ");
    shareholderHeaderCell.setCellStyle(headerStyle);
    for (ShareholderDto2 shareholderDto : shareholdingTableDto.getShareholders()) {
      XSSFRow row = sheet.createRow(shareholdingTableDto.getShareholders().indexOf(shareholderDto) + 6);
      XSSFCell cell = row.createCell(0);
      cell.setCellValue(shareholderDto.getShareholderInfo().getName());
    }
    XSSFRow totalRow = sheet.createRow(shareholdingTableDto.getShareholders().size() + 6);
    XSSFCell totalTitleCell = totalRow.createCell(0);
    totalTitleCell.setCellValue(" Total ");
    totalTitleCell.setCellStyle(headerStyle2);
    XSSFRow amountRow = sheet.createRow(shareholdingTableDto.getShareholders().size() + 7);
    XSSFCell amountTitleCell = amountRow.createCell(0);
    amountTitleCell.setCellValue(" Amount ");
    XSSFRow investmentStatsTitleRow = sheet.createRow(
        shareholdingTableDto.getShareholders().size() + 8);
    XSSFCell investmentStatsTitleCell = investmentStatsTitleRow.createCell(0);
    investmentStatsTitleCell.setCellValue(" Investment Stats ");
    investmentStatsTitleCell.setCellStyle(headerStyle);
    XSSFRow preEventRow = sheet.createRow(shareholdingTableDto.getShareholders().size() + 9);
    XSSFCell PreEventTitleCell = preEventRow.createCell(0);
    PreEventTitleCell.setCellValue(" Pre-event ");
    XSSFRow postEventRow = sheet.createRow(shareholdingTableDto.getShareholders().size() + 10);
    XSSFCell postEventTitleCell = postEventRow.createCell(0);
    postEventTitleCell.setCellValue(" Post-event ");
    sheet.addMergedRegion(new CellRangeAddress(shareholdingTableDto.getShareholders().size() + 10,
        shareholdingTableDto.getShareholders().size() + 11, 0, 0));
    sheet.createRow(shareholdingTableDto.getShareholders().size() + 11);
    CaptableSheet captableSheet = new CaptableSheet(uniqueName, filePath, format, wb, sheet, df, percentageCellStyle, percentageCellStyle2,
        headerStyle,
        headerStyle2, wrapTextStyle, eventDateHeaderRow, headerRow, totalRow, amountRow, investmentStatsTitleRow, preEventRow,
        postEventRow);
    return captableSheet;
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

  public String eventTypeEnumToLabel(ShareholdingEventTypeEnum event) {
    switch (event) {
      case TRANSFER:
        return "Shares transfer";
      case SPLIT:
        return "Shares split";
      case STOCK:
        return "Existing structure";
      case CASHOUT:
        return "Capital decrease";
      case CONVERSION:
        return "Capital increase - Conversion";
      case INCREASE:
        return "Capital increase – New Money";
      case INCORPORATION:
        return "Capital increase – Reserves";
      case ENTRY:
        return "Entry";
      case PRIOR_ENTRY:
        return "Prior Entry";
      default:
        return event.toString();
    }
  }

  @Override
  public DocumentDto exportTemplate() throws InterruptedException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xlsx";
    XSSFWorkbook workbook = new XSSFWorkbook();
    List<DataValidation> shareholderValidation = this.shareholderValidationSheet(workbook);
    XSSFSheet sheet = workbook.createSheet("Events");
    workbook.setActiveSheet(1);
    for (DataValidation validation : shareholderValidation) {
      sheet.addValidationData(validation);
    }
    sheet.createFreezePane(1, 0, 1, 0);
    sheet.setColumnWidth(0, 9000);
    Row row0 = sheet.createRow(0);
    row0.createCell(0).setCellValue("Shareholding Events");
    row0.getCell(0).setCellStyle(
        createCellStyle(204, 204, 204, workbook, HorizontalAlignment.RIGHT.getCode()));
    Row row1 = sheet.createRow(1);
    row1.createCell(0).setCellValue("Date (dd/mm/yyyy)");
    row1.getCell(0).setCellStyle(
        createCellStyle(204, 204, 204, workbook, HorizontalAlignment.RIGHT.getCode()));
    DataValidation eventTypeValidation = this.eventTypeValidation(sheet);
    sheet.addValidationData(eventTypeValidation);
    styleEventDate(workbook, sheet);
    XSSFCellStyle eventStyle = workbook.createCellStyle();
    eventStyle.setAlignment(HorizontalAlignment.CENTER);
    for (int c = 1; c <= colEndIndex; c++) {
      if (sheet.getRow(0).getCell(c) == null) {
        sheet.getRow(0).createCell(c);
      }
      sheet.getRow(0).getCell(c).setCellStyle(eventStyle);
    }
    setRowColor(128, 128, 128, 2, 0, colEndIndex, sheet, HorizontalAlignment.LEFT.getCode());
    int rowNum = this.addEventsParametersBlock(workbook, sheet);
    setRowColor(128, 128, 128, rowNum, 0, colEndIndex, sheet, HorizontalAlignment.LEFT.getCode());
    rowNum++;
    setRowColor(204, 204, 204, rowNum, 0, colEndIndex, sheet, HorizontalAlignment.CENTER.getCode());
    sheet.getRow(rowNum).getCell(0).setCellValue("Shareholders");
    for (int c = 1; c <= colEndIndex; c++) {
      sheet.getRow(rowNum).getCell(c).setCellValue("Event Parameters (Shares)");
    }
    rowNum++;
    CellStyle numberFormatting = workbook.createCellStyle();
    numberFormatting.setDataFormat(
        workbook.getCreationHelper().createDataFormat().getFormat("#,##0"));
    for (int r = rowNum; r <= rowEndIndex; r++) {
      for (int c = 1; c <= colEndIndex; c++) {
        if (sheet.getRow(r) == null) {
          sheet.createRow(r);
        }
        if (sheet.getRow(r).getCell(c) == null) {
          sheet.getRow(r).createCell(c);
        }
        sheet.getRow(r).getCell(c).setCellStyle(numberFormatting);
      }
    }
    return createFile(filePath, workbook, "Shareholders Import.xlsx", uniqueName);
  }

  private List<DataValidation> shareholderValidationSheet(XSSFWorkbook workbook) throws InterruptedException {
    List<DataValidation> validations = new ArrayList<>();
    CellRangeAddressList addressListFromTo = new CellRangeAddressList(6, 7, 1, colEndIndex);
    CellRangeAddressList addressListHolders = new CellRangeAddressList(firstShareholderIndex,
        rowEndIndex + firstShareholderIndex, 0, 0);
    List<AfricinvestEntityDto> dtoList = africinvestEntityService
        .getFoundInvestorsFundsCompaniesContactsUsersSPV("");
    XSSFSheet hiddenSheet = workbook.createSheet("hiddenSheet");
    hiddenSheet.setSelected(false);
    workbook.setSheetHidden(0, true);
    XSSFDataValidationHelper dvHelper = new XSSFDataValidationHelper(hiddenSheet);
    for (int i = 0; i < dtoList.size(); i++) {
      String shareholderName = dtoList.get(i).getName();
      XSSFRow row = hiddenSheet.createRow(i);
      XSSFCell cell = row.createCell(0);
      cell.setCellValue(shareholderName);
    }
    Name namedCell = workbook.createName();
    namedCell.setNameName("shareholdersName");
    namedCell.setRefersToFormula("hiddenSheet!$A$1:$A$" + dtoList.size());
    XSSFDataValidationConstraint dvConstraint = (XSSFDataValidationConstraint) dvHelper
        .createFormulaListConstraint("shareholdersName");
    DataValidation dataValidationFromTo = dvHelper.createValidation(dvConstraint,
        addressListFromTo);
    DataValidation dataValidationHolders = dvHelper.createValidation(dvConstraint,
        addressListHolders);
    dataValidationFromTo.setShowErrorBox(true);
    dataValidationHolders.setShowErrorBox(true);
    validations.add(dataValidationFromTo);
    validations.add(dataValidationHolders);
    int c = 1;
    int r = 0;
    for (String key : companyRepository.findAllByName()) {
      Row row = hiddenSheet.getRow(r);
      if (row == null) {
        row = hiddenSheet.createRow(r);
      }
      r++;
      row.createCell(c).setCellValue(key);
    }
    String colLetter = CellReference.convertNumToColString(c);
    Name namedRange = workbook.createName();
    namedRange.setNameName("company");
    String reference = "hiddenSheet!$" + colLetter + "$1:$" + colLetter + "$" + r;
    namedRange.setRefersToFormula(reference);
    workbook.setSheetHidden(0, true);
    workbook.setFirstVisibleTab(1);
    return validations;
  }

  private int addEventsParametersBlock(XSSFWorkbook workbook, Sheet sheet) {
    SheetConditionalFormatting sheetCF = sheet.getSheetConditionalFormatting();
//    create cell style
    XSSFCellStyle style = workbook.createCellStyle();
    style.setAlignment(HorizontalAlignment.RIGHT);
    style.setFillForegroundColor(new XSSFColor(new java.awt.Color(204, 204, 204)));
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    style.setBorderBottom(BorderStyle.THIN);
//    create parameters
    Map<String, String> parameters = new LinkedHashMap<>();
    parameters.put("Amount", "NOT(ISBLANK(B1))");
    parameters.put("Capital Stock", "NOT(ISBLANK(B1))");
    parameters.put("Comment", "NOT(ISBLANK(B1))");
    parameters.put("From", "B1 = \"Shares transfer\"");
    parameters.put("To", "B1 = \"Shares transfer\"");
    parameters.put("Shares Issued",
        "OR((B1 = \"Shares transfer\"),(B1 = \"Capital Increase - New Money\"),(B1 = \"Capital Increase - Conversion\"),(B1 = \"Capital Increase - Reserves\"))");
    parameters.put("Split Coefficient", "B1 = \"Shares split\"");
//    create parameter row
    int rowNum = 3;
    for (Entry<String, String> parameter : parameters.entrySet()) {
      this.createParameterRow(workbook, sheet, rowNum, parameter, sheetCF, style);
      rowNum++;
    }
    return rowNum;
  }

  private void createParameterRow(Workbook workbook, Sheet sheet, int rowNum,
      Entry<String, String> parameter, SheetConditionalFormatting sheetCF, CellStyle style) {
    Row row = sheet.createRow(rowNum);
    this.setRowColorFloatNumberFormatting(128, 128, 128, rowNum, 0, colEndIndex, sheet,
        HorizontalAlignment.RIGHT.getCode(), workbook.getCreationHelper());
    Cell amount = row.createCell(0);
    amount.setCellValue(parameter.getKey());
    amount.setCellStyle(style);
    ConditionalFormattingRule rule = sheetCF.createConditionalFormattingRule(parameter.getValue());
    PatternFormatting fill = rule.createPatternFormatting();
    fill.setFillBackgroundColor(IndexedColors.WHITE.index);
    CellRangeAddress[] regions = {new CellRangeAddress(rowNum, rowNum, 1, colEndIndex)};
    sheetCF.addConditionalFormatting(regions, rule);
  }

  private void styleEventDate(XSSFWorkbook workbook, Sheet sheet) {
    CellStyle cellStyle = workbook.createCellStyle();
    cellStyle.setDataFormat((short) 14);
    cellStyle.setAlignment(HorizontalAlignment.CENTER);
    cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
    for (int c = 1; c <= colEndIndex; c++) {
      Cell cell = sheet.getRow(1).createCell(c);
      cell.setCellStyle(cellStyle);
    }
  }

  private DataValidation eventTypeValidation(XSSFSheet sheet) {
    CellRangeAddressList addressList = new CellRangeAddressList(0, 0, 1, colEndIndex);
    XSSFDataValidationHelper dvHelper = new XSSFDataValidationHelper(sheet);
    XSSFDataValidationConstraint dvConstraint = (XSSFDataValidationConstraint) dvHelper
        .createExplicitListConstraint(
            new String[]{"Shares transfer", "Shares split", "Existing structure",
                "Capital decrease", "Capital Increase - Conversion", "Capital Increase - New Money",
                "Capital Increase - Reserves",});
    XSSFDataValidation dataValidation = (XSSFDataValidation) dvHelper.createValidation(dvConstraint,
        addressList);
    dataValidation.setShowErrorBox(true);
    return dataValidation;
  }

  @SuppressWarnings("Duplicates")
  private void setRowColor(int red, int green, int blue, int rowIndex, int colStartIndex,
      int colEndIndex,
      Sheet sheet, Short alignement) {
    Row row = sheet.getRow(rowIndex);
    if (row == null) {
      row = sheet.createRow(rowIndex);
    }
    for (int c = colStartIndex; c <= colEndIndex; c++) {
      row.createCell(c);
    }
    CellStyle style = createCellStyle(red, green, blue, (XSSFWorkbook) sheet.getWorkbook(),
        alignement);
    for (int c = colStartIndex; c < sheet.getRow(rowIndex).getLastCellNum(); c++) {
      sheet.getRow(rowIndex).getCell(c).setCellStyle(style);
      if (c != 0) {
        sheet.setColumnWidth(c, 14000);
      }
    }
  }

  @SuppressWarnings("Duplicates")
  private void setRowColorFloatNumberFormatting(int red, int green, int blue, int rowIndex,
      int colStartIndex, int colEndIndex, Sheet sheet, Short alignement,
      CreationHelper creationHelper) {
    Row row = sheet.getRow(rowIndex);
    if (row == null) {
      row = sheet.createRow(rowIndex);
    }
    for (int c = colStartIndex; c <= colEndIndex; c++) {
      row.createCell(c);
    }
    CellStyle style = createCellStyle(red, green, blue, (XSSFWorkbook) sheet.getWorkbook(),
        alignement);
    style.setDataFormat(creationHelper.createDataFormat().getFormat("#,##0.00"));
    for (int c = colStartIndex; c < sheet.getRow(rowIndex).getLastCellNum(); c++) {
      sheet.getRow(rowIndex).getCell(c).setCellStyle(style);
      if (c != 0) {
        sheet.setColumnWidth(c, 14000);
      }
    }
  }

  @SuppressWarnings("Duplicates")
  private XSSFCellStyle createCellStyle(int red, int green, int blue, XSSFWorkbook workbook,
      short alignement) {
    XSSFCellStyle cellStyle = workbook.createCellStyle();
    cellStyle.setFillForegroundColor(createColor(workbook, red, green, blue));
    cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    cellStyle.setAlignment(HorizontalAlignment.forInt(alignement));
    cellStyle.setBorderLeft(BorderStyle.THIN);
    cellStyle.setBorderRight(BorderStyle.THIN);
    cellStyle.setBorderBottom(BorderStyle.THIN);
    return cellStyle;
  }

  private XSSFColor createColor(XSSFWorkbook workbook, int red, int green, int blue) {
    return new XSSFColor(new java.awt.Color(red, green, blue));
  }

  private record CaptableSheet(String uniqueName, String filePath, SimpleDateFormat format, XSSFWorkbook wb, XSSFSheet sheet,
                               DecimalFormat df, CellStyle percentageCellStyle, CellStyle percentageCellStyle2, CellStyle headerStyle,
                               CellStyle headerStyle2, CellStyle wrapTextStyle, XSSFRow eventDateHeaderRow, XSSFRow headerRow,
                               XSSFRow totalRow, XSSFRow amountRow, XSSFRow investmentStatsTitleRow, XSSFRow preEventRow,
                               XSSFRow postEventRow) {

  }
}
