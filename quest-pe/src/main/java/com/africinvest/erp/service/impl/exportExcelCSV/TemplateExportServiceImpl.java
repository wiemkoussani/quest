package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.exception.TemplateInstanceNotFoundException;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.exportExcelCSV.ITemplateExportService;
import com.africinvest.utils.FileUtils;
import java.io.FileOutputStream;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TemplateExportServiceImpl implements ITemplateExportService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final TemplateInstanceRepository templateInstanceRepository;
  private final DocumentRepository documentRepository;
  private final DocumentMapper documentMapper;
  @Value("${application.temporaryFileImport}")
  private String exportPath;

  @Override
  @Transactional
  public DocumentDto exportTemplate(Long templateId)
      throws DocumentNotFoundException, TemplateInstanceNotFoundException {
    TemplateInstance templateInstance = templateInstanceRepository
        .findFirstByTemplateIdOrderByCreationTimeDesc(templateId);
    if (templateInstance == null) {
      throw new TemplateInstanceNotFoundException();
    }
    DocumentDto documentDto = new DocumentDto();
    try {
      documentDto = constructSchemaFileFromTemplate(templateInstance);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Transactional
  public DocumentDto constructSchemaFileFromTemplate(TemplateInstance templateInstance)
      throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xlsx";
    String sheetName = templateInstance.getTemplate().getName();

    XSSFWorkbook wb = new XSSFWorkbook();
    XSSFSheet sheet = wb.createSheet(sheetName);

    JSONObject schema = new JSONObject(templateInstance.getRepresentation());
    JSONArray components = schema.getJSONArray("components");
    XSSFRow header = sheet.createRow(0);

    XSSFCell headerCell = header.createCell(0);
    headerCell.setCellValue("Indicators Group");
    headerCell = header.createCell(1);
    headerCell.setCellValue("Metric");

    for (int i = 0; i < components.length(); i++) {
      JSONArray fieldsetComponents = components.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < fieldsetComponents.length(); j++) {
        XSSFRow row = sheet.createRow(sheet.getLastRowNum() + 1);
        XSSFCell groupCell = row.createCell(0);
        groupCell.setCellValue(components.getJSONObject(i).getString("label"));
        XSSFCell fieldCell = row.createCell(1);
        fieldCell.setCellValue(fieldsetComponents.getJSONObject(j).getString("label"));
      }
    }
    sheet.autoSizeColumn(0);
    sheet.autoSizeColumn(1);
    FileOutputStream fileOut = new FileOutputStream(filePath);
    wb.write(fileOut);
    fileOut.flush();
    fileOut.close();
    Document document = new Document("exportTemplate.csv", uniqueName + ".xlsx", filePath);
    DocumentDto documentDto = documentMapper.documentToDocumentDto(
        documentRepository.save(document));
    return documentDto;
  }
}
