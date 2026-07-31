package com.africinvest.erp.controller.dealAndCompany;

import com.africinvest.erp.dto.configuration.FieldConfigurationShortcutDto;
import com.africinvest.erp.dto.deal.DealCompanyOverviewDto;
import com.africinvest.erp.dto.deal.overview.OverviewCompanyProfileDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.service.Company.ICompanyParameterService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/deal-companies/overview")
public class DealCompanyOverviewController {

  private final ICompanyParameterService companyParameterService;
  private final ICompanyDealService companyDealService;

  public DealCompanyOverviewController(ICompanyParameterService companyParameterService, ICompanyDealService companyDealService) {
    this.companyParameterService = companyParameterService;
    this.companyDealService = companyDealService;
  }

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<DealCompanyOverviewDto> getDealCompanyOverview(@PathVariable Long dealId,
      Principal principal) {
    try {
      return new ResponseEntity<>(
          companyDealService.getDealCompanyOverview(dealId, null, principal), HttpStatus.OK);
    } catch (CompanyNotFoundException | DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @GetMapping(value = "/{dealId}/revision/{revisionId}")
  public ResponseEntity<DealCompanyOverviewDto> getDealCompanyOverviewAtSpecificRevision(
      @PathVariable Long dealId,
      @PathVariable Integer revisionId,
      Principal principal) {
    try {
      return new ResponseEntity<>(
          companyDealService.getDealCompanyOverview(dealId, revisionId, principal), HttpStatus.OK);

    } catch (CompanyNotFoundException | DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @GetMapping(value = "/company-profile/{dealId}")
  public ResponseEntity<OverviewCompanyProfileDto> getDealCompanyOverviewCompanyProfile(@PathVariable Long dealId,
                                                                                        Principal principal) {
    try {
      return new ResponseEntity<>(
          companyDealService.getDealCompanyOverviewCompanyProfile(dealId, null, principal), HttpStatus.OK);
    } catch (CompanyNotFoundException | DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @GetMapping(value = "/company-profile/{dealId}/revision/{revisionId}")
  public ResponseEntity<OverviewCompanyProfileDto> getDealCompanyOverviewCompanyProfileAtSpecificRevision(
      @PathVariable Long dealId,
      @PathVariable Integer revisionId,
      Principal principal) {
    try {
      return new ResponseEntity<>(
          companyDealService.getDealCompanyOverviewCompanyProfile(dealId, revisionId, principal), HttpStatus.OK);
    } catch (CompanyNotFoundException | DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @GetMapping(value = "/fields")
  public ResponseEntity<Map<String, List<FieldConfigurationShortcutDto>>> getOverviewFields() {
    return new ResponseEntity<>(
        companyParameterService.getOverviewFields(), HttpStatus.OK);
  }

  @GetMapping(value = "/fields/{dealStatusId}")
  public ResponseEntity<List<FieldConfigurationShortcutDto>> getOverviewFieldsByDealCurrentStatus(@PathVariable Long dealStatusId) {
    return new ResponseEntity<>(
        companyParameterService.getOverviewFieldsByDealCurrentStatus(dealStatusId), HttpStatus.OK);
  }
}
