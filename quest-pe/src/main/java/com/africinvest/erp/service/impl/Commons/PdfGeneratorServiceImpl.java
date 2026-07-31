package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.dto.investor.InvestorContributionDto;
import com.africinvest.erp.service.Commons.IPdfGeneratorService;
import com.africinvest.utils.PdfCell;
import com.africinvest.utils.PdfParagraph;
import com.africinvest.utils.PdfText;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import java.io.File;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.*;
import java.util.Map.Entry;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PdfGeneratorServiceImpl implements IPdfGeneratorService {

  public static final int LIGHT_GREY_RED_COMPONENT = 253;
  public static final int LIGHT_GREY_GREEN_COMPONENT = 253;
  public static final int LIGHT_GREY_BLUE_COMPONENT = 253;
  public static final int GREY_RED_COMPONENT = 236;
  public static final int GREY_GREEN_COMPONENT = 236;
  public static final int GREY_BLUE_COMPONENT = 236;
  public static final int BLACK_COMPONENT = 0;
  public static final float COLUMN_WIDTH_EXTRA_WIDE = 800F;
  public static final float COLUMN_WIDTH_WIDE_PLUS = 600F;
  public static final float COLUMN_WIDTH_WIDE = 400F;
  public static final float COLUMN_WIDTH_MEDIUM = 300F;
  public static final float COLUMN_WIDTH_NARROW = 200F;
  public static final float COLUMN_WIDTH_EXTRA_NARROW = 100F;
  public static final float FONT_SIZE_DEFAULT = 0F;
  public static final float FONT_SIZE_SMALL = 8F;
  public static final float FONT_SIZE_SEMI_SMALL = 9F;
  public static final float FONT_SIZE_NORMAL = 10F;
  public static final float FONT_SIZE_MEDIUM = 11F;
  public static final float FONT_SIZE_LARGE = 14F;
  public static final float PADDING_LARGE = 20F;
  public static final float PADDING_EXTRA_LARGE = 50F;
  private static final int BLUE_RED_COMPONENT = 52;
  private static final int BLUE_GREEN_COMPONENT = 101;
  private static final int BLUE_BLUE_COMPONENT = 164;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  @Override
  public List<PdfParagraph> createPdfParagraphs(HashMap<String, Object> hmap) {

    List<PdfParagraph> paragraphes = new ArrayList<PdfParagraph>();
    PdfFont font;
    ClassLoader classLoader = getClass().getClassLoader();
    File file = new File(classLoader.getResource("resources/fonts/calibri.ttf").getFile());
    try {
      font = PdfFontFactory.createFont(file.getPath());
      Color blue = new DeviceRgb(BLUE_RED_COMPONENT, BLUE_GREEN_COMPONENT, BLUE_BLUE_COMPONENT);
      Iterator<Entry<String, Object>> it = hmap.entrySet().iterator();
      while (it.hasNext()) {
        Map.Entry entry = (Map.Entry) it.next();
        if (entry.getKey().toString().contains(" Deal Status on the IT system: ")) {
          PdfText currentStatus = new PdfText(entry.getKey().toString(), font, blue, null, true, FONT_SIZE_DEFAULT,
              false);
          PdfParagraph status = new PdfParagraph(currentStatus, null, null, new SolidBorder(1));
          paragraphes.add(status);
        } else if (entry.getKey().equals("Approved transaction date")) {
          PdfParagraph descriptionParag = new PdfParagraph(entry.getValue().toString(), null, null,
              new SolidBorder(1));
          paragraphes.add(descriptionParag);
        } else if (entry.getKey().equals("Use of funds Parag")) {
          PdfParagraph useOfFundParag = new PdfParagraph(entry.getValue().toString(), null, null,
              new SolidBorder(1));
          paragraphes.add(useOfFundParag);
        } else if (entry.getKey().equals("Disbursement Sheet")) {
          PdfText mainHeader = new PdfText(entry.getKey().toString(), font, blue, null, true, FONT_SIZE_LARGE,
              true);
          PdfParagraph mainHeaderParag = new PdfParagraph(mainHeader, TextAlignment.CENTER, null,
              null);
          paragraphes.add(mainHeaderParag);
        } else if (entry.getKey().toString().contains("Date")) {
          PdfText todayDateHeader = new PdfText(entry.getKey().toString(), font, blue, null, true,
              FONT_SIZE_DEFAULT, false);
          PdfParagraph dateHeaderParag = new PdfParagraph(todayDateHeader, TextAlignment.CENTER,
              null, null);
          paragraphes.add(dateHeaderParag);
        } else {
          PdfText text = new PdfText(entry.getKey().toString(), font, blue, null, false, FONT_SIZE_DEFAULT, false);
          PdfParagraph parag = new PdfParagraph(text, null,
              entry.getValue() == null ? null : entry.getValue().toString(), null);
          paragraphes.add(parag);
        }
        System.out.println();
      }
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return paragraphes;

  }

  @Override
  public Table createPdfTable(HashMap<String, Object> cellHmap, String type) {

    PdfFont font;
    ClassLoader classLoader = getClass().getClassLoader();
    File file = new File(classLoader.getResource("resources/fonts/calibri.ttf").getFile());
    try {
      font = PdfFontFactory.createFont(file.getPath());
      Color lightGrey = new DeviceRgb(LIGHT_GREY_RED_COMPONENT, LIGHT_GREY_GREEN_COMPONENT, LIGHT_GREY_BLUE_COMPONENT);
      Color grey = new DeviceRgb(GREY_RED_COMPONENT, GREY_GREEN_COMPONENT, GREY_BLUE_COMPONENT);
      if (type.equals("icApproval")) {
        float[] pointColumnWidth = {COLUMN_WIDTH_WIDE, COLUMN_WIDTH_NARROW, COLUMN_WIDTH_WIDE, COLUMN_WIDTH_NARROW};
        Table icApprovalTable = new Table(pointColumnWidth);
        Iterator<Entry<String, Object>> it = cellHmap.entrySet().iterator();
        while (it.hasNext()) {
          Map.Entry entry = (Map.Entry) it.next();
          PdfCell cia1 = new PdfCell(entry.getKey().toString(), TextAlignment.LEFT, lightGrey, font,
              new DeviceRgb(BLACK_COMPONENT, BLACK_COMPONENT, BLACK_COMPONENT), FONT_SIZE_DEFAULT);
          icApprovalTable.addCell(cia1);

          PdfCell cia2 = new PdfCell(entry.getValue().toString(), TextAlignment.RIGHT, lightGrey,
              null,
              new DeviceRgb(BLACK_COMPONENT, BLACK_COMPONENT, BLACK_COMPONENT), FONT_SIZE_DEFAULT);
          icApprovalTable.addCell(cia2);
        }
        return icApprovalTable;
      } else if (type.equals("dealTeam")) {
        float[] tableColumnWidth = {COLUMN_WIDTH_MEDIUM, COLUMN_WIDTH_NARROW, COLUMN_WIDTH_MEDIUM, COLUMN_WIDTH_NARROW};
        Table dealTeamTable = new Table(tableColumnWidth);
        Iterator<Entry<String, Object>> it = cellHmap.entrySet().iterator();
        while (it.hasNext()) {
          Map.Entry entry = (Map.Entry) it.next();
          PdfCell dtc1 = new PdfCell(entry.getKey().toString(), TextAlignment.LEFT, lightGrey, font,
              new DeviceRgb(BLACK_COMPONENT, BLACK_COMPONENT, BLACK_COMPONENT), FONT_SIZE_DEFAULT);
          dealTeamTable.addCell(dtc1);

          PdfCell dtc2 = new PdfCell(entry.getValue().toString(), TextAlignment.RIGHT, lightGrey,
              null,
              new DeviceRgb(BLACK_COMPONENT, BLACK_COMPONENT, BLACK_COMPONENT), FONT_SIZE_NORMAL);
          dealTeamTable.addCell(dtc2);
        }
        return dealTeamTable;
      } else if (type.equals("phaseHistory")) {
        float[] pointColumnWidths = {COLUMN_WIDTH_EXTRA_NARROW, COLUMN_WIDTH_NARROW, COLUMN_WIDTH_EXTRA_NARROW, COLUMN_WIDTH_EXTRA_NARROW,
            COLUMN_WIDTH_EXTRA_NARROW, COLUMN_WIDTH_EXTRA_NARROW};
        Table phaseHistoryTable = new Table(pointColumnWidths);
        Iterator<Entry<String, Object>> it = cellHmap.entrySet().iterator();
        while (it.hasNext()) {
          Map.Entry entry = (Map.Entry) it.next();
          if (!entry.getKey().toString().contains("date")) {
            PdfCell cph1 = new PdfCell(entry.getKey().toString(), TextAlignment.CENTER, grey, null,
                null,
                FONT_SIZE_DEFAULT);
            phaseHistoryTable.addCell(cph1);
          } else {
            PdfCell cph7 = new PdfCell(entry.getValue().toString(), TextAlignment.CENTER, lightGrey,
                null,
                new DeviceRgb(BLACK_COMPONENT, BLACK_COMPONENT, BLACK_COMPONENT), FONT_SIZE_DEFAULT);
            phaseHistoryTable.addCell(cph7);
          }
        }
        return phaseHistoryTable;
      }
    } catch (IOException e) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e);
    }
    return null;

  }

  @Override
  public List<PdfParagraph> createNoticePdfParagraphs(HashMap<String, Object> hmap) {
    List<PdfParagraph> paragraphes = new ArrayList<PdfParagraph>();

    PdfFont font;
    ClassLoader classLoader = getClass().getClassLoader();

    try {

      font = PdfFontFactory.createFont(StandardFonts.HELVETICA);
      Iterator<Entry<String, Object>> it = hmap.entrySet().iterator();
      while (it.hasNext()) {
        Map.Entry entry = (Map.Entry) it.next();
        if (Arrays.asList("Title", "SubTitle", "TitleDate").contains(entry.getKey())) {
          PdfText mainHeader = new PdfText(entry.getValue().toString(), font, null, null, true, FONT_SIZE_SMALL,
              false);
          PdfParagraph mainHeaderParag = new PdfParagraph(mainHeader, TextAlignment.CENTER, null,
              null);
          mainHeaderParag.setFontSize(FONT_SIZE_SMALL);
          paragraphes.add(mainHeaderParag);
        } else if (Arrays.asList("Remark", "Presentation", "Purpose").contains(entry.getKey())) {
          PdfText mainHeader = new PdfText(
              entry.getValue() == null ? null : entry.getValue().toString(),
              font, null, null, false, FONT_SIZE_DEFAULT, false);
          PdfParagraph mainHeaderParag = new PdfParagraph(mainHeader, null, null, null);
          mainHeaderParag.setPaddingLeft(PADDING_LARGE);
          mainHeaderParag.setFontSize(FONT_SIZE_SMALL);
          paragraphes.add(mainHeaderParag);
        } else if (entry.getKey().equals("Management fees table title")) {
          PdfText mainHeader = new PdfText(
              entry.getValue() == null ? null : entry.getValue().toString(),
              font, null, null, true, FONT_SIZE_DEFAULT, false);
          PdfParagraph parag = new PdfParagraph(mainHeader, null, null, null);
          parag.setPaddingLeft(PADDING_EXTRA_LARGE);
          parag.setFontSize(FONT_SIZE_SMALL);
          paragraphes.add(parag);
        } else if (entry.getKey().equals("7.Signature:") || entry.getKey().equals("4.Signature:")) {
          PdfText mainHeader = new PdfText(entry.getKey().toString(), font, null, null, true, FONT_SIZE_DEFAULT,
              false);
          PdfParagraph parag = new PdfParagraph(mainHeader, null, entry.getValue().toString(),
              null);
          parag.setFontSize(FONT_SIZE_SMALL);
          paragraphes.add(parag);

        } else if (entry.getKey().equals("signatureContact")) {

          for (String signature : (List<String>) entry.getValue()) {
            String content = "Authorised Signatory(s)\n" + Jsoup.parse(signature).text();
            PdfText mainHeader = new PdfText("", font, null, null, true, FONT_SIZE_DEFAULT, false);
            PdfParagraph parag = new PdfParagraph(mainHeader, null, content, null);
            parag.setBorderBottom(new SolidBorder(1));
            parag.setFontSize(FONT_SIZE_SMALL);

            parag.add("\n \n \n \n \n \n \n \n \n \n \n \n");
            paragraphes.add(parag);
          }
        } else if (entry.getKey().equals("Opening")) {
          PdfText text = new PdfText("", font, null, null, true, FONT_SIZE_DEFAULT, false);
          PdfParagraph parag = new PdfParagraph(text, null,
              entry.getValue() == null ? null : entry.getValue().toString(), null);
          parag.setFontSize(FONT_SIZE_SMALL);
          paragraphes.add(parag);
        } else {
          PdfText text = new PdfText(entry.getKey().toString(), font, null, null, true, FONT_SIZE_DEFAULT, false);
          PdfParagraph parag = new PdfParagraph(text, null,
              entry.getValue() == null ? null : entry.getValue().toString(), null);
          parag.setFontSize(FONT_SIZE_SMALL);
          paragraphes.add(parag);
        }
        System.out.println("*******");
      }
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return paragraphes;
  }


  @Override
  public List<PdfParagraph> createMissionPdfParagraphs(HashMap<String, Object> hmap) {
    List<PdfParagraph> paragraphes = new ArrayList<PdfParagraph>();

    PdfFont font;

    try {

      font = PdfFontFactory.createFont(StandardFonts.HELVETICA);
      Iterator<Entry<String, Object>> it = hmap.entrySet().iterator();
      while (it.hasNext()) {
        Map.Entry entry = (Map.Entry) it.next();
        if (Arrays.asList("Title", "SubTitle", "TitleDate").contains(entry.getKey())) {
          PdfText mainHeader = new PdfText(entry.getValue().toString(), font, null, null, true, FONT_SIZE_MEDIUM,
              false);
          PdfParagraph mainHeaderParag = new PdfParagraph(mainHeader, TextAlignment.CENTER, null,
              null);
          mainHeaderParag.setFontSize(FONT_SIZE_SEMI_SMALL);
          paragraphes.add(mainHeaderParag);
        } else if (Arrays.asList("Remark", "Presentation", "Purpose").contains(entry.getKey())) {
          PdfText mainHeader = new PdfText(
              entry.getValue() == null ? null : entry.getValue().toString(),
              font, null, null, false, FONT_SIZE_DEFAULT, false);
          PdfParagraph mainHeaderParag = new PdfParagraph(mainHeader, null, null, null);
          mainHeaderParag.setPaddingLeft(PADDING_LARGE);
          mainHeaderParag.setFontSize(FONT_SIZE_SMALL);
          paragraphes.add(mainHeaderParag);
        } else if (entry.getKey().equals("Management fees table title")) {
          PdfText mainHeader = new PdfText(
              entry.getValue() == null ? null : entry.getValue().toString(),
              font, null, null, true, FONT_SIZE_DEFAULT, false);
          PdfParagraph parag = new PdfParagraph(mainHeader, null, null, null);
          parag.setPaddingLeft(PADDING_EXTRA_LARGE);
          parag.setFontSize(FONT_SIZE_SMALL);
          paragraphes.add(parag);
        } else if (entry.getKey().equals("7.Signature:") || entry.getKey().equals("4.Signature:")) {
          PdfText mainHeader = new PdfText(entry.getKey().toString(), font, null, null, true, FONT_SIZE_DEFAULT,
              false);
          PdfParagraph parag = new PdfParagraph(mainHeader, null, entry.getValue().toString(),
              null);
          parag.setFontSize(FONT_SIZE_SMALL);
          paragraphes.add(parag);

        } else if (entry.getKey().equals("signatureContact")) {

          for (String signature : (List<String>) entry.getValue()) {
            String content = "Authorised Signatory(s)\n" + Jsoup.parse(signature).text();
            PdfText mainHeader = new PdfText("", font, null, null, true, FONT_SIZE_DEFAULT, false);
            PdfParagraph parag = new PdfParagraph(mainHeader, null, content, null);
            parag.setBorderBottom(new SolidBorder(1));
            parag.setFontSize(FONT_SIZE_SMALL);

            parag.add("\n \n \n \n \n \n \n \n \n \n \n \n");
            paragraphes.add(parag);
          }
        } else if (entry.getKey().equals("Opening")) {
          PdfText text = new PdfText("", font, null, null, true, FONT_SIZE_DEFAULT, false);
          PdfParagraph parag = new PdfParagraph(text, null,
              entry.getValue() == null ? null : entry.getValue().toString(), null);
          parag.setFontSize(FONT_SIZE_SMALL);
          paragraphes.add(parag);
        } else {
          PdfText text = new PdfText(entry.getKey().toString(), font, null, null, true, FONT_SIZE_DEFAULT, false);
          PdfParagraph parag = new PdfParagraph(text, null,
              entry.getValue() == null ? null : entry.getValue().toString(), null);
          parag.setFontSize(FONT_SIZE_SMALL);
          paragraphes.add(parag);
        }
        System.out.println("*******");
      }
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return paragraphes;
  }

  @Override
  public Table createNoticeTable(HashMap<String, Object> cellHmap, String type) {
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);

    if (type.equals("breakdown")) {
      return createNoticeBreakDownTable(cellHmap);
    } else if (type.equals("breakdownBold")) {
      return createNoticeBreakdownBoldTable(cellHmap);
    } else if (type.equals("accountDetails")) {
      float[] pointColumnWidth = {COLUMN_WIDTH_WIDE, COLUMN_WIDTH_EXTRA_WIDE};
      return getTwoCellTable(cellHmap, pointColumnWidth);
    } else if (type.equals("breakdownDistribution")) {
      float[] pointColumnWidth = {COLUMN_WIDTH_EXTRA_WIDE, COLUMN_WIDTH_WIDE};
      return getTwoCellTable(cellHmap, pointColumnWidth);
    } else if (type.equals("distributionTable")) {
      return createNoticeDistributionTable(cellHmap, numberFormat);
    } else if (type.equals("mgtFees")) {
      return createMgtFeesTable(cellHmap, numberFormat);
    }
    return null;

  }

  public Table createMgtFeesTable(HashMap<String, Object> cellHmap, NumberFormat numberFormat) {
    float[] pointColumnWidth = {COLUMN_WIDTH_WIDE_PLUS, COLUMN_WIDTH_MEDIUM, COLUMN_WIDTH_MEDIUM, COLUMN_WIDTH_MEDIUM, COLUMN_WIDTH_MEDIUM};
    Table breakdownTable = new Table(pointColumnWidth);
    Iterator<Entry<String, Object>> it = cellHmap.entrySet().iterator();
    while (it.hasNext()) {
      Entry entry = (Entry) it.next();
      Cell cell = new Cell(1, 1);

      if (entry.getValue().toString().equals("Header")) {
        cell.setBold();
        cell.add(new Paragraph(entry.getKey().toString()));
        breakdownTable.addCell(cell);
      } else {
        InvestorContributionDto row = (InvestorContributionDto) entry.getValue();
        cell.add(new Paragraph(entry.getKey().toString()));
        cell.setBold();
        Cell totalCapitalCallCell = new Cell(1, 1);
        Cell lpShareEuroCell = new Cell(1, 1);
        Cell lpSharePercentCell = new Cell(1, 1);
        Cell remarksCell = new Cell(row.getSubContributions().size() + 1, 1);
        totalCapitalCallCell
            .add(new Paragraph((row.getTotalAmount() != null && row.getTotalAmount() != 0)
                ? numberFormat.format(row.getTotalAmount()) : "N/A"));
        lpShareEuroCell
            .add(new Paragraph((row.getShareInEuro() != null && row.getShareInEuro() != 0)
                ? numberFormat.format(row.getShareInEuro()) : "N/A"));
        lpSharePercentCell
            .add(new Paragraph((row.getSharePercentage() != null && row.getSharePercentage() != 0)
                ? numberFormat.format(row.getSharePercentage())
                : "N/A"));
        remarksCell
            .add(new Paragraph(row.getRemark() != null ? Jsoup.parse(row.getRemark()).text()
                : "N/A"));
        remarksCell.setTextAlignment(TextAlignment.CENTER);
        breakdownTable.addCell(cell);
        breakdownTable.addCell(totalCapitalCallCell);
        breakdownTable.addCell(lpShareEuroCell);
        breakdownTable.addCell(lpSharePercentCell);
        breakdownTable.addCell(remarksCell);

        for (InvestorContributionDto subContribution : row.getSubContributions()) {
          Cell cell0 = new Cell(1, 1);
          Cell cell1 = new Cell(1, 1);
          Cell cell2 = new Cell(1, 1);
          Cell cell3 = new Cell(1, 1);
          cell0.add(new Paragraph(subContribution.getLabel()));
          cell1.add(new Paragraph((subContribution.getTotalAmount() != null
              && subContribution.getTotalAmount() != 0)
              ? numberFormat.format(subContribution.getTotalAmount())
              : "N/A"));
          cell2.add(new Paragraph((subContribution.getShareInEuro() != null
              && subContribution.getShareInEuro() != 0)
              ? numberFormat.format(subContribution.getShareInEuro())
              : "N/A"));
          cell3.add(new Paragraph((subContribution.getSharePercentage() != null
              && subContribution.getSharePercentage() != 0)
              ? numberFormat.format(subContribution.getSharePercentage())
              : "N/A"));
          breakdownTable.addCell(cell0);
          breakdownTable.addCell(cell1);
          breakdownTable.addCell(cell2);
          breakdownTable.addCell(cell3);
        }
      }

      breakdownTable.setFontSize(FONT_SIZE_SMALL);

    }
    return breakdownTable;
  }

  public Table createNoticeDistributionTable(HashMap<String, Object> cellHmap, NumberFormat numberFormat) {
    float[] pointColumnWidth = {COLUMN_WIDTH_MEDIUM, COLUMN_WIDTH_MEDIUM, COLUMN_WIDTH_MEDIUM, COLUMN_WIDTH_MEDIUM};
    Table breakdownTable = new Table(pointColumnWidth);
    Iterator<Entry<String, Object>> it = cellHmap.entrySet().iterator();
    while (it.hasNext()) {
      Entry entry = (Entry) it.next();
      Cell cell = new Cell(1, 1);

      if (entry.getValue().toString().equals("Header")) {
        cell.setBold();
        cell.add(new Paragraph(entry.getKey().toString()));
        breakdownTable.addCell(cell);
      } else {
        InvestorContributionDto dist = (InvestorContributionDto) entry.getValue();
        for (InvestorContributionDto subContribution : dist.getSubContributions()) {
          Cell cell0 = new Cell(1, 1);
          Cell cell1 = new Cell(1, 1);
          Cell cell2 = new Cell(1, 1);
          Cell cell3 = new Cell(1, 1);
          cell0.add(new Paragraph(subContribution.getLabel()));
          cell1.add(new Paragraph((subContribution.getTotalAmount() != null
              && subContribution.getTotalAmount() != 0)
              ? numberFormat.format(subContribution.getTotalAmount())
              : "N/A"));
          cell2.add(new Paragraph((subContribution.getShareInEuro() != null
              && subContribution.getShareInEuro() != 0)
              ? numberFormat.format(subContribution.getShareInEuro())
              : "N/A"));
          cell3.add(new Paragraph((subContribution.getSharePercentage() != null
              && subContribution.getSharePercentage() != 0)
              ? numberFormat.format(subContribution.getSharePercentage())
              : "N/A"));
          breakdownTable.addCell(cell0);
          breakdownTable.addCell(cell1);
          breakdownTable.addCell(cell2);
          breakdownTable.addCell(cell3);
        }
        Cell title = new Cell(1, 1);
        Cell totalDist = new Cell(1, 1);
        Cell lpShareEuroCell = new Cell(1, 1);
        Cell lpSharePercentCell = new Cell(1, 1);
        title.add(new Paragraph("Total Distribution"));
        totalDist.add(
            new Paragraph((dist.getTotalAmount() != null && dist.getTotalAmount() != 0) ? numberFormat.format(
                dist.getTotalAmount()) : "N/A"));
        lpShareEuroCell.add(
            new Paragraph((dist.getShareInEuro() != null && dist.getShareInEuro() != 0) ? numberFormat.format(
                dist.getShareInEuro()) : "N/A"));
        lpSharePercentCell
            .add(new Paragraph((dist.getSharePercentage() != null && dist.getSharePercentage() != 0)
                ? numberFormat.format(dist.getSharePercentage())
                : "N/A"));
        breakdownTable.addCell(title);
        breakdownTable.addCell(totalDist);
        breakdownTable.addCell(lpShareEuroCell);
        breakdownTable.addCell(lpSharePercentCell);
      }
      breakdownTable.setFontSize(FONT_SIZE_SMALL);
    }
    return breakdownTable;
  }

  public Table getTwoCellTable(HashMap<String, Object> cellHmap, float[] pointColumnWidth) {
    Table table = new Table(pointColumnWidth);
    Iterator<Entry<String, Object>> it = cellHmap.entrySet().iterator();
    while (it.hasNext()) {
      Entry entry = (Entry) it.next();
      Cell cell = new Cell(1, 1);
      cell.add(new Paragraph(entry.getKey().toString()));
      cell.setTextAlignment(TextAlignment.LEFT);
      cell.setFontSize(FONT_SIZE_SMALL);
      Cell cell2 = new Cell(1, 1);
      cell2.add(new Paragraph(entry.getValue().toString()));
      cell2.setTextAlignment(TextAlignment.LEFT);
      cell2.setFontSize(FONT_SIZE_SMALL);
      cell.setBorder(Border.NO_BORDER);
      cell2.setBorder(Border.NO_BORDER);
      table.addCell(cell);
      table.addCell(cell2);
    }
    return table;
  }

  public Table createNoticeBreakdownBoldTable(HashMap<String, Object> cellHmap) {
    float[] pointColumnWidth = {COLUMN_WIDTH_EXTRA_WIDE, COLUMN_WIDTH_WIDE};
    Table breakdownBoldTable = new Table(pointColumnWidth);
    Iterator<Entry<String, Object>> it = cellHmap.entrySet().iterator();
    while (it.hasNext()) {
      Entry entry = (Entry) it.next();
      Cell cell = new Cell(1, 1);
      cell.add(new Paragraph(entry.getKey().toString()));
      cell.setTextAlignment(TextAlignment.LEFT);
      cell.setBold();
      cell.setFontSize(FONT_SIZE_SMALL);
      Cell cell2 = new Cell(1, 1);
      cell2.add(new Paragraph(entry.getValue().toString()));
      cell2.setTextAlignment(TextAlignment.RIGHT);
      cell2.setFontSize(FONT_SIZE_SMALL);
      if (entry.getKey()
          .equals(
              "NET DISBURSEMENT TO BE PAID BY FPS AVERROES FINANCE III TO THE PARTNERSHIP:")) {
        cell.setBorder(Border.NO_BORDER);
        cell.setBorderLeft(new SolidBorder(1));
        cell.setBorderBottom(new SolidBorder(1));
        cell.setBorderTop(new SolidBorder(1));
        cell2.setBorder(Border.NO_BORDER);
        cell2.setBorderRight(new SolidBorder(1));
        cell2.setBorderBottom(new SolidBorder(1));
        cell2.setBorderTop(new SolidBorder(1));
      } else {
        cell.setBorder(Border.NO_BORDER);
        cell2.setBorder(Border.NO_BORDER);
      }
      breakdownBoldTable.addCell(cell);
      breakdownBoldTable.addCell(cell2);
    }
    return breakdownBoldTable;
  }

  public Table createNoticeBreakDownTable(HashMap<String, Object> cellHmap) {
    float[] pointColumnWidth = {COLUMN_WIDTH_EXTRA_WIDE, COLUMN_WIDTH_NARROW};
    Table breakdownTable = new Table(pointColumnWidth);
    Iterator<Entry<String, Object>> it = cellHmap.entrySet().iterator();
    while (it.hasNext()) {
      Entry entry = (Entry) it.next();
      Cell cell = new Cell(1, 1);
      cell.add(new Paragraph(entry.getKey().toString()));
      cell.setTextAlignment(TextAlignment.LEFT);
      cell.setFontSize(FONT_SIZE_SMALL);
      Cell cell2 = new Cell(1, 1);
      cell2.add(new Paragraph(entry.getValue().toString()));
      cell2.setTextAlignment(TextAlignment.RIGHT);
      cell2.setFontSize(FONT_SIZE_SMALL);
      cell.setBorder(Border.NO_BORDER);
      cell2.setBorder(Border.NO_BORDER);
      if (entry.getValue().toString().equals("Amount")) {
        cell2.setBold();
      }
      breakdownTable.addCell(cell);
      breakdownTable.addCell(cell2);
    }
    return breakdownTable;
  }
}
