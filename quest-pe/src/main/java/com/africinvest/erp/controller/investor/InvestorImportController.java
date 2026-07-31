package com.africinvest.erp.controller.investor;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateFieldsDto;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.dto.importExcel.investor.ExtractedInvestorDto;
import com.africinvest.erp.dto.importExcel.investor.InvestorsToImportDto;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.exportExcelCSV.investor.IInvestorExportService;
import com.africinvest.erp.service.impl.importExcel.InvestorImportTask;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.erp.service.importExcel.IInvestorImport;
import com.africinvest.utils.TemplateExportHeaderUtils;
import java.io.File;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequestMapping("/erp/import/investors")
@RequiredArgsConstructor
public class InvestorImportController {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.INVESTOR;
  private final IImportService importService;
  private final IInvestorImport investorImport;
  private final SessionBean session;
  private final IInvestorExportService investorExportService;
  private final IDataValidationService dataValidationService;
  private final IInvestorImport investorImportService;

  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public void sendFileToImportService(MultipartHttpServletRequest request)
      throws IllegalStateException, IOException {
    AIUser currentUser = session.getUser();
    File convFile = importService.getConvertedImportFile(request, importTypeEnum, currentUser);
    investorImportService.importInvestors(convFile, currentUser);
  }

  @GetMapping(value = "/templates/{id}")
  public @ResponseBody ResponseEntity<List<ExtractedInvestorDto>> getInvestorsFromDynamicTemplate(
      @PathVariable Long id) throws IllegalStateException {
    List<ExtractedInvestorDto> investors = investorImport.getInvestorsDynamic(id,
        session.getUser());
    return new ResponseEntity<>(investors, HttpStatus.OK);
  }

  @PostMapping(value = "/dynamic")
  public @ResponseBody ResponseEntity<List<EnabledEntity>> saveImportedInvestorsDynamic(
      @RequestBody InvestorsToImportDto info) throws IOException, InvalidFormatException {
    List<EnabledEntity> enabledEntities = investorImport.saveInvestorsDynamic(info.getTemplateId(),
        info.getFileId(), info.getEntities(), info.getEnabledEntities(), info.getSelectedSheets(),
        info.getSelectedColumns(), session.getUser());
    return new ResponseEntity<>(enabledEntities, HttpStatus.OK);
  }

  @GetMapping(value = "/templates/fields")
  public @ResponseBody ResponseEntity<TemplateFieldsDto> getInvestorTemplateFields() {
    List<TemplateHeader> headers = dataValidationService.getTemplateHeaders(importTypeEnum);
    return new ResponseEntity<>(new TemplateFieldsDto(TemplateExportHeaderUtils.getHeaders(headers),
        TemplateExportHeaderUtils.getRequiredHeaders(headers)), HttpStatus.OK);
  }

  @PostMapping(value = "/templates/generate")
  public @ResponseBody ResponseEntity<DocumentDto> generateInvestorImportTemplate() {
    return new ResponseEntity<>(investorExportService.exportInvestorTemplate(), HttpStatus.OK);
  }
}
