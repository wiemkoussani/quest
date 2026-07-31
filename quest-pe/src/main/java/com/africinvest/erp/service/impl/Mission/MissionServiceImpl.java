package com.africinvest.erp.service.impl.Mission;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.mission.BudgetMapper;
import com.africinvest.erp.converters.mappers.mission.MissionMapper;
import com.africinvest.erp.converters.mappers.mission.OtherReservationMapper;
import com.africinvest.erp.converters.mappers.mission.TransportReservationMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.mission.*;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.mission.*;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.mission.BudgetRepository;
import com.africinvest.erp.repository.mission.MissionRepository;
import com.africinvest.erp.repository.mission.OtherReservationRepository;
import com.africinvest.erp.repository.mission.TransportReservationRepository;
import com.africinvest.erp.service.Commons.IPdfGeneratorService;
import com.africinvest.erp.service.Mission.IMissionService;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.PdfParagraph;
import com.africinvest.utils.constants.DateFormatConstants;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Style;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.VerticalAlignment;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MissionServiceImpl implements IMissionService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final MissionRepository missionRepository;
  private final TransportReservationMapper transportReservationMapper;
  private final OtherReservationMapper otherReservationMapper;
  private final TransportReservationRepository transportReservationRepository;
  private final OtherReservationRepository otherReservationRepository;
  private final BudgetRepository budgetRepository;
  private final DocumentRepository documentRepository;
  private final ExpenseServiceImpl expenseService;
  private final IPdfGeneratorService pdfGeneratorService;
  private final MissionMapper missionMapper;
  private final BudgetMapper budgetMapper;
  private final DocumentMapper documentMapper;
  @Value("${application.fileUploadPath}")
  private String uploadPath;

  private static double calculateSumCostInEuro(List<ExpenseDto> expenses) {
    double sumCost = 0.0;
    for (ExpenseDto expense : expenses) {
      double costInEuro = ExpenseCalculator.convertToEuro(expense.getCost(), expense.getCurrency().getName());
      sumCost += costInEuro;
    }
    DecimalFormat df = new DecimalFormat("#.##"); // Two decimal places
    double formattedSum = Double.parseDouble(df.format(sumCost));
    return formattedSum;
  }

  private static double calculateSumBudgetInEuro(List<Budget> Budget) {
    double sumBudgets = 0.0;
    for (Budget budget : Budget) {
      double budgetInEuro = ExpenseCalculator.convertToEuro(budget.getValue(), budget.getCurrency().getName());
      sumBudgets += budgetInEuro;
    }
    DecimalFormat df = new DecimalFormat("#.##"); // Two decimal places
    double formattedSum = Double.parseDouble(df.format(sumBudgets));
    return formattedSum;
  }

  @Override
  @Transactional
  public ResultListWrapper<MissionDto> getAllMissions(Integer pageNo, Integer pageSize,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList("label", "startDate", "endDate", "departure.name", "destination.name",
            "placesToVisit.name", "description"));
    Pageable paging = PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Order.desc("id")));
    Specification<Mission> specification = Specification.where(
        new EntitySpecification<Mission>(specificationConfig));
    List<Mission> missions = missionRepository.findAll(specification, paging).getContent();
    List<MissionDto> result = new ArrayList<>();
    for (Mission mission : missions) {
      result.add(missionMapper.missionToMissionDto(mission));
    }
    long count = missionRepository.count(specification);
    return new ResultListWrapper<>(count, result);
  }

  @Override
  @Transactional
  public MissionDto saveMission(MissionDto missionDto) {
    Mission mission = new Mission();

    List<Budget> budgets = new ArrayList<>();
    List<TransportReservation> transportReservations = new ArrayList<>();
    for (TransportReservationDto transportReservationDto : missionDto.getTransportReservations()) {
      TransportReservation transportReservation = transportReservationMapper.transportReservationDtoToTransportReservation(
          transportReservationDto);
      transportReservations.add(transportReservation);
    }

    List<OtherReservation> otherReservations = new ArrayList<>();
    for (OtherReservationDto otherReservationDto : missionDto.getOtherReservations()) {

      OtherReservation otherReservation = otherReservationMapper.otherReservationDtoToOtherReservation(otherReservationDto);
      otherReservations.add(otherReservation);
    }
    for (BudgetDto budgetDto : missionDto.getBudget()) {
      budgets.add(budgetMapper.budgetDtoToBudget(budgetDto));
    }
    budgetRepository.saveAll(budgets);
    transportReservationRepository.saveAll(transportReservations);
    otherReservationRepository.saveAll(otherReservations);
    mission = missionMapper.missionDtoToMission(missionDto);
    mission = missionRepository.save(mission);
    if (missionDto.getJustifications() != null) {
      List<Document> justifications = new ArrayList<>();
      for (DocumentDto justificationDto : missionDto.getJustifications()) {
        justifications.add(documentMapper.documentDtoToDocument(justificationDto));
      }
      documentRepository.saveAll(justifications);
      mission.setJustifications(justifications);
    }
    if (missionDto.getDocuments() != null) {
      List<Document> documents = new ArrayList<>();
      for (DocumentDto documentDto : missionDto.getDocuments()) {
        Document document = documentMapper.documentDtoToDocument(documentDto);
        document.setMissionDoc(mission);
        documents.add(document);
      }
      documentRepository.saveAll(documents);
      mission.setDocuments(documents);
    }

    mission.setTransportReservations(transportReservations);
    mission.setOtherReservations(otherReservations);
    mission.setBudget(budgets);

    Mission missionSaved = missionRepository.save(mission);
    return missionMapper.missionToMissionDto(missionSaved);
  }

  @Override
  public void deleteMission(Long id) {
    missionRepository.deleteById(id);
  }

  @Override
  @Transactional
  public MissionDto getMission(Long id) {
    Mission mission = missionRepository.findById(id).get();
    MissionDto dto;
    if (mission != null) {
      dto = missionMapper.missionToMissionDto(mission);
      return dto;
    } else {
      dto = missionMapper.missionToMissionDto(new Mission());
      return dto;
    }
  }

  @Override
  @Transactional
  public List<MissionLabelDto> getMissionByWord(String word) {
    List<MissionLabelDto> result = new ArrayList<>();
    List<Mission> missions = missionRepository.findMissionByLabelLike(word);
    for (Mission mission : missions) {
      result.add(missionMapper.missionToMissionLabelDto(mission));
    }

    return (result);
  }

  public void updateFeedback(Long id, String feedback) {
    Optional<Mission> missionOptional = missionRepository.findById(id);

    if (missionOptional.isPresent()) {
      Mission mission = missionOptional.get();
      mission.setFeedback(feedback);

      // Save the mission, which will cascade the changes to related entities
      missionRepository.save(mission);
    }
  }

  @Override
  @Transactional
  public DocumentDto getMissionReportDocument(Long id) {

    Mission missionData = missionRepository.findById(id).get();
    LinkedHashMap<String, Object> paragraphMap = getMissionReportParagraphMap(missionData);
    DocumentDto documentDto;
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = uploadPath + uniqueName + ".pdf";
    PdfWriter writer;
    SimpleDateFormat formatNowYear = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_DASHED);
    List<PdfParagraph> parags;
    try {
      // Fonts and Colors
      PdfFont font;
      font = PdfFontFactory.createFont(StandardFonts.HELVETICA);
      // Creating File
      writer = new PdfWriter(filePath);
      PdfDocument pdfDoc = new PdfDocument(writer);
      pdfDoc.addNewPage();
      com.itextpdf.layout.Document document = new com.itextpdf.layout.Document(pdfDoc, PageSize.A4, false);
      document.setCharacterSpacing(1f);
      String issueDate = formatNowYear.format(new Date());
      org.jsoup.nodes.Document parsedElements = Jsoup.parse("Oumaima");
      parsedElements.outputSettings(
          new org.jsoup.nodes.Document.OutputSettings().prettyPrint(false));
      parsedElements.select("br").append("\\n");
      parsedElements.select("p").prepend("\\n\\n");
      parags = pdfGeneratorService.createMissionPdfParagraphs(paragraphMap);
      LinkedHashMap<String, Object> breakDownTableMap = new LinkedHashMap<>();
      for (int i = 0; i < missionData.getBudget().size(); i++) {
        breakDownTableMap.put(missionData.getBudget().get(i).getCategory().getValue(),
            missionData.getBudget().get(i).getValue() + " " + missionData.getBudget().get(i)
                .getCurrency().getName());
      }
      breakDownTableMap.put(
          "Total budget in EURO",
          calculateSumBudgetInEuro(missionData.getBudget()) + " €");

      Table breakdownTable = pdfGeneratorService.createNoticeTable(breakDownTableMap, "breakdown");

      LinkedHashMap<String, Object> breakDownBoldTableMap = new LinkedHashMap<>();

      Map<String, List<ExpenseDto>> expensesPerCategory = expenseService.getExpensesGroupedByCategory(
          id);
      for (Map.Entry<String, List<ExpenseDto>> entry : expensesPerCategory.entrySet()) {
        String category = entry.getKey();
        List<ExpenseDto> expenses = entry.getValue();
        double sumCostPerCategory = calculateSumCostInEuro(expenses);
        breakDownBoldTableMap.put(
            category,
            sumCostPerCategory + " €");
      }
      breakDownBoldTableMap.put("Total of Expenses in Euro",
          calculateSumCostInEuro(expenseService.getAcceptedExpensesByMissionId(missionData.getId()))
              + " €");

      Table breakdownBoldTable = pdfGeneratorService.createNoticeTable(breakDownBoldTableMap,
          "breakdownBold");

      LinkedHashMap<String, Object> mgtFeesMap = new LinkedHashMap<>();

      Table mgtFeesTable = pdfGeneratorService.createNoticeTable(mgtFeesMap, "mgtFees");
      /***************************/

      for (PdfParagraph parag : parags) {
        document.add(parag);
        if (parags.indexOf(parag) == 8) {
          document.add(mgtFeesTable);
        }
        if (parags.indexOf(parag) == 9) {
          document.add(breakdownTable);

        }
        if (parags.indexOf(parag) == 10) {
          document.add(breakdownBoldTable);
        }

      }

      addDocumentHeader(missionData, issueDate, pdfDoc, document);
      document.close();
    } catch (FileNotFoundException e1) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e1);
    } catch (IOException e) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e);
    }
    Document documentToSave = new Document("MissionReport.pdf", uniqueName + ".pdf", filePath);
    documentDto = documentMapper.documentToDocumentDto(documentRepository.save(documentToSave));
    return documentDto;
  }

  public void addDocumentHeader(Mission missionData, String issueDate, PdfDocument pdfDoc, com.itextpdf.layout.Document document)
      throws IOException {
    Paragraph header = new Paragraph(
        missionData.getLabel() + "-" + issueDate)
        .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA)).setFontSize(8);
    for (int i = 1; i <= pdfDoc.getNumberOfPages(); i++) {
      Rectangle pageSize = pdfDoc.getPage(i).getPageSize();
      float x = pageSize.getWidth() / 2;
      float y = pageSize.getBottom() + 20;
      document.showTextAligned(header, x, y, i, TextAlignment.CENTER, VerticalAlignment.BOTTOM,
          0);
    }
  }

  public LinkedHashMap<String, Object> getMissionReportParagraphMap(Mission missionData) {

    SimpleDateFormat formatNowYear = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_DASHED);
    String endDate = formatNowYear.format(missionData.getEndDate());
    String startDate = formatNowYear.format(missionData.getStartDate());
    LinkedHashMap<String, Object> paragraphMap = new LinkedHashMap<>();
    paragraphMap.put("Title", "Mission Report");
    paragraphMap.put("SubTitle", missionData.getLabel());
    paragraphMap.put("TitleDate", "Period : " + startDate + " - " + endDate);
    paragraphMap.put("Departure: ",
        missionData.getDeparture() != null
            ? "\n" + Jsoup.parse(missionData.getDeparture().getGenericName()).text()
            : "");
    paragraphMap.put("Destination: ",
        missionData.getDestination() != null
            ? "\n" + Jsoup.parse(missionData.getDestination().getGenericName()).text()
            : "");
    paragraphMap.put("1. Mission Description: ",
        missionData.getDescription() != null
            ? "\n" + Jsoup.parse(missionData.getDescription()).text()
            : "");
    paragraphMap.put("2. Mission Objective:",
        missionData.getObjective() != null
            ? "\n" + Jsoup.parse(missionData.getObjective()).text()
            : "");
    String visitedPlacesList = "<ul>";
    for (int i = 0; i < missionData.getPlacesToVisit().size(); i++) {
      visitedPlacesList += "<li>" + missionData.getPlacesToVisit().get(i).getGenericName() + "</li>";

    }
    visitedPlacesList += "</ul>";
    paragraphMap.put("3. Visited Places:",
        missionData.getPlacesToVisit() != null
            ? "\n" + Jsoup.parse(visitedPlacesList).text() : "");
    paragraphMap.put("4. Feedback",
        missionData.getFeedback() != null
            ? "\n" + Jsoup.parse(missionData.getFeedback()).text() : "");
    paragraphMap.put("5. Budget", "\n");
    paragraphMap.put("6. Expenses", "\n");
    return paragraphMap;
  }

  @Override
  @Transactional
  public DocumentDto getMissionExpenseDocument(Long id) {
    Mission missionData = missionRepository.findById(id).get();
    LinkedHashMap<String, Object> paragraphMap = getMissionExpenseParagraphMap(missionData);
    DocumentDto documentDto;
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = uploadPath + uniqueName + ".pdf";
    PdfWriter writer;
    SimpleDateFormat formatNowYear = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_DASHED);
    List<PdfParagraph> parags;
    try {
      // Fonts and Colors
      PdfFont font;
      font = PdfFontFactory.createFont(StandardFonts.HELVETICA);
      // Creating File
      writer = new PdfWriter(filePath);
      PdfDocument pdfDoc = new PdfDocument(writer);
      pdfDoc.addNewPage();
      com.itextpdf.layout.Document document = new com.itextpdf.layout.Document(pdfDoc, PageSize.A4, false);
      document.setCharacterSpacing(1f);
      String issueDate = formatNowYear.format(new Date());
      org.jsoup.nodes.Document parsedElements = Jsoup.parse("Oumaima");
      parsedElements.outputSettings(new org.jsoup.nodes.Document.OutputSettings().prettyPrint(false));
      parsedElements.select("br").append("\\n");
      parsedElements.select("p").prepend("\\n\\n");
      parags = pdfGeneratorService.createMissionPdfParagraphs(paragraphMap);

      for (PdfParagraph parag : parags) {
        document.add(parag);
      }

      Style titleStyle = new Style().setFontSize(8).setBold().setFont(font);
      Style categoryStyle = new Style().setFontSize(9).setFont(font);
      Style tableCellStyle = new Style().setFontSize(8).setFont(font);
      Style tableHeaderStyle = new Style().setFontSize(8).setBold().setFont(font);
      Map<String, List<ExpenseDto>> expensesPerCategory = expenseService.getExpensesGroupedByCategory(id);
      for (Map.Entry<String, List<ExpenseDto>> entry : expensesPerCategory.entrySet()) {
        String category = entry.getKey();
        List<ExpenseDto> expenses = entry.getValue();

        Table table = getExpensesTable(tableHeaderStyle, expenses, tableCellStyle, formatNowYear, titleStyle);

        // Add category title as a Paragraph
        Paragraph categoryTitle = new Paragraph(category).addStyle(categoryStyle);
        document.add(categoryTitle);

        // Add the table
        document.add(table);
      }

      Style totalStyle = new Style().setFontSize(10).setBold().setFont(font);

      Table table = new Table(3);
      table.setMarginTop(12f);
      Cell cell1 = new Cell();

      cell1.setBorder(null);
      Cell cell3 = new Cell().add(new Paragraph("Tax(0%)\n\n Total: ")).addStyle(totalStyle);
      Cell cell4 = new Cell().add(new Paragraph("0 €\n\n" + calculateSumCostInEuro(
          expenseService.getAcceptedExpensesByMissionId(missionData.getId())) + " €")).addStyle(totalStyle);
      cell3.setPaddingLeft(10f);
      cell4.setPaddingRight(10f);
      cell4.setTextAlignment(TextAlignment.RIGHT);

      cell3.setBorderRight(Border.NO_BORDER);
      cell4.setBorderLeft(Border.NO_BORDER);
      table.addCell(cell1);
      table.addCell(cell3);
      table.addCell(cell4);

      // Add the table to the document
      document.add(table);

      addDocumentHeader(missionData, issueDate, pdfDoc, document);
      document.close();
    } catch (FileNotFoundException e1) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e1);
    } catch (IOException e) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e);
    }
    Document documentToSave = new Document("MissionExpensesReport.pdf", uniqueName + ".pdf",
        filePath);
    documentDto = documentMapper.documentToDocumentDto(documentRepository.save(documentToSave));
    return documentDto;
  }

  public Table getExpensesTable(Style tableHeaderStyle, List<ExpenseDto> expenses, Style tableCellStyle, SimpleDateFormat formatNowYear,
      Style titleStyle) {
    Table table = new Table(3);

    // Add headers
    table.addCell(new Paragraph("Expenses").addStyle(tableHeaderStyle));
    table.addCell(new Paragraph("Amount").addStyle(tableHeaderStyle));
    table.addCell(new Paragraph("Date").addStyle(tableHeaderStyle));

    // Add expense data
    for (ExpenseDto expense : expenses) {
      table.addCell(new Paragraph(expense.getLabel()).addStyle(tableCellStyle));
      table.addCell(new Paragraph(expense.getCost().toString() + " " + expense.getCurrency().getName()).addStyle(tableCellStyle));
      table.addCell(new Paragraph(formatNowYear.format(expense.getDate())).addStyle(tableCellStyle));
    }
    double sumCostPerCategory = calculateSumCostInEuro(expenses);
    Cell cell1 = new Cell();
    cell1.setBorder(null);
    table.addCell(cell1);
    table.addCell(new Paragraph("Total: ").addStyle(titleStyle));
    table.addCell(new Paragraph(sumCostPerCategory + " €").addStyle(titleStyle));
    return table;
  }

  private LinkedHashMap<String, Object> getMissionExpenseParagraphMap(Mission missionData) {

    SimpleDateFormat formatNowYear = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_DASHED);
    String endDate = formatNowYear.format(missionData.getEndDate());
    String startDate = formatNowYear.format(missionData.getStartDate());
    LinkedHashMap<String, Object> paragraphMap = new LinkedHashMap<>();
    paragraphMap.put("Title", "Mission Expenses Report");
    paragraphMap.put("SubTitle", missionData.getLabel());
    paragraphMap.put("TitleDate", "Period : " + startDate + " - " + endDate);
    paragraphMap.put("Departure: ",
        missionData.getDeparture() != null
            ? "\n" + Jsoup.parse(missionData.getDeparture().getGenericName()).text()
            : "");
    paragraphMap.put("Destination: ",
        missionData.getDestination() != null
            ? "\n" + Jsoup.parse(missionData.getDestination().getGenericName()).text()
            : "");
    return paragraphMap;
  }

}
