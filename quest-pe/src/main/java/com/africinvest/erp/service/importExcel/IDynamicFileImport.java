package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.SheetColumnDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

public interface IDynamicFileImport {

  SheetColumnDto getSheetsAndColumnsFromFile(InputStream fileInputStream, int rowNumber)
      throws IOException, InvalidFormatException;

  DocumentDto generateTemplateFromFile(ImportTypeEnum type, InputStream fileInputStream, Long templateId,
      String sheetName, List<String> selectedSheets, List<String> selectedFileColumns,
      List<String> selectedTemplateColumns)
      throws DocumentNotFoundException, IOException, InvalidFormatException, InterruptedException;

  void sendFileExcessRowsNotification(ImportTypeEnum type, InputStream fileInputStream, List<String> selectedSheets,
      AIUser currentUser) throws IOException, InvalidFormatException;

  DocumentDto getTemplateDocument(ImportTypeEnum importType, Long id) throws InterruptedException;
}
