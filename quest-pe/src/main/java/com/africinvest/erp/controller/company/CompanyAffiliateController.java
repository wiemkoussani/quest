package com.africinvest.erp.controller.company;

import com.africinvest.erp.dto.company.AffiliateDto;
import com.africinvest.erp.service.Company.ICompanyAffiliateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies/affiliates")
public class CompanyAffiliateController {

  private final ICompanyAffiliateService companyAffiliateService;


  @GetMapping(value = "/{companyId}/revision/{revisionId}")
  public ResponseEntity<List<AffiliateDto>> getCompanyAffiliates(@PathVariable Long companyId,
                                                                 @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
          companyAffiliateService.getAffiliatesByEntity(companyId, revisionId), HttpStatus.OK);

  }

  @PostMapping(value = "/{companyId}")
  public ResponseEntity<AffiliateDto> saveCompanyDealAffiliate(@PathVariable Long companyId,
                                                               @RequestBody AffiliateDto affiliateDto) {

    return new ResponseEntity<>(
          companyAffiliateService.saveAffiliateByEntity(companyId, affiliateDto),
          HttpStatus.CREATED);
  }

}
