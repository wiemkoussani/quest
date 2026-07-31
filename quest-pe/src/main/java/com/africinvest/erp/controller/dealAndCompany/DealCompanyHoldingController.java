package com.africinvest.erp.controller.dealAndCompany;

import com.africinvest.erp.dto.CompanyHoldingDetailsDto;
import com.africinvest.erp.dto.deal.HeldHistoryDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.dealAndCompany.IDealCompanyHoldingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deal-companies/holding")
public class DealCompanyHoldingController {
  private final IDealCompanyHoldingService dealCompanyHoldingService;


  @GetMapping(value = "/{companyId}/details")
  public ResponseEntity<CompanyHoldingDetailsDto> getHoldingDetails(@PathVariable Long companyId
  ) throws DealNotFoundException {
    return new ResponseEntity<>(
        dealCompanyHoldingService.getHoldingDetails(companyId, null), HttpStatus.OK);
  }

  @GetMapping(value = "/{companyId}/details/revision/{revisionId}")
  public ResponseEntity<CompanyHoldingDetailsDto> getHoldingDetailsAtSpecificRevision(
      @PathVariable Long companyId,
      @PathVariable Integer revisionId) throws DealNotFoundException {
    return new ResponseEntity<>(
        dealCompanyHoldingService.getHoldingDetails(companyId, revisionId), HttpStatus.OK);
  }

  @PostMapping(value = "/{companyId}/details")
  public ResponseEntity<CompanyHoldingDetailsDto> saveHoldingDetails(@PathVariable Long companyId,
                                                                     @RequestBody CompanyHoldingDetailsDto companyHoldingDetailsDto) {
    dealCompanyHoldingService.saveHoldingDetails(companyId, companyHoldingDetailsDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/{dealId}/histories")
  public ResponseEntity<HeldHistoryDto> saveHeldHistory(@PathVariable Long dealId,
                                                        @RequestBody HeldHistoryDto dto) {
    try {
      return new ResponseEntity<>(dealCompanyHoldingService.saveHeldHistory(dealId, dto),
          HttpStatus.CREATED);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{dealId}/histories")
  public ResponseEntity<List<HeldHistoryDto>> getHeldHistories(@PathVariable Long dealId) {
    return new ResponseEntity<>(
        dealCompanyHoldingService.getHeldHistoriesByDeal(dealId), HttpStatus.OK);
  }
}
