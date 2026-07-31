package com.africinvest.erp.controller.ExportExcelCsv.company;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.company.CompanyExportDto;
import com.africinvest.erp.service.Company.ICompanyExportWithVisibilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("erp/companies")
public class CompanyExportController {
  private final ICompanyExportWithVisibilityService companyExportService;

  @PostMapping("export")
  public ResponseEntity<DocumentDto> getCompanySummaryExportList(
      @RequestParam(name = "companyCategory", required = false) String companyCategory,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "type", required = false, defaultValue = "") String type,
      @RequestBody CompanyExportDto companyExportDto) {

    SpecificationConfig specificationConfig =
        new SpecificationConfig(sortField, order, groupByField, searchTerm);
    return new ResponseEntity<>(
        companyExportService.exportCompany(
            companyCategory, type, specificationConfig, companyExportDto),
        HttpStatus.OK);
  }
}
