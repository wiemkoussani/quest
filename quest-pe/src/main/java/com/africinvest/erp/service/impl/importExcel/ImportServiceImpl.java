package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.exception.NotAllowedFileContentType;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.utils.ImportNotificationUtilService;
import com.africinvest.utils.ImportUtils;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FilenameUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@Service
@RequiredArgsConstructor
public class ImportServiceImpl implements IImportService {

  private final DocumentRepository documentRepository;
  private final ImportNotificationUtilService importNotificationUtilService;
  private final DocumentMapper documentMapper;
  private final IDocumentService documentService;
  @Value("${application.temporaryFileImport}")
  private String importPath;

  public DocumentDto saveImportedFile(MultipartFile mpf, String originalName) throws IOException, NotAllowedFileContentType {
    Document document = documentService.processUploadedDocument(mpf, true);
    document.setDocumentName(originalName);
    Document savedDocument = documentRepository.save(document);
    return documentMapper.documentToDocumentDto(savedDocument);
  }

  public InputStream getFileInputStream(Long id) {
    Document document = documentRepository.findById(id).orElse(null);
    if (document == null) {
      return null;
    } else {
      return documentService.getInputStreamFromDocument(document);
    }
  }

  public DocumentDto getDocument(Long id) {
    Document document = documentRepository.findById(id).orElse(null);
    if (document == null) {
      return null;
    } else {
      return documentMapper.documentToDocumentDto(document);
    }
  }

  public Long updateFile(MultipartFile file, Long id) throws IOException {
    Document document = documentRepository.findById(id).orElse(null);
    if (document != null) {
      documentService.updateDocument(document, file);
    }
    return id;
  }

  public String getFileName(Long id) {
    Document document = documentRepository.findById(id).orElse(null);
    assert document != null;
    return document.getName();
  }

  public void deleteImportFiles(long fileId, long templateId) {
//    this.deleteImportFile(fileId);
//    this.deleteImportFile(templateId);
  }

  @Override
  public boolean checkFileInvalidFormatsAndSendNotification(ArrayList<String> excelExtensions,
      String fileName, AIUser user) {
    if (!excelExtensions.contains(FilenameUtils.getExtension(fileName))) {
      importNotificationUtilService.sendUnsupportedNotification(fileName,
          excelExtensions.stream().map(Object::toString).collect(Collectors.joining(" or ")), user);
      return true;
    }
    return false;
  }

  @Override
  public File getConvertedImportFile(MultipartHttpServletRequest request,
      ImportTypeEnum importTypeEnum, AIUser user) throws IOException {
    MultipartFile mpf = request.getFile(request.getFileNames().next());
    assert mpf != null;
    assert ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_TYPE) != null;
    if (this.checkFileInvalidFormatAndSendNotification(
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_TYPE),
        mpf.getOriginalFilename(), user)) {
      return null;
    } else {
      File convFile = new File(importPath + mpf.getOriginalFilename());
      mpf.transferTo(convFile);
      return convFile;
    }
  }

  public boolean checkFileInvalidFormatAndSendNotification(String excelExtension, String fileName,
      AIUser user) {
    if (!excelExtension.equals(FilenameUtils.getExtension(fileName))) {
      importNotificationUtilService.sendUnsupportedNotification(fileName, excelExtension, user);
      return true;
    }
    return false;
  }

  @Override
  public void writeWorkbooks(Long templateId, Long fileId, Workbook workbook1,
      Workbook workbook2) throws IOException {
    this.writeWorkbook(templateId, workbook1);
    this.writeWorkbook(fileId, workbook2);
  }

  @Override
  public void writeWorkbook(Long fileId, Workbook workbook) throws IOException {
    Document document = documentRepository.findById(fileId).orElse(null);
    if (document != null && document.getData() != null) {
      ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
      workbook.write(outputStream);
      workbook.close();
      document.setData(outputStream.toByteArray());
      documentRepository.save(document);
    }
  }
}
