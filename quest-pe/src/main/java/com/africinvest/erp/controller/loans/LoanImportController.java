package com.africinvest.erp.controller.loans;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateFieldsDto;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.dto.importExcel.loan.ExtractedLoanDto;
import com.africinvest.erp.dto.importExcel.loan.LoansToImportDto;
import com.africinvest.erp.service.exportExcelCSV.ILoanExportService;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.erp.service.importExcel.ILoanImportService;
import com.africinvest.utils.TemplateExportHeaderUtils;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.io.File;
import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/import/loans")
public class LoanImportController {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.PORTFOLIO_LOAN;
  private final IImportService importService;
  private final SessionBean session;
  private final ILoanImportService loanImportService;
  private final ILoanExportService portfolioLoanExportService;

  @PostMapping("/portfolio")
  public void sendFileToImportServicePortfolioLoan(MultipartHttpServletRequest request)
      throws IllegalStateException, IOException {
    AIUser currentUser = session.getUser();
    File convFile = importService.getConvertedImportFile(request, importTypeEnum, currentUser);
    loanImportService.importLoan(convFile, currentUser, ImportTypeEnum.PORTFOLIO_LOAN);
  }

  @PostMapping("/investor")
  public void sendFileToImportServiceInvestorLoan(MultipartHttpServletRequest request)
      throws IllegalStateException, IOException {
    AIUser currentUser = session.getUser();
    File convFile = importService.getConvertedImportFile(request, importTypeEnum, currentUser);
    loanImportService.importLoan(convFile, currentUser, ImportTypeEnum.INVESTOR_LOAN);
  }


  @GetMapping(value = "/templates/{id}")
  public @ResponseBody ResponseEntity<List<ExtractedLoanDto>> getLoansFromDynamicTemplate(
      @PathVariable Long id) throws IllegalStateException {
    List<ExtractedLoanDto> loans = loanImportService.getLoansDynamic(id, session.getUser(), ImportTypeEnum.PORTFOLIO_LOAN);
    return new ResponseEntity<>(loans, HttpStatus.OK);
  }

  @PostMapping(value = "/dynamic")
  public @ResponseBody ResponseEntity<List<EnabledEntity>> saveImportedLoansDynamic(
      @RequestBody LoansToImportDto info) throws IOException, InvalidFormatException {
    List<EnabledEntity> enabledEntities = loanImportService.saveLoansDynamic(info.getTemplateId(),
        info.getFileId(), info.getEntities(), info.getEnabledEntities(), info.getSelectedSheets(),
        info.getSelectedColumns(), session.getUser());
    return new ResponseEntity<>(enabledEntities, HttpStatus.OK);
  }

  @GetMapping(value = "/templates/fields")
  public @ResponseBody ResponseEntity<TemplateFieldsDto> getLoansTemplateFields() {
    List<TemplateHeader> headers = TemplateExportHeaderUtils.getLoansInfoHeaders(ImportTypeEnum.PORTFOLIO_LOAN);
    return new ResponseEntity<>(new TemplateFieldsDto(TemplateExportHeaderUtils.getHeaders(headers),
        TemplateExportHeaderUtils.getRequiredHeaders(headers)), HttpStatus.OK);
  }

  @PostMapping(value = "/portfolio/templates/generate")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> generatePortfolioLoanImportTemplate() {
    DocumentDto document = portfolioLoanExportService.exportLoanTemplate(ImportTypeEnum.PORTFOLIO_LOAN);
    return new ResponseEntity<>(document, HttpStatus.OK);
  }

  @PostMapping(value = "/investor/templates/generate")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> generateInvestorLoanImportTemplate() {
    DocumentDto document = portfolioLoanExportService.exportLoanTemplate(ImportTypeEnum.INVESTOR_LOAN);
    return new ResponseEntity<>(document, HttpStatus.OK);
  }
}
