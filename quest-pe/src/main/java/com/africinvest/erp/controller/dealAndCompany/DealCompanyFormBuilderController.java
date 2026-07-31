package com.africinvest.erp.controller.dealAndCompany;

import com.africinvest.erp.dto.deal.overview.DealOverviewsCustomFormDtos;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.service.formBuilder.IDealFormBuilderService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/deal-companies/form-builder/overview")
@RequiredArgsConstructor
public class DealCompanyFormBuilderController {

  private final IDealFormBuilderService dealFormBuilderService;
  private final ISubmittedFormService submittedFormService;


  @GetMapping(value = "/custom-key-figures/{dealId}")
  public ResponseEntity<SubmittedFormDto> getCustomKeyFigures(@PathVariable Long dealId) {
    return new ResponseEntity<>(
        submittedFormService.getSubmittedCustomKeyFiguresByDealId(dealId), HttpStatus.OK);
  }

  @GetMapping(value = "/custom-valuation-at-entry/{dealId}")
  public ResponseEntity<SubmittedFormDto> getCustomValuationAtEntry(@PathVariable Long dealId) {
    return new ResponseEntity<>(
        submittedFormService.getSubmittedCustomValuationAtEntryByDealId(dealId), HttpStatus.OK);
  }

  @GetMapping(value = "/custom_deal-info/{dealId}")
  public ResponseEntity<SubmittedFormDto> getCustomDealInfo(@PathVariable Long dealId) {
    return new ResponseEntity<>(
        submittedFormService.getSubmittedCustomDealInfoByDealId(dealId), HttpStatus.OK);
  }

  @GetMapping(value = "/custom-deal-overview/{dealId}")
  public ResponseEntity<SubmittedFormDto> getCustomDealOverview(@PathVariable Long dealId) {
    return new ResponseEntity<>(
        submittedFormService.getSubmittedCustomDealOverviewByDealId(dealId),
        HttpStatus.OK
    );
  }

  @PostMapping(value = "/{dealId}")
  public ResponseEntity<DealOverviewsCustomFormDtos> getUnfilledCustomFieldsByRelatedOverviewIdsAndDealId(
      @RequestBody List<Long> overviewsIds,
      @PathVariable Long dealId
  ) {
    return new ResponseEntity<>(
        dealFormBuilderService.getUnfilledCustomFieldsByCheckedMandatoryOverviewIdsAndDealId(
            overviewsIds,
            dealId), HttpStatus.OK);
  }
}
