package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.exception.NotAllowedFileContentType;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

public interface IImportService {

  DocumentDto saveImportedFile(MultipartFile mpf, String originalName) throws IOException, NotAllowedFileContentType;

  InputStream getFileInputStream(Long id);

  DocumentDto getDocument(Long id);

  String getFileName(Long id);

  Long updateFile(MultipartFile file, Long id) throws IOException;

  void deleteImportFiles(long fileId, long templateId);

  boolean checkFileInvalidFormatsAndSendNotification(ArrayList<String> excelExtension,
      String fileName, AIUser user);

  File getConvertedImportFile(MultipartHttpServletRequest request, ImportTypeEnum importTypeEnum,
      AIUser user) throws IOException;

  void writeWorkbooks(Long templateId, Long fileId, Workbook workbook1, Workbook workbook2) throws IOException;

  void writeWorkbook(Long fileId, Workbook workbook) throws IOException;
}
