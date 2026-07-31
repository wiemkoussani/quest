package com.africinvest.erp.controller.dealAndCompany;

import com.africinvest.erp.dto.company.AffiliateDto;
import com.africinvest.erp.service.Company.ICompanyAffiliateService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/erp/deal-companies/affiliates")
public class DealCompanyAffiliateController {

  private final ICompanyAffiliateService companyAffiliateService;

  public DealCompanyAffiliateController(ICompanyAffiliateService companyAffiliateService) {
    this.companyAffiliateService = companyAffiliateService;
  }

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<List<AffiliateDto>> getCompanyAffiliates(@PathVariable Long dealId) {
    return new ResponseEntity<>(
          companyAffiliateService.getAffiliatesByEntity(dealId, null, true), HttpStatus.OK);

  }

  @GetMapping(value = "/{dealId}/revision/{revisionId}")
  public ResponseEntity<List<AffiliateDto>> getCompanyAffiliatesAtSpecificRevision(
      @PathVariable Long dealId,
      @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
          companyAffiliateService.getAffiliatesByEntity(dealId, revisionId, true), HttpStatus.OK);

  }

  @PostMapping(value = "/{dealId}")
  public ResponseEntity<AffiliateDto> saveCompanyDealAffiliate(@PathVariable Long dealId,
                                                               @RequestBody AffiliateDto affiliateDto) {
    return new ResponseEntity<>(
          companyAffiliateService.saveAffiliateByEntity(dealId, affiliateDto, true),
          HttpStatus.CREATED);

  }

  @DeleteMapping(value = "/{affiliateId}")
  public void deleteAffiliate(@PathVariable Long affiliateId) {
    companyAffiliateService.deleteAffiliate(affiliateId);
  }

  @GetMapping(value = "/inv-portal/{dealId}")
  public ResponseEntity<List<AffiliateDto>> getPortalCompanyAffiliates(@PathVariable Long dealId) {
      return new ResponseEntity<>(
          companyAffiliateService.getAffiliatesByEntity(dealId, null, true), HttpStatus.OK);
  }
}
