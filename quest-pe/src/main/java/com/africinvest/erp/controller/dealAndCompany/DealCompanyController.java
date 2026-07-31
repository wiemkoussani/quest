package com.africinvest.erp.controller.dealAndCompany;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.deal.DealGridDto;
import com.africinvest.erp.dto.deal.RelatedDealsDto;
import com.africinvest.erp.dto.investor.InvestorPortalCompanyDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Dashboard.IDashboardService;
import com.africinvest.erp.service.Investor.IInvestorPortalService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/deal-companies")
public class DealCompanyController {

  final SessionBean sessionBean;

  final IDashboardService dashboardService;

  private final IInvestorPortalService investorPortalService;


  private final ICompanyDealService companyDealService;

  public DealCompanyController(SessionBean sessionBean, IDashboardService dashboardService, IInvestorPortalService investorPortalService, ICompanyDealService companyDealService) {
    this.sessionBean = sessionBean;
    this.dashboardService = dashboardService;
    this.investorPortalService = investorPortalService;
    this.companyDealService = companyDealService;
  }


  /*** About deal company ***/
  @GetMapping(value = "/{dealId}")
  public ResponseEntity<CompanyDetailsDto> getDealCompany(@PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(
          companyDealService.getDealCompany(dealId), HttpStatus.OK);
    } catch (CompanyNotFoundException | DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/{dealId}")
  public ResponseEntity<CompanyDetailsDto> saveDealCompany(@PathVariable Long dealId,
                                                           @RequestBody CompanyDetailsDto companyDetails) {
    try {
      return new ResponseEntity<>(
          companyDealService.saveDealCompany(dealId, companyDetails), HttpStatus.CREATED);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


  @PostMapping(value = "/related-deals/{dealId}")
  public ResponseEntity<DealGridDto> saveRelatedDeal(@PathVariable Long dealId,
                                                     @RequestBody CompanyDealTeamWrapperDto dto) {
    try {
      return new ResponseEntity<>(companyDealService.saveRelatedDeal(dealId, dto),
          HttpStatus.CREATED);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


  @GetMapping(value = "/related-deals/{dealId}")
  public ResponseEntity<RelatedDealsDto> getRelatedDeals(@PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(
          companyDealService.getRelatedDeals(dealId), HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


  @GetMapping(value = "/inv-portal/companies/{dealId}")
  public ResponseEntity<InvestorPortalCompanyDto> getPortalDealCompanyPortal(
      @PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(
          investorPortalService.getDealCompany(dealId), HttpStatus.OK);
    } catch (CompanyNotFoundException | DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


}
