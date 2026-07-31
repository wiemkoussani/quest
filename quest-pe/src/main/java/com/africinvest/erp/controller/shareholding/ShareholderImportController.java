package com.africinvest.erp.controller.shareholding;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.capTable.ExtractedCapTableDto;
import com.africinvest.erp.dto.importExcel.notice.CapTablesToImportDto;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.exportExcelCSV.IShareholdingExportService;
import com.africinvest.erp.service.importExcel.IDynamicFileImport;
import com.africinvest.erp.service.importExcel.IShareholdingImportService;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequestMapping("/erp/import/shareholders")
@RequiredArgsConstructor
public class ShareholderImportController {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.SHAREHOLDING;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final SessionBean session;
  private final IShareholdingImportService shareholdingImportService;
  private final IShareholdingExportService shareholdingExportService;
  private final IDynamicFileImport dynamicFileImport;


  @PostMapping(value = "/captables/{capTableName}/companies/{companyId}")
  public void importShareholding(MultipartHttpServletRequest request,
      @PathVariable(required = false) String capTableName,
      @PathVariable(required = false) Long companyId) {
    Iterator<String> iteratorFileName = request.getFileNames();
    try {
      shareholdingImportService.importShareholding(request.getFile(iteratorFileName.next()),
          session.getUser(), capTableName, companyId);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
  }

  @GetMapping(value = "/templates/{templateId}/cap-tables/{capTableName}/companies/{companyId}")
  public @ResponseBody ResponseEntity<List<ExtractedCapTableDto>> getCapTablesFromDynamicTemplate(
      @PathVariable Long templateId, @PathVariable(required = false) String capTableName,
      @PathVariable(required = false) Long companyId)
      throws IllegalStateException, InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException {
    List<ExtractedCapTableDto> companies = shareholdingImportService.getCapTablesDynamic(templateId,
        capTableName, companyId, session.getUser());
    return new ResponseEntity<>(companies, HttpStatus.OK);
  }

  @PostMapping(value = "/dynamic")
  public @ResponseBody ResponseEntity<List<EnabledEntity>> saveImportedCapTablesDynamic(
      @RequestBody CapTablesToImportDto capTablesInfo)
      throws IOException, InvalidFormatException, FundNotFoundException {
    List<EnabledEntity> enabledEntities = shareholdingImportService.saveCaptablesDynamic(
        capTablesInfo.getTemplateId(), capTablesInfo.getEntities(),
        capTablesInfo.getEnabledEntities(), session.getUser());
    return new ResponseEntity<>(enabledEntities, HttpStatus.OK);
  }

  @PostMapping(value = "/templates/generate")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> generateImportTemplate() throws InterruptedException {
    DocumentDto document = shareholdingExportService.exportTemplate();
    return new ResponseEntity<>(document, HttpStatus.OK);
  }

  @GetMapping(value = "/templates/{fileId}")
  public @ResponseBody ResponseEntity<DocumentDto> getTemplate(@PathVariable Long fileId) throws InterruptedException {
    DocumentDto template = dynamicFileImport.getTemplateDocument(importTypeEnum, fileId);
    return new ResponseEntity<>(template, HttpStatus.OK);
  }
}
