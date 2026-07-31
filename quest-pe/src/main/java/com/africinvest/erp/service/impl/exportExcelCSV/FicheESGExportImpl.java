package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.Enhancement;
import com.africinvest.erp.domain.deal.Incident;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.esg.*;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.esg.FicheESGDto;
import com.africinvest.erp.dto.esg.FicheESGParametersDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.esg.ESGActionPlanRepository;
import com.africinvest.erp.service.Parameter.IESGParameterService;
import com.africinvest.erp.service.exportExcelCSV.IFicheESGExportService;
import com.africinvest.utils.FileUtils;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FicheESGExportImpl implements IFicheESGExportService {

  public static final int DEFAULT_FONT_SIZE = 8;
  public static final int ROW_HEIGHT_DEFAULT = 500;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final DocumentRepository documentRepository;
  private final IESGParameterService iesgParameterService;
  private final DealRepository dealRepository;
  private final ESGActionPlanRepository esgActionPlanRepository;
  private final DocumentMapper documentMapper;
  XSSFSheet sheet;
  CellStyle ficheHeaderStyle;
  CellStyle blueHeaderStyle;
  CellStyle dataCellStyle;
  Font blackFont;
  Font whiteFont;
  Font redFont;
  DateFormat dateFormat;
  XSSFColor blue;
  XSSFWorkbook wbObj;
  @Value("${application.temporaryFileImport}")
  private String exportPath;

  public DocumentDto constructFicheESGRecords(FicheESG ficheEsg,
      FicheESGParametersDto ficheParameters,
      List<ESGActionPlan> actionPlans) throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xlsx";
    blue = new XSSFColor(new java.awt.Color(74, 77, 114));
    wbObj = new XSSFWorkbook();
    createFonts();
    createHeadersStyle();
    dateFormat = new SimpleDateFormat("dd MMMM yyyy");

    sheet = wbObj.createSheet("company");
    sheet.setDisplayGridlines(false);
    for (int i = 0; i < 20; i++) {
      sheet.setColumnWidth(i, 5000);
    }
    createFicheESGTable(ficheEsg, ficheParameters);
    createRiskRatingTable(ficheEsg.getRiskRatings(), ficheEsg.getCertifications());
    createActionPlanTable(actionPlans);
    createEnhancementImprovementTable(ficheEsg.getEnhancements());
    createIncidentTable(ficheEsg.getIncidents());

    FileOutputStream fileOut = new FileOutputStream(filePath);
    wbObj.write(fileOut);
    fileOut.flush();
    fileOut.close();
    Document document = new Document("exportFicheESG.xlsx", uniqueName + ".xlsx", filePath);
    DocumentDto documentDto = documentMapper.documentToDocumentDto(
        documentRepository.save(document));
    return documentDto;
  }

  public void createFicheESGTable(FicheESG ficheEsg, FicheESGParametersDto ficheParameters) {
    String sectors = "";
    for (GICSDto sector : ficheParameters.getIndustrySectors()) {
      sectors += sector.getName() + ", ";
    }
    CellStyle titleStyle = wbObj.createCellStyle();
    Font titleFont = wbObj.createFont();
    titleFont.setBold(false);
    titleFont.setFontName("Arial");
    titleFont.setBold(true);
    titleFont.setFontHeightInPoints((short) 10);
    titleStyle.setBorderTop(BorderStyle.THIN);
    titleStyle.setFont(titleFont);
    Collections.sort(ficheEsg.getVisitHistory(),
        (visit1, visit2) -> visit1.getDate().getTime() < visit2.getDate().getTime() ? 1 : -1);

    createFirstRow(ficheParameters, titleStyle, sectors);
    createSecondRow(ficheEsg, ficheParameters);
    createThirdRow(ficheEsg, ficheParameters);
    createFourthRow(ficheEsg);
    int lastRowNum = sheet.getLastRowNum();
    for (Contact contact : ficheEsg.getContacts()) {
      lastRowNum++;
      XSSFRow row = createContactRow(lastRowNum,
          new ArrayList<String>(Arrays.asList("Contact", "Position", "Email")));
      createDataCell(row, 1).setCellValue(contact.getFullName());
      //	createDataCell(row, 3).setCellValue(contact.getJobTitle() != null ? contact.getJobTitle() : "");
      createDataCell(row, 6).setCellValue(
          contact.getMainMail() != null ? contact.getMainMail() : "");
      sheet.addMergedRegion(new CellRangeAddress(lastRowNum, lastRowNum, 6, 8));
      createDataCell(row, 8).setCellValue("");
    }

    XSSFRow row = createContactRow(sheet.getLastRowNum() + 1,
        new ArrayList<String>(Arrays.asList("Phone number", "Last visit date", "Website")));
    createDataCell(row, 1).setCellValue("");
    createDataCell(row, 3)
        .setCellValue(
            (ficheEsg.getVisitHistory().size() != 0 && ficheEsg.getVisitHistory().get(0) != null)
                ? dateFormat.format(ficheEsg.getVisitHistory().get(0).getDate())
                : "");
    createDataCell(row, 6)
        .setCellValue(
            ficheParameters.getCompanyWebsite() != null ? ficheParameters.getCompanyWebsite() : "");
    row.getCell(6).setCellStyle(createLinkCellStyle());
    sheet.addMergedRegion(new CellRangeAddress(lastRowNum + 1, lastRowNum + 1, 6, 8));
    XSSFRow lastRow = createRow(sheet.getLastRowNum() + 1,
        new ArrayList<String>(
            Arrays.asList("Completed by", "Position in Fund", "Date of action plan")));
    createDataCell(lastRow, 1).setCellValue("");
    createDataCell(lastRow, 4).setCellValue(
        ficheEsg.getPosInFund() != null ? ficheEsg.getPosInFund() : "");
    createDataCell(lastRow, 7).setCellValue(
        ficheEsg.getActionPlanDate() != null ? dateFormat.format(ficheEsg.getActionPlanDate())
            : "");
    createDataCell(lastRow, 8).setCellValue("");

  }

  private void createFourthRow(FicheESG ficheEsg) {
    XSSFRow row4 = createRow(4,
        new ArrayList<String>(Arrays.asList("Applicable Performance Standards")));
    row4.setHeight((short) 900);
    createApplicablePerformanceStandards(row4, ficheEsg.getAps());
  }

  public void createThirdRow(FicheESG ficheEsg, FicheESGParametersDto ficheParameters) {
    XSSFRow row3 = createRow(3, new ArrayList<String>(
        Arrays.asList("Description of Project / Company", "Environmental Category",
            "Investment Date")));
    createDataCell(row3, 1).setCellValue(
        ficheParameters.getDescription() != null ? Jsoup.parse(ficheParameters.getDescription())
            .text() : "");
    createDataCell(row3, 4).setCellValue(ficheParameters.getEnvironmentalCategory() != null
        ? ficheParameters.getEnvironmentalCategory().getValue()
        : "");
    createDataCell(row3, 7).setCellValue(
        ficheEsg.getInvestmentDate() != null ? dateFormat.format(ficheEsg.getInvestmentDate())
            : "");
    createDataCell(row3, 8).setCellValue("");
  }

  public void createSecondRow(FicheESG ficheEsg, FicheESGParametersDto ficheParameters) {
    XSSFRow row2 = createRow(2,
        new ArrayList<String>(Arrays.asList("Country", "Town", "Km from capital")));
    createDataCell(row2, 1)
        .setCellValue(
            ficheParameters.getCountry() != null ? ficheParameters.getCountry().getName() : "");
    createDataCell(row2, 4).setCellValue(ficheEsg.getTowns() != null ? ficheEsg.getTowns() : "-");
    createDataCell(row2, 7)
        .setCellValue(
            ficheEsg.getKmFromCapital() != null ? Double.toString(ficheEsg.getKmFromCapital())
                : "");
    createDataCell(row2, 8).setCellValue("");
  }

  public void createFirstRow(FicheESGParametersDto ficheParameters, CellStyle titleStyle, String sectors) {
    XSSFRow row1 = createRow(1, new ArrayList<String>(
        Arrays.asList("Project/Company  Name", "Investment type and amount ", "Industry  Sector")));
    createDataCell(row1, 1).setCellValue(ficheParameters.getCompanyName());
    row1.getCell(1).setCellStyle(titleStyle);
    createDataCell(row1, 4).setCellValue(
        ficheParameters.getInvestmentAmount() != null ? Double.toString(
            ficheParameters.getInvestmentAmount())
            : "");
    createDataCell(row1, 7).setCellValue(sectors);
    createDataCell(row1, 8).setCellValue("");
  }

  public void createApplicablePerformanceStandards(XSSFRow row, APS aps) {
    CellStyle itemStyle = wbObj.createCellStyle();
    Font itemFont = wbObj.createFont();
    itemStyle.setBorderRight(BorderStyle.THIN);
    itemFont.setFontName("Arial");
    itemFont.setFontHeightInPoints((short) 8);
    itemStyle.setBorderRight(BorderStyle.THIN);
    itemStyle.setBorderLeft(BorderStyle.THIN);
    itemStyle.setFont(itemFont);
    Cell c1 = createDataCell(row, 1);
    c1.setCellValue("");
    c1.setCellStyle(itemStyle);
    sheet.addMergedRegion(new CellRangeAddress(4, 4, 1, 3));
    Cell c2 = createDataCell(row, 4);
    c2.setCellValue("");
    c2.setCellStyle(itemStyle);
    sheet.addMergedRegion(new CellRangeAddress(4, 4, 4, 8));
    createDataCell(row, 8).setCellValue("");

    HashMap<String, String> map1 = new HashMap<String, String>();
    map1.put("PS1 : Social and environmental assessment and management systems",
        (aps == null || aps.getSocialAndEnvirAssess() == null || !aps.getSocialAndEnvirAssess())
            ? "[ ]"
            : "[x]");
    map1.put("PS2 : Labor and working condition",
        (aps == null || aps.getLabAndworkCond() == null || !aps.getLabAndworkCond()) ? "[ ]"
            : "[x]");
    map1.put("PS3 : Pollution prevention and abatement",
        (aps == null || aps.getPollPrevent() == null || !aps.getPollPrevent()) ? "[ ]" : "[x]");
    map1.put("PS4 : Community health, safety and security",
        (aps == null || aps.getCommHealthSafeSec() == null || !aps.getCommHealthSafeSec()) ? "[ ]"
            : "[x]");

    HashMap<String, String> map2 = new HashMap<String, String>();
    map2.put("PS5 : Land acquisition and involuntary resettlement",
        (aps == null || aps.getLandAquiAndInvolReset() == null || !aps.getLandAquiAndInvolReset())
            ? "[ ]"
            : "[x]");
    map2.put("PS6 : Biodiversity conversations and sustainable natural resource",
        (aps == null || aps.getSocialAndEnvirAssess() == null || !aps.getSocialAndEnvirAssess())
            ? "[ ]"
            : "[x]");
    map2.put("PS7 : Indigenous peoples",
        (aps == null || aps.getIndigenousPeoples() == null || !aps.getIndigenousPeoples()) ? "[ ]"
            : "[x]");
    map2.put("PS8 : Cultural heritage",
        (aps == null || aps.getCulturalHeritage() == null || !aps.getCulturalHeritage()) ? "[ ]"
            : "[x]");

    String firstCellValue = "";
    String secondCellValue = "";
    for (String item : map1.keySet()) {

      firstCellValue += map1.get(item) + item + "\n";
    }
    c1.setCellValue(firstCellValue);

    for (String item : map2.keySet()) {
      secondCellValue += map2.get(item) + item + "\n";
    }
    c2.setCellValue(secondCellValue);
  }

  public void createActionPlanTable(List<ESGActionPlan> actionPlans) {
    List<String> headers = new ArrayList<>(
        Arrays.asList("Action", "Item", "Corrective Action/Action correctives",
            "Severity", "Person Responsible", "Completion Indicator/ Indicteur d'achévement",
            "Planned Start Date/ date de début", "Planned Completion Date/ date d'achevement",
            "Review Date/ date de révision", "Progress / Etat d'avancement(%)", "Comment"));
    int firstRow = sheet.getLastRowNum() + 2;
    CellStyle titleStyle = wbObj.createCellStyle();
    titleStyle.setFont(blackFont);
    XSSFRow titleRow = sheet.createRow(firstRow);
    titleRow.createCell(0).setCellValue("Action Plan");
    titleRow.getCell(0).setCellStyle(titleStyle);
    firstRow++;
    XSSFRow headerRow = createActionPlanHeader(firstRow, headers);
    int rowNum = firstRow;
    if (actionPlans.size() == 0) {
      rowNum++;
      XSSFRow row = sheet.createRow(rowNum);
      int colIndex = 0;
      for (String header : headers) {
        Cell c = row.createCell(colIndex);
        c.setCellStyle(dataCellStyle);
        if (colIndex == 2 || colIndex == 6) {
          sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, colIndex, colIndex + 1));
          colIndex++;
        }
        colIndex++;
      }

    }
    int action = 0;
    for (ESGActionPlan actionPlan : actionPlans) {
      rowNum++;
      action++;
      XSSFRow row = sheet.createRow(rowNum);
      row.setHeight((short) 700);
      createDataCell(row, 0).setCellValue(action);
      createDataCell(row, 1).setCellValue(
          actionPlan.getStandardPerformance() != null ? actionPlan.getStandardPerformance()
              .getValue() : "");
      createDataCell(row, 2).setCellValue(
          actionPlan.getCorrectiveAction() != null ? Jsoup.parse(actionPlan.getCorrectiveAction())
              .text()
              : "");
      sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 2, 3));
      createDataCell(row, 4)
          .setCellValue(
              actionPlan.getSeverity() != null ? actionPlan.getSeverity().getValue() : "");
      createDataCell(row, 5).setCellValue(
          actionPlan.getOtherResponsible() != null ? actionPlan.getOtherResponsible() : "");
      createDataCell(row, 6).setCellValue(
          actionPlan.getCompletionIndicator() != null ? actionPlan.getCompletionIndicator()
              .getValue() : "");
      sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 6, 7));
      createDataCell(row, 8).setCellValue(
          actionPlan.getPlannedStartDate() != null ? dateFormat.format(
              actionPlan.getPlannedStartDate())
              : "");
      createDataCell(row, 9).setCellValue(actionPlan.getPlannedCompletionDate() != null
          ? dateFormat.format(actionPlan.getPlannedCompletionDate())
          : "");
      createDataCell(row, 10).setCellValue(
          actionPlan.getReviewDate() != null ? dateFormat.format(actionPlan.getReviewDate()) : "");
      createDataCell(row, 11).setCellValue(
          actionPlan.getProgress() != null ? Double.toString(actionPlan.getProgress()) + "%" : "");
      createDataCell(row, 12)
          .setCellValue(
              actionPlan.getComment() != null ? Jsoup.parse(actionPlan.getComment()).text() : "");
    }
  }

  public void createEnhancementImprovementTable(List<Enhancement> enhancements) {
    List<String> headers = new ArrayList<>(
        Arrays.asList("Enhancement", "Type", "Start Date", "Description", "Completion Date"));
    int firstRow = sheet.getLastRowNum() + 2;
    CellStyle titleStyle = wbObj.createCellStyle();
    titleStyle.setFont(blackFont);
    XSSFRow titleRow = sheet.createRow(firstRow);
    titleRow.createCell(0).setCellValue("Enhancements/Improvements");
    titleRow.getCell(0).setCellStyle(titleStyle);

    firstRow++;
    int index = 0;
    XSSFRow headerRow = createEnhancementHeader(firstRow, headers);
    int rowNum = firstRow;
    if (enhancements.size() == 0) {
      rowNum++;
      XSSFRow row = sheet.createRow(rowNum);
      int colIndex = 0;
      for (String header : headers) {
        Cell c = row.createCell(colIndex);
        c.setCellStyle(dataCellStyle);
        if (colIndex == 3) {
          sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, colIndex, colIndex + 4));
          colIndex += 4;
        }
        colIndex++;
      }
    }
    for (Enhancement enhancement : enhancements) {
      rowNum++;
      index++;
      XSSFRow row = sheet.createRow(rowNum);
      createDataCell(row, 0).setCellValue(index);
      createDataCell(row, 1).setCellValue(
          enhancement.getType() != null ? enhancement.getType().getValue() : "");
      createDataCell(row, 2)
          .setCellValue(
              enhancement.getYear() != null ? Integer.toString(enhancement.getYear()) : "");
      createDataCell(row, 3).setCellValue(
          enhancement.getDescription() != null ? Jsoup.parse(enhancement.getDescription()).text()
              : "");
      sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 3, 7));
      createDataCell(row, 8)
          .setCellValue(
              enhancement.getYear() != null ? Integer.toString(enhancement.getYear()) : "");
    }

  }

  public void createIncidentTable(List<Incident> incidents) {
    List<String> headers = new ArrayList<>(Arrays.asList("Date and time of incident.",
        "Type of incident: environmental issue, fatality, alleged fraud or other.",
        "Name of person/s involved / injured / deceased, if applicable.",
        "Narrative and contextual information.",
        "Whether the incident was work or non-work related.",
        "Cause of the incident.", "Actions Taken"));
    int firstRow = sheet.getLastRowNum() + 2;
    CellStyle titleStyle = wbObj.createCellStyle();
    titleStyle.setFont(blackFont);
    XSSFRow titleRow = sheet.createRow(firstRow);
    titleRow.createCell(0).setCellValue("Incidents/Accidents");
    titleRow.getCell(0).setCellStyle(titleStyle);
    firstRow++;
    XSSFRow headerRow = createIncidentHeader(firstRow, headers);
    int rowNum = firstRow;
    if (incidents.size() == 0) {
      rowNum++;
      XSSFRow row = sheet.createRow(rowNum);
      int colIndex = 0;
      for (String header : headers) {
        Cell c = row.createCell(colIndex);
        c.setCellStyle(dataCellStyle);
        if (colIndex == 3 || colIndex == 7) {
          sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, colIndex, colIndex + 1));
          colIndex++;
        }
        colIndex++;
      }
      createDataCell(row, 8).setCellValue("");
    }
    for (Incident incident : incidents) {
      rowNum++;
      XSSFRow row = sheet.createRow(rowNum);
      createDataCell(row, 0)
          .setCellValue(incident.getDate() != null ? dateFormat.format(incident.getDate()) : "");
      createDataCell(row, 1).setCellValue(
          incident.getType() != null ? incident.getType().getValue() : "");
      createDataCell(row, 2)
          .setCellValue(incident.getPersonEnvolved() != null ? incident.getPersonEnvolved() : "");
      createDataCell(row, 3).setCellValue(
          incident.getContextualInfos() != null ? Jsoup.parse(incident.getContextualInfos()).text()
              : "");
      sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 3, 4));
      createDataCell(row, 5)
          .setCellValue(
              (incident.getWorkRelated() == null || !incident.getWorkRelated()) ? "false" : "true");
      createDataCell(row, 6)
          .setCellValue(incident.getCause() != null ? Jsoup.parse(incident.getCause()).text() : "");
      createDataCell(row, 7).setCellValue(
          incident.getActionsTaken() != null ? Jsoup.parse(incident.getActionsTaken()).text() : "");
      sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 7, 8));
      createDataCell(row, 8).setCellValue("");
    }
  }

  public void createRiskRatingTable(List<RiskRating> riskRatingList,
      List<Certification> certifications) {
    CellStyle titleStyle = wbObj.createCellStyle();
    titleStyle.setFont(blackFont);
    List<String> riskRatingHeaders = new ArrayList<>(Arrays.asList("At Entry", "Current/Exit"));
    List<String> certificationHeaders = new ArrayList<>(Arrays.asList("Name", "Year"));
    int rowNum = sheet.getLastRowNum() + 2;
    int colIndex = 2;
    int firstRow = rowNum + 1;
    XSSFRow row = sheet.createRow(rowNum);
    row.createCell(0).setCellValue("Risk Rating");
    row.getCell(0).setCellStyle(titleStyle);
    sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 4));
    row.createCell(5).setCellValue("Certifications");
    row.getCell(5).setCellStyle(titleStyle);
    sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 5, 10));
    rowNum++;
    XSSFRow row8 = sheet.createRow(rowNum);
    row8.createCell(0).setCellValue("");
    sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 1));
    for (String header : riskRatingHeaders) {
      Cell c = row8.createCell(colIndex);
      c.setCellValue(header);
      c.setCellStyle(blueHeaderStyle);
      colIndex++;
    }
    for (RiskRating riskRating : riskRatingList) {
      rowNum++;
      createRiskRatingRow(riskRating, rowNum);
    }
    /** create empty table */
    colIndex = 2;
    if (riskRatingList.size() == 0) {
      XSSFRow riskRow = sheet.createRow(rowNum + 1);
      riskRow.createCell(0).setCellStyle(dataCellStyle);
      sheet.addMergedRegion(new CellRangeAddress(riskRow.getRowNum(), riskRow.getRowNum(), 0, 1));
      for (String header : riskRatingHeaders) {
        Cell c = riskRow.createCell(colIndex);
        c.setCellValue("");
        c.setCellStyle(dataCellStyle);
        colIndex++;
      }
    }
    colIndex = 5;
    if (certifications.size() == 0) {
      XSSFRow certifRow = sheet.getRow(firstRow + 1) != null ? sheet.getRow(firstRow + 1)
          : sheet.createRow(firstRow + 1);
      for (String header : riskRatingHeaders) {
        Cell c = certifRow.createCell(colIndex);
        c.setCellValue("");
        c.setCellStyle(dataCellStyle);
        colIndex++;
      }
    }
    /** **/
    colIndex = 5;
    for (String header : certificationHeaders) {
      Cell c = row8.createCell(colIndex);
      c.setCellValue(header);
      c.setCellStyle(blueHeaderStyle);
      colIndex++;
    }

    for (Certification certif : certifications) {
      firstRow++;
      XSSFRow certifRow =
          sheet.getRow(firstRow) != null ? sheet.getRow(firstRow) : sheet.createRow(firstRow);
      sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 1));
      createDataCell(certifRow, 5).setCellValue(certif.getName() != null ? certif.getName() : "");
      createDataCell(certifRow, 6)
          .setCellValue(certif.getYear() != null ? Integer.toString(certif.getYear()) : "");
    }

  }

  public void createRiskRatingRow(RiskRating riskRating, int rowNum) {
    XSSFRow riskRow = sheet.createRow(rowNum);
    sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, 1));
    createDataCell(riskRow, 0).setCellValue(
        riskRating.getName() != null ? riskRating.getName() : "");
    createDataCell(riskRow, 2)
        .setCellValue(
            riskRating.getEntryLevel() != null ? riskRating.getEntryLevel().getValue() : "");
    createDataCell(riskRow, 3).setCellValue(
        riskRating.getCurrExitLevel() != null ? riskRating.getCurrExitLevel().getValue() : "");
  }

  public Cell createDataCell(XSSFRow row, int colIndex) {
    Cell c = row.createCell(colIndex);
    c.setCellStyle(dataCellStyle);
    return c;
  }

  public XSSFRow createActionPlanHeader(int rowNum, List<String> headers) {
    XSSFRow row = sheet.createRow(rowNum);
    int colIndex = 0;
    for (String header : headers) {
      Cell c = row.createCell(colIndex);
      c.setCellValue(header);
      c.setCellStyle(blueHeaderStyle);
      if (colIndex == 2 || colIndex == 6) {
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, colIndex, colIndex + 1));
        colIndex++;
      }
      colIndex++;
    }
    row.setHeight((short) ROW_HEIGHT_DEFAULT);
    return row;
  }

  public XSSFRow createEnhancementHeader(int rowNum, List<String> headers) {
    XSSFRow row = sheet.createRow(rowNum);
    int colIndex = 0;
    for (String header : headers) {
      Cell c = row.createCell(colIndex);
      c.setCellValue(header);
      c.setCellStyle(blueHeaderStyle);
      if (colIndex == 3) {
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, colIndex, colIndex + 4));
        colIndex += 4;
      }
      colIndex++;
    }
    row.setHeight((short) ROW_HEIGHT_DEFAULT);
    return row;
  }

  public XSSFRow createIncidentHeader(int rowNum, List<String> headers) {
    XSSFRow row = sheet.createRow(rowNum);
    int colIndex = 0;
    for (String header : headers) {
      Cell c = row.createCell(colIndex);
      c.setCellValue(header);
      c.setCellStyle(blueHeaderStyle);
      if (colIndex == 3 || colIndex == 7) {
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, colIndex, colIndex + 1));
        colIndex++;
      }
      colIndex++;
    }
    row.setHeight((short) ROW_HEIGHT_DEFAULT);
    return row;
  }

  public XSSFRow createRow(int rowNum, List<String> headers) {
    XSSFRow row = sheet.createRow(rowNum);
    int colIndex = 0;
    for (String header : headers) {
      Cell c = row.createCell(colIndex);
      c.setCellValue(header);
      c.setCellStyle(ficheHeaderStyle);
      sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, colIndex + 1, colIndex + 2));
      colIndex += 3;
    }
    row.setHeight((short) ROW_HEIGHT_DEFAULT);
    return row;
  }

  public XSSFRow createContactRow(int rowNum, List<String> headers) {
    XSSFRow row = sheet.createRow(rowNum);
    int colIndex = 0;
    for (String header : headers) {
      Cell c = row.createCell(colIndex);
      c.setCellValue(header);
      c.setCellStyle(ficheHeaderStyle);
      if (colIndex == 4 || colIndex == 5) {
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, colIndex, colIndex + 1));
        colIndex++;
      }
      colIndex += 2;
    }
    row.setHeight((short) ROW_HEIGHT_DEFAULT);
    return row;
  }

  public void createHeadersStyle() {
    createBlueHeaderCellStyle();
    createDataCellStyle();
    createFicheHeaderCellStyle();
  }

  public void createDataCellStyle() {
    dataCellStyle = wbObj.createCellStyle();
    dataCellStyle.setBorderBottom(BorderStyle.THIN);
    dataCellStyle.setBorderTop(BorderStyle.THIN);
    dataCellStyle.setBorderRight(BorderStyle.THIN);
    dataCellStyle.setBorderLeft(BorderStyle.THIN);
    dataCellStyle.setFont(redFont);
  }

  public void createFicheHeaderCellStyle() {
    ficheHeaderStyle = wbObj.createCellStyle();
    ficheHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    ficheHeaderStyle.setAlignment(HorizontalAlignment.JUSTIFY);
    ficheHeaderStyle.setFillForegroundColor(HSSFColor.GREY_25_PERCENT.index);
    ficheHeaderStyle.setBorderBottom(BorderStyle.THIN);
    ficheHeaderStyle.setBorderTop(BorderStyle.THIN);
    ficheHeaderStyle.setBorderRight(BorderStyle.THIN);
    ficheHeaderStyle.setBorderLeft(BorderStyle.THIN);
    ficheHeaderStyle.setFont(blackFont);

  }

  public CellStyle createLinkCellStyle() {
    CellStyle linkCellStyle = wbObj.createCellStyle();
    linkCellStyle.setBorderBottom(BorderStyle.THIN);
    linkCellStyle.setBorderTop(BorderStyle.THIN);
    linkCellStyle.setBorderRight(BorderStyle.THIN);
    linkCellStyle.setBorderLeft(BorderStyle.THIN);
    Font blueFont = wbObj.createFont();
    blueFont.setBold(false);
    blueFont.setFontName("Arial");
    blueFont.setFontHeightInPoints((short) DEFAULT_FONT_SIZE);
    blueFont.setColor(HSSFColor.BLUE.index);
    linkCellStyle.setFont(blueFont);
    return linkCellStyle;
  }

  public void createBlueHeaderCellStyle() {
    blueHeaderStyle = wbObj.createCellStyle();
    blueHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    blueHeaderStyle.setAlignment(HorizontalAlignment.JUSTIFY);
    blueHeaderStyle.setFillForegroundColor(HSSFColor.DARK_TEAL.index);
    blueHeaderStyle.setBorderBottom(BorderStyle.THIN);
    blueHeaderStyle.setBorderTop(BorderStyle.THIN);
    blueHeaderStyle.setBorderRight(BorderStyle.THIN);
    blueHeaderStyle.setBorderLeft(BorderStyle.THIN);
    blueHeaderStyle.setFont(whiteFont);
  }

  public void createFonts() {
    blackFont = wbObj.createFont();
    blackFont.setBold(false);
    blackFont.setFontName("Arial");
    blackFont.setBold(true);
    blackFont.setFontHeightInPoints((short) DEFAULT_FONT_SIZE);
    blackFont.setColor(HSSFColor.BLACK.index);

    whiteFont = wbObj.createFont();
    blackFont.setBold(false);
    whiteFont.setFontName("Arial");
    blackFont.setBold(true);
    whiteFont.setFontHeightInPoints((short) DEFAULT_FONT_SIZE);
    whiteFont.setColor(HSSFColor.WHITE.index);

    redFont = wbObj.createFont();
    blackFont.setBold(false);
    redFont.setFontName("Arial");
    redFont.setFontHeightInPoints((short) DEFAULT_FONT_SIZE);
    redFont.setColor(HSSFColor.RED.index);

  }

  @Override
  @Transactional
  public DocumentDto exportFicheESGByDeal(Long dealId)
      throws DocumentNotFoundException, CompanyNotFoundException, DealNotFoundException {
    DocumentDto documentDto = new DocumentDto();

    FicheESG ficheEsg = getFiche(dealId);
    FicheESGParametersDto ficheParameters = iesgParameterService.getFicheParameters(dealId, 0);
    ficheParameters.setCompanyWebsite(ficheEsg.getCompany().getWebsite());
    List<ESGActionPlan> actionPlans = getESGActionPlanList(dealId);
    try {
      documentDto = constructFicheESGRecords(ficheEsg, ficheParameters, actionPlans);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Transactional
  public FicheESG getFiche(Long dealId) throws DealNotFoundException, CompanyNotFoundException {
    FicheESGDto fiche = new FicheESGDto();
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      if (deal.getCompany() != null) {
        return deal.getCompany().getFicheESG();
      } else {
        throw new CompanyNotFoundException();

      }
    } else {
      throw new DealNotFoundException();
    }

  }

  @Transactional
  public List<ESGActionPlan> getESGActionPlanList(Long dealId)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      Company company = deal.getCompany();
      if (company != null) {
        return esgActionPlanRepository.findByCompanyId(company.getId());
      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }
  }
}
