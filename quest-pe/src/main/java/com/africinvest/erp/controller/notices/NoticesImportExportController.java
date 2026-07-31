package com.africinvest.erp.controller.notices;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.notice.NoticeFilterDto;
import com.africinvest.erp.dto.notice.NoticeImportTemplateDto;
import com.africinvest.erp.dto.notice.NoticePdfDataDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.exportExcelCSV.INoticeExportService;
import com.africinvest.erp.service.exportExcelCSV.INoticeTemplateExportService;
import com.africinvest.erp.service.importExcel.INoticeImport;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;


@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/notices")
public class NoticesImportExportController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final SessionBean session;

  private final INoticeImport iNoticeImport;

  private final INoticeExportService noticeExportService;
  private final INoticeTemplateExportService noticeTemplateExportService;

  @Value("${application.temporaryFileImport}")
  private String importPath;


  @PostMapping(value = "/import/templates/generate")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> generateImportTemplate(
      HttpServletRequest request,
      HttpServletResponse response, @RequestBody NoticeImportTemplateDto configDto) {
    try {
      DocumentDto document = noticeTemplateExportService.exportNoticeTemplate(request, response, configDto);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/import")
  public void sendFileToImportService(MultipartHttpServletRequest request)
      throws IllegalStateException, IOException {
    Iterator<String> itr = request.getFileNames();
    MultipartFile mpf;
    while (itr.hasNext()) {
      mpf = request.getFile(itr.next());
      String filePath = importPath + mpf.getOriginalFilename();
      File convFile = new File(filePath);
      mpf.transferTo(convFile);
      iNoticeImport.importNotices(convFile, session.getUser());
    }
  }

  @PostMapping(value = "/export")
  public ResponseEntity<DocumentDto> exportNoticeDetails(@RequestBody NoticeFilterDto filter) {

    try {
      return new ResponseEntity<>(noticeExportService.exportNoticeDetails(filter),
          HttpStatus.OK);
    } catch (IOException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


  @PostMapping(value = "/documents")
  public ResponseEntity<DocumentDto> printNoticeDocument(@RequestBody NoticePdfDataDto data) {
    return new ResponseEntity<>(noticeExportService.getNoticeDocument(data),
        HttpStatus.OK);
  }
}
