package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.exportExcelCSV.IImpactExportService;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.TemplateExportHeaderUtils;
import com.africinvest.utils.TemplateExportImpactHeaderUtils;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.ss.util.CellReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImpactExportServiceImpl implements IImpactExportService {

  public static final int MIN_ROWS = 500;
  public static final int HEADER_ROW_LIMIT = 10;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final DocumentRepository documentRepository;
  private final IDataValidationService dataValidationService;
  private final CompanyRepository companyRepository;
  private final DocumentMapper documentMapper;
  @Value("${application.temporaryFileImport}")
  private String exportPath;

  @Override
  public DocumentDto exportTemplate(HttpServletRequest request, HttpServletResponse response,
      String financialSector)
      throws DocumentNotFoundException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xls";
    HSSFWorkbook wb = new HSSFWorkbook();
    createParamSheet(wb, companyRepository.findAllShortNames());
    HSSFSheet sheet = wb
        .createSheet(
            "Impacts" + financialSector.substring(0, 1).toUpperCase() + financialSector.substring(
                1));
    HSSFRow headersRow = sheet.createRow(0);
    HSSFCell headerCell = null;
    CellStyle style = wb.createCellStyle();
    style.setAlignment(HorizontalAlignment.CENTER);
    CellStyle numberStyle = wb.createCellStyle();
    numberStyle.setAlignment(HorizontalAlignment.CENTER);
    numberStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("#,##0.00"));
    List<String> headers = new ArrayList<String>();
    if (financialSector.equalsIgnoreCase("classic")) {
      headers = TemplateExportImpactHeaderUtils.getImpactClassicHeaders();
    } else if (financialSector.equalsIgnoreCase("banking")) {
      headers = TemplateExportImpactHeaderUtils.getImpactBankingHeaders();
    } else if (financialSector.equalsIgnoreCase("insurance")) {
      headers = TemplateExportImpactHeaderUtils.getImpactInsuranceHeaders();
    }
    List<String> numberHeaders = TemplateExportImpactHeaderUtils.getImpactNumberHeaders();
    for (String header : headers) {
      headerCell = headersRow.createCell(headers.indexOf(header));
      if (TemplateExportHeaderUtils.getInvestorRequiredHeadersOld().contains(header)) {
        headerCell.setCellValue(header + " (*)");
      } else {
        headerCell.setCellValue(header);
      }
      headerCell.setCellStyle(style);
      sheet.autoSizeColumn(headers.indexOf(header));
    }
    for (String header : headers) {
      if (numberHeaders.indexOf(header) >= 0) {
        for (int j = 1; j < HEADER_ROW_LIMIT; j++) {
          HSSFCell cell;
          if (sheet.getRow(j) != null) {
            cell = sheet.getRow(j).createCell(headers.indexOf(header));
          } else {
            cell = sheet.createRow(j).createCell(headers.indexOf(header));
          }
          cell.setCellStyle(numberStyle);
        }
      }
    }
    HSSFRow firstRow = null;
    if (sheet.getRow(1) != null) {
      firstRow = sheet.getRow(1);
    } else {
      firstRow = sheet.createRow(1);
    }
    DataValidation validation = null;
    List<String> dropdownHeaders = (financialSector.equalsIgnoreCase("classic"))
        ? TemplateExportImpactHeaderUtils.getImpactDropdownHeaders()
        : TemplateExportImpactHeaderUtils.getImpactWithApprovalDropdownHeaders();
    setSheetValidation(dropdownHeaders, firstRow, headers, sheet);
    wb.setSheetHidden(0, true);
    wb.setActiveSheet(1);
    DocumentDto documentDto = null;
    documentDto = createFile(financialSector, filePath, wb, uniqueName, documentDto);
    return documentDto;
  }

  public DocumentDto createFile(String financialSector, String filePath, HSSFWorkbook wb, String uniqueName, DocumentDto documentDto) {
    try {
      FileOutputStream fileOut = new FileOutputStream(filePath);
      wb.write(fileOut);
      fileOut.flush();
      fileOut.close();
      Document document = new Document(
          "Impacts" + financialSector.substring(0, 1).toUpperCase() + financialSector.substring(1)
              + ".xls",
          uniqueName + ".xls", filePath);
      documentDto = documentMapper.documentToDocumentDto(documentRepository.save(document));
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  public void setSheetValidation(List<String> dropdownHeaders, HSSFRow firstRow, List<String> headers, HSSFSheet sheet) {
    DataValidation validation;
    for (String header : dropdownHeaders) {
      validation = dataValidationService.generateExcelValidationByField(header.toLowerCase(),
          firstRow,
          headers.indexOf(header));
      sheet.addValidationData(validation);
    }
    HSSFRow row = null;
    for (int i = 1; i < MIN_ROWS; i++) {
      row = sheet.getRow(i);
      if (row == null) {
        row = sheet.createRow(i);
      }
      DataValidationHelper dvHelper = sheet.getDataValidationHelper();

      DataValidationConstraint dvConstraint = dvHelper.createFormulaListConstraint("companies");
      CellRangeAddressList addressList = new CellRangeAddressList(i, i, headers.indexOf("Company"),
          headers.indexOf("Company"));
      validation = dvHelper.createValidation(dvConstraint, addressList);
      validation.setShowErrorBox(true);
      validation.createErrorBox("Invalid Data", "Please provide valid data from the list.");
      sheet.addValidationData(validation);

    }
  }

  private void createParamSheet(HSSFWorkbook workbook, List<String> params) {
    HSSFSheet sheet = workbook.createSheet("ParamSheet");
    HSSFRow row;
    Name namedRange;
    String colLetter;
    String reference;

    int c = 0;
    int r = 0;
    for (String key : params) {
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
    reference = "ParamSheet!$" + colLetter + "$1:$" + colLetter + "$" + r;
    namedRange.setRefersToFormula(reference);
  }

}
