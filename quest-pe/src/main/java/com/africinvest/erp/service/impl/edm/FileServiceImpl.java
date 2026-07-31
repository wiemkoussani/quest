package com.africinvest.erp.service.impl.edm;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.SheetCellDto;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.edm.IFileService;
import com.africinvest.utils.constants.DateFormatConstants;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.imageio.ImageIO;
import lombok.RequiredArgsConstructor;
import org.apache.poi.hslf.usermodel.HSLFSlide;
import org.apache.poi.hslf.usermodel.HSLFSlideShow;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xssf.model.StylesTable;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.extensions.XSSFCellFill;
import org.jopendocument.dom.spreadsheet.MutableCell;
import org.jopendocument.dom.spreadsheet.SpreadSheet;
import org.json.simple.JSONObject;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTColor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements IFileService {

  private static final int MAX_ROWS_ALLOWED = 300;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final DocumentRepository documentRepository;
  private int red;
  private int green;
  private int blue;

  @Override
  public ResponseEntity<byte[]> getFilePptx(Long id) throws FileNotFoundException {
    Document document = documentRepository.findById(id).orElse(null);

    if (document == null || document.getData() == null) {
      throw new FileNotFoundException("Document with id " + id + " not found");
    }

    try (ByteArrayInputStream inputStream = new ByteArrayInputStream(document.getData());
        ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream()) {

      boolean isPptx = this.isPptxFormat(document.getData());

      PdfDocument pdfDoc = new PdfDocument(new PdfWriter(pdfOutputStream));
      com.itextpdf.layout.Document documentPdf = new com.itextpdf.layout.Document(pdfDoc, PageSize.A4.rotate());
      Dimension pageSize = null;

      if (isPptx) {
        try (XMLSlideShow pptx = new XMLSlideShow(inputStream)) {
          pageSize = pptx.getPageSize();
          List<XSLFSlide> slidesList = pptx.getSlides();
          XSLFSlide[] slidesArray = slidesList.toArray(new XSLFSlide[0]);
          this.renderSlidesToPdf(slidesArray, pageSize, documentPdf);
        }
      } else {
        try (HSLFSlideShow ppt = new HSLFSlideShow(inputStream)) {
          pageSize = ppt.getPageSize();
          List<HSLFSlide> slidesList = ppt.getSlides();
          HSLFSlide[] slidesArray = slidesList.toArray(new HSLFSlide[0]);
          this.renderSlidesToPdf(slidesArray, pageSize, documentPdf);
        }
      }

      documentPdf.close();
      byte[] pdfBytes = pdfOutputStream.toByteArray();

      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_PDF);
      headers.setContentDispositionFormData("attachment", "converted.pdf");

      return ResponseEntity.ok()
          .headers(headers)
          .body(pdfBytes);

    } catch (IOException e) {
      logger.error("An error occurred", e);
      return ResponseEntity.status(500).body(null);
    }
  }

  private boolean isPptxFormat(byte[] data) {
    return data != null && data.length >= 4 && data[0] == 'P' && data[1] == 'K';
  }

  private void renderSlidesToPdf(Object[] slides, Dimension slideDimension, com.itextpdf.layout.Document documentPdf) throws IOException {
    for (Object slide : slides) {
      BufferedImage bufferedImage = new BufferedImage(
          slideDimension.width, slideDimension.height, BufferedImage.TYPE_INT_RGB);
      Graphics2D graphics = bufferedImage.createGraphics();

      graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

      if (slide instanceof XSLFSlide fSlide1) {
        fSlide1.draw(graphics);
      } else if (slide instanceof HSLFSlide fSlide) {
        fSlide.draw(graphics);
      }

      PageSize pdfPageSize = PageSize.A4.rotate();
      float pdfWidth = pdfPageSize.getWidth();
      float pdfHeight = pdfPageSize.getHeight();

      float scaleX = (pdfWidth * 0.9f) / slideDimension.width;
      float scaleY = (pdfHeight * 0.9f) / slideDimension.height;
      float scaleFactor = Math.min(scaleX, scaleY);

      float imageWidth = slideDimension.width * scaleFactor;
      float imageHeight = slideDimension.height * scaleFactor;

      ByteArrayOutputStream imageOutputStream = new ByteArrayOutputStream();
      ImageIO.write(bufferedImage, "png", imageOutputStream);
      byte[] imageBytes = imageOutputStream.toByteArray();

      com.itextpdf.layout.element.Image image = new com.itextpdf.layout.element.Image(ImageDataFactory.create(imageBytes));
      image.setWidth(imageWidth);
      image.setHeight(imageHeight);

      documentPdf.add(image);

      imageOutputStream.reset();
      graphics.dispose();
    }
  }

  @Override
  public List<JSONObject> getFileXlsxAsJson(Long id) {
    Document document = documentRepository.findById(id).orElse(null);
    if (document != null && document.getData() != null) {
      String fileName = document.getName();
      if (fileName.endsWith("xls") || fileName.endsWith("xlsx")) {
        return convertXlsxToJson(document);
      } else if (fileName.endsWith("ods")) {
        return convertOdsToJson(document);
      }
    }
    return Collections.emptyList();
  }

  public List<JSONObject> convertXlsxToJson(Document document) {
    String name = document.getDocumentName();
    List<String> nameParts = Arrays.asList(name.split("[.]"));
    boolean isXlsxFile = nameParts.get(nameParts.size() - 1).equalsIgnoreCase("xlsx");
    List<JSONObject> listSheet = new ArrayList<>();
    Workbook myWorkBook = null;

    try (InputStream inputStream = new ByteArrayInputStream(document.getData())) {
      myWorkBook = WorkbookFactory.create(inputStream);
    } catch (IOException | InvalidFormatException e) {
      logger.error("An error occurred", e);
    }

    for (int i = 0; i < myWorkBook.getNumberOfSheets(); i++) {
      Sheet mySheet = myWorkBook.getSheetAt(i);
      if (myWorkBook.isSheetVeryHidden(i)) {
        continue;
      }
      JSONObject sheetJson = getJsonObjectFromSheet(mySheet, isXlsxFile, myWorkBook);
      listSheet.add(sheetJson);
    }
    return listSheet;
  }

  public JSONObject getJsonObjectFromSheet(Sheet mySheet, boolean isXlsxFile, Workbook myWorkBook) {
    JSONObject sheetJson = new JSONObject();
    sheetJson.put("sheetName", mySheet.getSheetName());
    List<List<SheetCellDto>> sheetContentJson = new ArrayList<>();
    int nbRows = Math.min(mySheet.getLastRowNum(), MAX_ROWS_ALLOWED);
    for (int r = 0; r <= nbRows; r++) {
      List<SheetCellDto> rowListElement = new ArrayList<>();
      Row row = mySheet.getRow(r);
      if (row == null) {
        sheetContentJson.add(rowListElement);
        continue;
      }
      short cellNumber = row.getLastCellNum();
      for (int c = 0; c <= cellNumber; c++) {
        Cell cell = row.getCell(c);
        if (cell != null) {
          CellStyle cellStyle = cell.getCellStyle();
          short colIndex = (short) (cellStyle.getFillForegroundColor() - 7);
          HexColorAndBold hexColorAndBold = getHexColorAndBold(isXlsxFile, myWorkBook, cellStyle,
              colIndex);
          rowListElement.add(getSheetCellDtoFromCell(cell, hexColorAndBold.hexColor(), hexColorAndBold.bold()));

        } else {
          rowListElement.add(new SheetCellDto(" ", Cell.CELL_TYPE_BLANK, "#FFFFFF", false));
        }
      }
      sheetContentJson.add(rowListElement);
    }
    for (int f = 0; f < mySheet.getNumMergedRegions(); f++) {
      CellRangeAddress range = mySheet.getMergedRegion(f);
      if (range.getFirstRow() <= sheetContentJson.size()
          && range.getLastRow() <= sheetContentJson.size()) {
        SheetCellDto cell = sheetContentJson.get(range.getFirstRow()).get(range.getFirstColumn());
        cell.setIsMergedCell(true);
        cell.setFirstRowGroup(range.getFirstRow());
        cell.setFirstColGroup(range.getFirstColumn());
        cell.setRowGroupCount(range.getLastRow() - range.getFirstRow() + 1);
        cell.setColGroupCount(range.getLastColumn() - range.getFirstColumn() + 1);
        for (int l = range.getFirstRow() + 1; l <= range.getLastRow(); l++) {
          if (l <= sheetContentJson.size() - 1) {
            SheetCellDto rangeCell = sheetContentJson.get(l).get(range.getFirstColumn());
            rangeCell.setIsMergedLinkedCell(true);
            rangeCell.setColGroupCount(range.getLastColumn() - range.getFirstColumn() + 1);
          }
        }
      }
    }
    sheetJson.put("sheetContent", sheetContentJson);
    return sheetJson;
  }

  public HexColorAndBold getHexColorAndBold(boolean isXlsxFile, Workbook myWorkBook, CellStyle cellStyle, short colIndex) {
    String hexColor = null;
    Boolean bold = false;
    if (!isXlsxFile) {
      Color clr = cellStyle.getFillForegroundColorColor();
      if (clr == null) {
        hexColor = "#FFFFFF";
      } else {
        HSSFColor hCol = (HSSFColor) clr;
        short[] srgb = hCol.getTriplet();
        hexColor =
            (colIndex != 57) ? "#%02x%02x%02x".formatted(srgb[0], srgb[1], srgb[2])
                : "#FFFFFF";
        Font font = myWorkBook.getFontAt(cellStyle.getFontIndex());
        bold = font.getBold();
      }
    } else {
      XSSFCellStyle xssfStyle = (XSSFCellStyle) cellStyle;
      XSSFWorkbook wb = (XSSFWorkbook) myWorkBook;
      long fillId = xssfStyle.getCoreXf().getFillId();
      StylesTable stylesSource = wb.getStylesSource();
      XSSFCellFill fill = stylesSource.getFillAt((int) fillId);
      CTColor fgColor = fill.getCTFill().getPatternFill().getFgColor();
      if (fgColor != null) {
        if (fgColor.xgetRgb() != null) {
          if (fgColor.xgetRgb().getStringValue().length() == 6) {
            hexColor = "#" + fgColor.xgetRgb().getStringValue();
          } else {
            convert(fgColor.xgetRgb().getStringValue());
            hexColor = "#%02x%02x%02x".formatted(red, green, blue);
          }
        } else {
          if (fgColor != null) {
            if (fgColor.xgetRgb() != null) {
              if (fgColor.xgetRgb().getStringValue().length() == 6) {
                hexColor = "#" + fgColor.xgetRgb().getStringValue();
              } else {
                convert(fgColor.xgetRgb().getStringValue());
                hexColor = "#%02x%02x%02x".formatted(red, green, blue);
              }
            } else if (stylesSource.getTheme() != null) {
              // Check if the theme exists before trying to use it
              convert(String.valueOf(stylesSource.getTheme().getThemeColor((int) fgColor.getTheme())));
              hexColor = "#%02x%02x%02x".formatted(red, green, blue);
            } else {
              // Handle the case where there's no theme
              hexColor = "#FFFFFF";  // Default to white or another default color
            }
          }
        }
      }
      XSSFFont font = xssfStyle.getFont();
      bold = font.getBold();
    }
    HexColorAndBold hexColorAndBold = new HexColorAndBold(hexColor, bold);
    return hexColorAndBold;
  }

  public SheetCellDto getSheetCellDtoFromCell(Cell cell, String hexColor, Boolean bold) {
    SheetCellDto sheetCellDto;
    switch (cell.getCellType()) {
      case Cell.CELL_TYPE_STRING:
        sheetCellDto =
            new SheetCellDto(cell.getStringCellValue(), Cell.CELL_TYPE_STRING, hexColor,
                bold);
        break;
      case Cell.CELL_TYPE_NUMERIC:
        if (DateUtil.isCellDateFormatted(cell)) {
          DateFormat dateFormatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
          dateFormatter.setTimeZone(TimeZone.getDefault());
          sheetCellDto = new SheetCellDto(dateFormatter.format(cell.getDateCellValue()),
              Cell.CELL_TYPE_STRING, hexColor, bold);
        } else {
          sheetCellDto = new SheetCellDto(String.valueOf(cell.getNumericCellValue()),
              Cell.CELL_TYPE_NUMERIC, hexColor, bold);
        }
        break;
      case Cell.CELL_TYPE_BOOLEAN:
        sheetCellDto = new SheetCellDto(String.valueOf(cell.getBooleanCellValue()),
            Cell.CELL_TYPE_BOOLEAN, hexColor, bold);
        break;
      case Cell.CELL_TYPE_FORMULA:
        try {
          sheetCellDto = new SheetCellDto(String.valueOf(cell.getNumericCellValue()),
              Cell.CELL_TYPE_FORMULA, hexColor, bold);
        } catch (Exception e) {
          sheetCellDto = new SheetCellDto(" ", Cell.CELL_TYPE_BLANK, hexColor, bold);
        }
        break;
      default:
        sheetCellDto = new SheetCellDto(" ", Cell.CELL_TYPE_BLANK, hexColor, bold);
    }
    return sheetCellDto;
  }

  private void convert(String stringValue) {
    red = Integer.valueOf(stringValue.substring(2, 4), 16).intValue();
    green = Integer.valueOf(stringValue.substring(4, 6), 16).intValue();
    blue = Integer.valueOf(stringValue.substring(6, 8), 16).intValue();
  }

  public List<JSONObject> convertOdsToJson(Document document) {
    SpreadSheet spreadsheet;
    List<JSONObject> sheetList = new ArrayList<>();
    File tempFile = null;
    try (InputStream inputStream = new ByteArrayInputStream(document.getData())) {
      // Create a temporary file
      tempFile = File.createTempFile("spreadsheet", ".ods");
      try (FileOutputStream out = new FileOutputStream(tempFile)) {
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
          out.write(buffer, 0, bytesRead);
        }
      }
      spreadsheet = SpreadSheet.createFromFile(tempFile);
      for (int i = 0; i < spreadsheet.getSheetCount(); i++) {
        JSONObject sheetJson = new JSONObject();
        org.jopendocument.dom.spreadsheet.Sheet sheet = spreadsheet.getSheet(i);
        sheetJson.put("sheetName", sheet.getName());
        int colsNumber = sheet.getColumnCount();
        int rowsNumber = sheet.getRowCount();
        List<List<String>> sheetContent = new ArrayList<>();
        for (int rowIndex = 0; rowIndex < rowsNumber; rowIndex++) {
          List<String> rowListElement = new ArrayList<>();
          for (int colIndex = 0; colIndex < colsNumber; colIndex++) {
            MutableCell cell = spreadsheet.getSheet(i).getCellAt(colIndex, rowIndex);
            try {
              rowListElement.add(cell.getTextValue());
            } catch (Exception e) {
              rowListElement.add(" ");
            }
          }
          sheetContent.add(rowListElement);
        }
        sheetJson.put("sheetContent", sheetContent);
        sheetList.add(sheetJson);
      }
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return sheetList;
  }

  private record HexColorAndBold(String hexColor, Boolean bold) {

  }
}
