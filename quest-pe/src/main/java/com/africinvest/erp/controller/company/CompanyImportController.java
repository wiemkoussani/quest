package com.africinvest.erp.controller.company;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateFieldsDto;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.dto.importExcel.company.CompaniesToImportDto;
import com.africinvest.erp.dto.importExcel.company.ExtractedCompanyDto;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.exportExcelCSV.company.ICompanyExportService;
import com.africinvest.erp.service.impl.importExcel.CompanyImportTask;
import com.africinvest.erp.service.importExcel.ICompanyImport;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/import/companies")
public class CompanyImportController {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.COMPANY;
  private final IImportService importService;
  private final SessionBean session;
  private final ICompanyImport companyImport;
  private final ICompanyExportService companyExportService;
  private final IDataValidationService dataValidationService;
  @Value("${application.client}")
  private String client;


  /*** Import company notification ***/
  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'importPortfolioCompaniesFromExcel')")
  public void importCompany(MultipartHttpServletRequest request)
      throws IllegalStateException, IOException {
    AIUser currentUser = session.getUser();
    File convFile = importService.getConvertedImportFile(request, importTypeEnum, currentUser);
    new Thread(new CompanyImportTask(convFile, companyImport, currentUser)).start();
  }

  @GetMapping(value = "/templates/{id}")
  @PreAuthorize(value = "hasPermission(#user,'importPortfolioCompaniesFromExcel')")
  public @ResponseBody ResponseEntity<List<ExtractedCompanyDto>> getCompaniesFromDynamicTemplate(
      @PathVariable Long id) throws IllegalStateException {
    List<ExtractedCompanyDto> companies = companyImport.getCompaniesDynamic(id, session.getUser());
    return new ResponseEntity<>(companies, HttpStatus.OK);
  }

  @PostMapping(value = "/dynamic")
  @PreAuthorize(value = "hasPermission(#user,'importPortfolioCompaniesFromExcel')")
  public @ResponseBody ResponseEntity<List<EnabledEntity>> saveImportedCompaniesDynamic(
      @RequestBody CompaniesToImportDto companiesInfo)
      throws IOException, InvalidFormatException, WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException, AfricinvestEntitySummaryNotFoundException, FundNotFoundException {
    List<EnabledEntity> enabledEntities = companyImport.saveCompaniesDynamic(
        companiesInfo.getTemplateId(), companiesInfo.getFileId(), companiesInfo.getEntities(),
        companiesInfo.getEnabledEntities(), companiesInfo.getSelectedSheets(),
        companiesInfo.getSelectedColumns(), session.getUser());
    return new ResponseEntity<>(enabledEntities, HttpStatus.OK);
  }

  @GetMapping(value = "/templates/fields")
  @PreAuthorize(value = "hasPermission(#user,'importPortfolioCompaniesFromExcel')")
  public @ResponseBody ResponseEntity<TemplateFieldsDto> getCompanyTemplateFields() {
    List<TemplateHeader> headers = dataValidationService.getTemplateHeaders(importTypeEnum);
    headers.addAll(TemplateExportHeaderUtils.getCompanyDealHeaders(client));
    return new ResponseEntity<>(new TemplateFieldsDto(TemplateExportHeaderUtils.getHeaders(headers),
        TemplateExportHeaderUtils.getRequiredHeaders(headers)), HttpStatus.OK);
  }

  @PostMapping(value = "/templates/generate")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> generateCompanyImportTemplate() {
    DocumentDto document = companyExportService.exportCompanyTemplate();
    return new ResponseEntity<>(document, HttpStatus.OK);
  }
}
