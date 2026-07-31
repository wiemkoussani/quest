package com.africinvest.erp.controller.notices;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.NoticeInfoDto;
import com.africinvest.erp.dto.importExcel.notice.ExtractedNoticeDto;
import com.africinvest.erp.dto.importExcel.notice.NoticesToImportDto;
import com.africinvest.erp.dto.notice.NoticeImportTemplateDto;
import com.africinvest.erp.exception.AccessRightsException;
import com.africinvest.erp.exception.AlreadyExistException;
import com.africinvest.erp.exception.BooleanException;
import com.africinvest.erp.exception.FundNotFoundException;
import com.africinvest.erp.exception.IncorrectException;
import com.africinvest.erp.exception.InvalidContentException;
import com.africinvest.erp.exception.MandatoryFieldException;
import com.africinvest.erp.exception.NotUniqueResultException;
import com.africinvest.erp.exception.ResultNotFoundException;
import com.africinvest.erp.service.exportExcelCSV.INoticeTemplateExportService;
import com.africinvest.erp.service.exportExcelCSV.INoticeTemplateGenerationService;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.erp.service.importExcel.INoticeImport;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/import/notices")
public class NoticeImportController {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.NOTICE;
  private final IImportService importService;
  private final INoticeImport noticeImport;
  private final SessionBean session;
  private final INoticeTemplateExportService noticeTemplateExportService;
  private final INoticeTemplateGenerationService noticeTemplateGenerationService;

  @PostMapping()
  public void sendFileToImportService(MultipartHttpServletRequest request)
      throws IllegalStateException, IOException {
    AIUser currentUser = session.getUser();
    File convFile = importService.getConvertedImportFile(request, importTypeEnum, currentUser);
    noticeImport.importNotices(convFile, currentUser);
  }

  @GetMapping(value = "/templates/{id}")
  public @ResponseBody ResponseEntity<List<ExtractedNoticeDto>> getNoticesFromDynamicTemplate(
      @PathVariable Long id) throws IllegalStateException {
    List<ExtractedNoticeDto> companies = noticeImport.getNoticesDynamic(id, session.getUser());
    return new ResponseEntity<>(companies, HttpStatus.OK);
  }

  @PostMapping(value = "/dynamic")
  public @ResponseBody ResponseEntity<List<EnabledEntity>> saveImportedNoticesDynamic(
      @RequestBody NoticesToImportDto noticesInfo)
      throws IOException, InvalidFormatException, FundNotFoundException {
    List<EnabledEntity> enabledEntities = noticeImport.saveNoticesDynamic(
        noticesInfo.getTemplateId(), noticesInfo.getFileId(), noticesInfo.getEntities(),
        noticesInfo.getEnabledEntities(), session.getUser());
    return new ResponseEntity<>(enabledEntities, HttpStatus.OK);
  }

  @PostMapping(value = "/templates/generate")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> generateCompanyImportTemplate(
      @RequestBody NoticeImportTemplateDto configDto)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    AIUser user = session.getUser();
    DocumentDto document = noticeTemplateExportService.exportNoticeTemplate(configDto, user);
    if (document == null) {
      return new ResponseEntity<>(document, HttpStatus.BAD_REQUEST);
    } else {
      return new ResponseEntity<>(document, HttpStatus.OK);
    }
  }

  @PostMapping(value = "/templates/files")
  public @ResponseBody ResponseEntity<DocumentDto> getTemplateFromFile(
      @RequestBody NoticeInfoDto noticeInfoDto)
      throws IllegalStateException, IOException, InvalidFormatException, InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    InputStream fileInputStream = importService.getFileInputStream(noticeInfoDto.getFileId());
    AIUser user = session.getUser();
    DocumentDto generatedTemplate = noticeTemplateGenerationService.generateTemplateFromFile(fileInputStream,
        noticeInfoDto.getTemplateId(), noticeInfoDto.getFundId(), user);
    return new ResponseEntity<>(generatedTemplate, HttpStatus.OK);
  }
}
