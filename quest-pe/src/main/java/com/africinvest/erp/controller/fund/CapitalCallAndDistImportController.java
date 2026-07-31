package com.africinvest.erp.controller.fund;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateFieldsDto;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.dto.importExcel.capitalCallAndDist.CapitalCallAndDistToImportDto;
import com.africinvest.erp.dto.importExcel.capitalCallAndDist.ExtractedCapitalCallAndDistDto;
import com.africinvest.erp.service.exportExcelCSV.capitalCall.ICapitalCallAndDistExportService;
import com.africinvest.erp.service.impl.importExcel.CapitalCallAndDistImportTask;
import com.africinvest.erp.service.importExcel.ICapitalCallAndDistImport;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.utils.TemplateExportHeaderUtils;
import java.io.File;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/import/capital-calls-and-dists")
public class CapitalCallAndDistImportController {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.CAPITALCALL;
  private final IImportService importService;
  private final SessionBean session;
  private final ICapitalCallAndDistImport capitalCallAndDistImport;
  private final ICapitalCallAndDistExportService capitalCallAndDistExportService;

  @PostMapping()
  public void sendFileToImportService(MultipartHttpServletRequest request)
      throws IllegalStateException, IOException {
    AIUser currentUser = session.getUser();
    File convFile = importService.getConvertedImportFile(request, importTypeEnum, currentUser);
    capitalCallAndDistImport.importCapitalCallAndDist(convFile, currentUser);
  }

  @GetMapping(value = "/templates/{id}")
  public @ResponseBody ResponseEntity<List<ExtractedCapitalCallAndDistDto>> getCapitalCallAndDistFromDynamicTemplate(
      @PathVariable Long id) throws IllegalStateException {
    List<ExtractedCapitalCallAndDistDto> capitalCalls = capitalCallAndDistImport.getCapitalCallAndDistDynamic(
        id, session.getUser());
    return new ResponseEntity<>(capitalCalls, HttpStatus.OK);
  }

  @PostMapping(value = "/dynamic")
  public @ResponseBody ResponseEntity<List<EnabledEntity>> saveImportedCapitalCallAndDistDynamic(
      @RequestBody CapitalCallAndDistToImportDto info) throws IOException, InvalidFormatException {
    List<EnabledEntity> enabledEntities = capitalCallAndDistImport.saveCapitalCallAndDistDynamic(
        info.getTemplateId(), info.getFileId(), info.getEntities(), info.getEnabledEntities(),
        info.getSelectedSheets(), info.getSelectedColumns(), session.getUser());
    return new ResponseEntity<>(enabledEntities, HttpStatus.OK);
  }

  @GetMapping(value = "/templates/fields")
  public @ResponseBody ResponseEntity<TemplateFieldsDto> getCapitalCallAndDistsTemplateFields() {
    List<TemplateHeader> headers = TemplateExportHeaderUtils.getCapitalCallsHeaders();
    return new ResponseEntity<>(new TemplateFieldsDto(TemplateExportHeaderUtils.getHeaders(headers),
        TemplateExportHeaderUtils.getRequiredHeaders(headers)), HttpStatus.OK);
  }

  @PostMapping(value = "/templates/generate")
  public @ResponseBody ResponseEntity<DocumentDto> generateCapitalCallAndDistImportTemplate() {
    DocumentDto document = capitalCallAndDistExportService.exportCapitalCallAndDistTemplate();
    return new ResponseEntity<>(document, HttpStatus.OK);
  }

}
