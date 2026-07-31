package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.CompanyFilterDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.service.grantmanagement.IGrantCompanyService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/grant/companies")
public class GrantCompanyController {

  private final IGrantCompanyService grantCompanyService;

  @GetMapping
  public List<CompanyDto> getGrantCompanies() {
    return grantCompanyService.getGrantsCompanies();
  }

  @GetMapping(value = "promoter/{id}")
  public List<CompanyDto> getGrantCompaniesByPromoter(@PathVariable Long id) {
    return grantCompanyService.getGrantsCompaniesByPromoter(id);
  }

  @PostMapping("/page")
  public ResponseEntity<ResultListWrapper<CompanyDto>> getGrantCompanyPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody CompanyFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        grantCompanyService.getGrantsCompanyPage(filter, pageRequest, specificationConfig), HttpStatus.OK);
  }

  @PostMapping("/page/promoter/{id}")
  public ResponseEntity<ResultListWrapper<CompanyDto>> getGrantCompanyPageByPromoter(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody CompanyFilterDto filter,
      @PathVariable Long id) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        grantCompanyService.getGrantsCompanyPageByPromoter(filter, pageRequest, specificationConfig, id), HttpStatus.OK);
  }
}
