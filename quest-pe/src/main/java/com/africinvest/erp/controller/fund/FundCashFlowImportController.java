package com.africinvest.erp.controller.fund;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateFieldsDto;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.dto.importExcel.fundCashFlow.ExtractedFundCashFlowDto;
import com.africinvest.erp.dto.importExcel.fundCashFlow.FundCashFlowsToImportDto;
import com.africinvest.erp.service.exportExcelCSV.cashflow.ICashFlowValuationExportService;
import com.africinvest.erp.service.impl.importExcel.FundCashFlowImportTask;
import com.africinvest.erp.service.importExcel.IFundCashFlowValuationImport;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.utils.TemplateExportHeaderUtils;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/import/fund-cashflows")
public class FundCashFlowImportController {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.FUNDCASHFLOW;
  private final IImportService importService;
  private final SessionBean session;
  private final IFundCashFlowValuationImport fundCashFlowValuationImport;
  private final ICashFlowValuationExportService cashFlowValuationExportService;
  @Value("${application.temporaryFileImport}")
  private String importPath;


  @Deprecated
  @PostMapping("/task")
  public void importFundCashFlow(MultipartHttpServletRequest request)
      throws IllegalStateException, IOException {
    AIUser currentUser = session.getUser();
    File convFile = importService.getConvertedImportFile(request, importTypeEnum, currentUser);
    new Thread(new FundCashFlowImportTask(convFile, fundCashFlowValuationImport, currentUser)).start();
  }

  @PostMapping()
  public void sendFileToImportService(MultipartHttpServletRequest request)
      throws IllegalStateException, IOException {
    //TODO Remove logic from Controller
    Iterator<String> itr = request.getFileNames();
    MultipartFile mpf;
    while (itr.hasNext()) {
      mpf = request.getFile(itr.next());
      String filePath = importPath + mpf.getOriginalFilename();
      File convFile = new File(filePath);
      mpf.transferTo(convFile);
      fundCashFlowValuationImport.importFundCashFlows(convFile, session.getUser(), ImportTypeEnum.FUNDCASHFLOW);
//      FundCashFlowImportTask fundCashFlowImportTask = new FundCashFlowImportTask(convFile,
//          fundCashFlowValuationImport,
//          session.getUser());
//      Thread t = new Thread(fundCashFlowImportTask);
//      t.start();

    }
  }

  @GetMapping(value = "/templates/{id}")
//    @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<List<ExtractedFundCashFlowDto>> getFundCashFlowsFromDynamicTemplate(
      @PathVariable Long id) throws IllegalStateException {
    List<ExtractedFundCashFlowDto> funds = fundCashFlowValuationImport.getFundCashFlowsDynamic(id,
        session.getUser(), importTypeEnum);
    return new ResponseEntity<>(funds, HttpStatus.OK);
  }

  @PostMapping(value = "/dynamic")
//    @PreAuthorize(value = "hasPermission(#user, 'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<List<EnabledEntity>> saveImportedFundCashFlowsDynamic(
      @RequestBody FundCashFlowsToImportDto info) throws IOException, InvalidFormatException {
    List<EnabledEntity> enabledEntities = fundCashFlowValuationImport.saveFundCashFlowsDynamic(
        info.getTemplateId(), info.getFileId(), info.getEntities(), info.getEnabledEntities(),
        info.getSelectedSheets(), info.getSelectedColumns(), session.getUser(), importTypeEnum);
    return new ResponseEntity<>(enabledEntities, HttpStatus.OK);
  }

  @GetMapping(value = "/templates/fields")
//    @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<TemplateFieldsDto> getFundCashFlowTemplateFields() {
    List<TemplateHeader> headers = TemplateExportHeaderUtils.getCashFlowsHeaders(
        fundCashFlowValuationImport.getCashFlowFields());
    return new ResponseEntity<>(new TemplateFieldsDto(TemplateExportHeaderUtils.getHeaders(headers),
        TemplateExportHeaderUtils.getRequiredHeaders(headers)), HttpStatus.OK);
  }

  @PostMapping(value = "/templates/generate")
  public @ResponseBody ResponseEntity<DocumentDto> generateImportTemplate() {
    DocumentDto document = cashFlowValuationExportService.exportFundCashFlowTemplate();
    return new ResponseEntity<>(document, HttpStatus.OK);
  }
}
