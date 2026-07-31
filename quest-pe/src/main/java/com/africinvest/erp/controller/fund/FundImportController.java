package com.africinvest.erp.controller.fund;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateFieldsDto;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.dto.importExcel.fund.ExtractedFundDto;
import com.africinvest.erp.dto.importExcel.fund.FundsToImportDto;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.exportExcelCSV.fund.IFundExportService;
import com.africinvest.erp.service.impl.importExcel.FundImportTask;
import com.africinvest.erp.service.importExcel.IFundImport;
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
@RequestMapping("/erp/import/funds")
public class FundImportController {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.FUND;
  private final IImportService importService;
  private final SessionBean session;
  private final IFundImport fundImport;
  private final IFundExportService fundExportService;
  private final IDataValidationService dataValidationService;


  /*** Import Fund ***/
  @PostMapping()
  // @PreAuthorize(value =
  // "hasPermission(#user,'importPortfolioCompaniesFromExcel')")
  public void importFund(MultipartHttpServletRequest request)
      throws IllegalStateException, IOException {
    AIUser currentUser = session.getUser();
    File convFile = importService.getConvertedImportFile(request, importTypeEnum, currentUser);
    new Thread(new FundImportTask(convFile, fundImport, currentUser)).start();
  }

  @GetMapping(value = "/templates/{id}")
//    @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<List<ExtractedFundDto>> getFundsFromDynamicTemplate(
      @PathVariable Long id) throws IllegalStateException {
    List<ExtractedFundDto> funds = fundImport.getFundsDynamic(id, session.getUser());
    return new ResponseEntity<>(funds, HttpStatus.OK);
  }

  @PostMapping(value = "/dynamic")
//    @PreAuthorize(value = "hasPermission(#user, 'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<List<EnabledEntity>> saveImportedFundsDynamic(
      @RequestBody FundsToImportDto info) throws IOException, InvalidFormatException {
    List<EnabledEntity> enabledEntities = fundImport.saveFundsDynamic(info.getTemplateId(),
        info.getFileId(), info.getEntities(), info.getEnabledEntities(), info.getSelectedSheets(),
        info.getSelectedColumns(), session.getUser());
    return new ResponseEntity<>(enabledEntities, HttpStatus.OK);
  }

  @GetMapping(value = "/templates/fields")
//    @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<TemplateFieldsDto> getFundTemplateFields() {
    List<TemplateHeader> headers = dataValidationService.getTemplateHeaders(importTypeEnum);
    return new ResponseEntity<>(new TemplateFieldsDto(TemplateExportHeaderUtils.getHeaders(headers),
        TemplateExportHeaderUtils.getRequiredHeaders(headers)), HttpStatus.OK);
  }

  @PostMapping(value = "/templates/generate")
  public @ResponseBody ResponseEntity<DocumentDto> generateFundImportTemplate() {
    DocumentDto document = fundExportService.exportFundTemplate();
    return new ResponseEntity<>(document, HttpStatus.OK);
  }
}
