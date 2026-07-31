package com.africinvest.erp.controller.deal;


import com.africinvest.erp.dto.deal.overview.*;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.service.Deal.IDealCompanyOverviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deal-company-overviews")
public class DealOverviewController {

  private final IDealCompanyOverviewService dealCompanyOverviewService;


  @PostMapping(value = "/company-profile/{dealId}")
  public ResponseEntity<OverviewCompanyProfileDto> saveCompanyProfile(@PathVariable Long dealId,
      @RequestBody OverviewCompanyProfileDto dto) {

    return new ResponseEntity<>(
        dealCompanyOverviewService.saveCompanyProfile(dealId, dto), HttpStatus.OK);
  }

  @PostMapping(value = "/company-size/{dealId}")
  public ResponseEntity<CompanySizeDto> saveCompanySize(@PathVariable Long dealId,
      @RequestBody CompanySizeDto dto) {
    return new ResponseEntity<>(
        dealCompanyOverviewService.saveCompanySizeAndUpdateDealLastChangeDateForGptInsight(dealId, dto), HttpStatus.OK);
  }

  @PostMapping(value = "/deal-information/{companyId}/{dealId}")
  public ResponseEntity<DealInfoDto> saveDealInfo(@PathVariable Long companyId,
      @PathVariable Long dealId,
      @RequestBody DealInfoDto dto) {

    return new ResponseEntity<>(
        dealCompanyOverviewService.saveDealInfo(companyId, dealId, dto), HttpStatus.OK);
  }

  @PostMapping(value = "/main-terms/{companyId}/{dealId}")
  public ResponseEntity<OverviewMainTermsDto> saveOverviewMainTerms(@PathVariable Long companyId,
      @PathVariable Long dealId,
      @RequestBody OverviewMainTermsDto dto) {

    return new ResponseEntity<>(
        dealCompanyOverviewService.saveOverviewMainTerms(companyId, dealId, dto), HttpStatus.OK);
  }

  @PostMapping(value = "/ic-approval/{dealId}")
  public ResponseEntity<OverviewIcApprovalDto> saveIcApproval(@PathVariable Long dealId,
      @RequestBody OverviewIcApprovalDto dto) {

    return new ResponseEntity<>(
        dealCompanyOverviewService.saveOverviewIcApprovalAndUpdateDealLastChangeDateForGptInsight(dealId, dto), HttpStatus.OK);
  }

  @PostMapping(value = "/multiples/{dealId}")
  public ResponseEntity<MultiplesDto> saveMultiples(@PathVariable Long dealId,
      @RequestBody MultiplesDto dto) {
    return new ResponseEntity<>(
        dealCompanyOverviewService.saveOverviewMultiplesAndUpdateDealLastChangeDateForGptInsight(dealId, dto), HttpStatus.OK);
  }

  @PostMapping(value = "/main-information/{dealId}")
  public ResponseEntity<MainInformationsDto> saveMainInformation(@PathVariable Long dealId,
      @RequestBody MainInformationsDto dto) {

    return new ResponseEntity<>(
        dealCompanyOverviewService.saveOverviewMainInformations(dealId, dto), HttpStatus.OK);
  }

  @PostMapping(value = "/cash-in/{dealId}")
  public ResponseEntity<CashInOutDto> saveCashIn(@PathVariable Long dealId,
      @RequestBody CashInOutDto dto) {

    return new ResponseEntity<>(
        dealCompanyOverviewService.saveOverviewCashInCashOut(dealId, dto), HttpStatus.OK);
  }

  @PostMapping(value = "/custom-fields/{dealId}")
  public ResponseEntity<SubmittedFormDto> saveOverviewCustomFields(@PathVariable Long dealId,
      @RequestBody SubmittedFormDto dto) {

    return new ResponseEntity<>(
        dealCompanyOverviewService.saveOverviewCustomFields(dealId, dto), HttpStatus.OK);
  }


}
