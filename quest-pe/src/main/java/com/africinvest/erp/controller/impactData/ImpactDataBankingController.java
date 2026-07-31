package com.africinvest.erp.controller.impactData;

import com.africinvest.erp.dto.impactData.ImpactBankingDto;
import com.africinvest.erp.dto.impactData.ImpactDataDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.service.impactData.IImpactBankingService;
import com.africinvest.erp.service.impactData.IImpactCompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/impacts/banking")
public class ImpactDataBankingController {

  private final IImpactBankingService impactBankingService;
  private final IImpactCompanyService impactCompanyService;


  @GetMapping(value = "/{impactBankingId}")
  public ResponseEntity<ImpactBankingDto> getImpactBanking(@PathVariable Long impactBankingId) {
    return new ResponseEntity<>(
        impactBankingService.getImpactBankingById(impactBankingId), HttpStatus.OK);
  }

  @GetMapping(value = "/comparator/{companyId}/{year}")
  public ResponseEntity<ImpactBankingDto> getComparatorImpactBanking(@PathVariable Long companyId,
      @PathVariable Integer year) {
    return new ResponseEntity<>(
        impactBankingService.getComparatorImpactBanking(companyId, year), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<ImpactDataDto> saveCompanyImpactBanking(
      @RequestBody ImpactBankingDto impact) {
    try {
      return new ResponseEntity<>(impactCompanyService.saveImpacts(impact),
          HttpStatus.CREATED);
    } catch (CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/inv-portal/comparator/{companyId}/{year}")
  public ResponseEntity<ImpactBankingDto> getPortalComparatorImpactBanking(
      @PathVariable Long companyId,
      @PathVariable Integer year) {
    return new ResponseEntity<>(
        impactBankingService.getComparatorImpactBanking(companyId, year), HttpStatus.OK);
  }
}
