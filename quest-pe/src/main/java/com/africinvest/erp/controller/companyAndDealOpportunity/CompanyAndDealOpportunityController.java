package com.africinvest.erp.controller.companyAndDealOpportunity;

import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.deal.IcApprovalDto;
import com.africinvest.erp.service.Parameter.IOverviewFieldsParameterService;
import com.africinvest.erp.service.dealAndCompanyOpportunity.ICompanyAndDealOpportunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies-and-deals-opportunities")
public class CompanyAndDealOpportunityController {

  private final ICompanyAndDealOpportunityService companyAndDealOpportunityService;
  private final IOverviewFieldsParameterService overviewFieldsParameterService;
  @PostMapping()
  public ResponseEntity<Void> saveCompanyAndDealOpportunity(
      @RequestBody DealDetailsDto dealDetailsDto) {
    companyAndDealOpportunityService.saveCompanyAndDealOpportunity(dealDetailsDto);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }
  @GetMapping(value = "/deal-related/{dealId}")
  public ResponseEntity<List<IcApprovalDto>> getIcApprovalDealRelatedParameters(@PathVariable Long dealId) {
    return new ResponseEntity<>(
            overviewFieldsParameterService.getIcApprovalDealRelatedParameters(dealId),
            HttpStatus.OK);
  }

}
