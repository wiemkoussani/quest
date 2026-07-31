package com.africinvest.erp.controller.deal;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateFieldsDto;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.dto.importExcel.deal.DealsToImportDto;
import com.africinvest.erp.dto.importExcel.deal.ExtractedDealDto;
import com.africinvest.erp.exception.GlobalFundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.service.Deal.IDealImport;
import com.africinvest.erp.service.exportExcelCSV.deal.IDealExportService;
import com.africinvest.erp.service.impl.importExcel.DealImportTask;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.utils.TemplateExportHeaderUtils;
import java.io.File;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/import/deals")
public class DealImportController {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.DEAL;
  private final IImportService importService;
  private final IDealImport iDealImport;
  private final SessionBean session;
  private final IDealExportService dealExportService;
  private final IDealImport dealImport;
  @Value("${application.client}")
  private String client;

  @PostMapping()
  public void sendFileToImportService(MultipartHttpServletRequest request)
      throws IllegalStateException, IOException {
    AIUser currentUser = session.getUser();
    File convFile = importService.getConvertedImportFile(request, importTypeEnum, currentUser);
    dealImport.importDeals(convFile, currentUser);
  }

  // *** Upload non template file contacts to dynamic upload
  @GetMapping(value = "/templates/{id}")
  public @ResponseBody ResponseEntity<List<ExtractedDealDto>> getDealsFromDynamicTemplate(
      @PathVariable Long id) throws IllegalStateException {
    List<ExtractedDealDto> deals = iDealImport.getDealsDynamic(id, session.getUser());
    return new ResponseEntity<>(deals, HttpStatus.OK);
  }

  @PostMapping(value = "/dynamic")
  public @ResponseBody ResponseEntity<List<EnabledEntity>> saveImportedContactsDynamic(
      @RequestBody DealsToImportDto info)
      throws IOException, InvalidFormatException, WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException {
    List<EnabledEntity> enabledEntities = iDealImport.saveDealsDynamic(info.getTemplateId(),
        info.getFileId(), info.getEntities(), info.getEnabledEntities(), info.getSelectedSheets(),
        info.getSelectedColumns(), session.getUser());
    return new ResponseEntity<>(enabledEntities, HttpStatus.OK);
  }

  @GetMapping(value = "/templates/fields")
  public @ResponseBody ResponseEntity<TemplateFieldsDto> getDealTemplateFields() {
    List<TemplateHeader> headers = dealExportService.getDealTemplateHeaders();
    return new ResponseEntity<>(new TemplateFieldsDto(TemplateExportHeaderUtils.getHeaders(headers),
        TemplateExportHeaderUtils.getRequiredHeaders(headers)), HttpStatus.OK);
  }

  @PostMapping(value = "/templates/generate")
  public @ResponseBody ResponseEntity<DocumentDto> generateContactImportTemplate() {
    return new ResponseEntity<>(dealExportService.exportDealTemplate(), HttpStatus.OK);
  }
}
