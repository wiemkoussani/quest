package com.africinvest.erp.controller.dealAndCompany;

import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.dealAndCompany.ICompanyAndDealsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies-and-deals")
public class CompaniesAndDealsController {

  private final ICompanyAndDealsService CompanyAndDealService;


  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'AddDeal')")
  public ResponseEntity<CompanyDealTeamWrapperDto> saveCompanyAndDeal(
      @RequestBody CompanyDealTeamWrapperDto companyAndDeal) {
    try {
      ResponseEntity<CompanyDealTeamWrapperDto> companyDealDto = null;
      if (companyAndDeal != null) {
        companyDealDto = new ResponseEntity<>(
            CompanyAndDealService.saveCompanyAndDeal(companyAndDeal), HttpStatus.CREATED);
      }
      return companyDealDto;
    } catch (WorkflowDefinitionIsNotComplete ex) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    } catch (GlobalFundException | WorkflowDefinitionNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (IllegalStatementException e) {
      return new ResponseEntity<>(HttpStatus.CONFLICT);
    } catch (FundNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    }
  }
}
