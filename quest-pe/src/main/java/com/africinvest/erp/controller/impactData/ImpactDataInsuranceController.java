package com.africinvest.erp.controller.impactData;

import com.africinvest.erp.dto.impactData.ImpactDataDto;
import com.africinvest.erp.dto.impactData.ImpactInsuranceDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.service.impactData.IImpactCompanyService;
import com.africinvest.erp.service.impactData.IImpactInsuranceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/impacts/insurances")
public class ImpactDataInsuranceController {

  private final IImpactCompanyService impactCompanyService;
  private final IImpactInsuranceService impactInsuranceService;


  @GetMapping(value = "/{impactInsuranceId}")
  public ResponseEntity<ImpactInsuranceDto> getImpactInsurance(
      @PathVariable Long impactInsuranceId) {
    return new ResponseEntity<>(
        impactInsuranceService.getImpactInsuranceById(impactInsuranceId), HttpStatus.OK);
  }

  @GetMapping(value = "/comparator/{companyId}/{year}")
  public ResponseEntity<ImpactInsuranceDto> getComparatorImpactInsurance(
      @PathVariable Long companyId,
      @PathVariable Integer year) {
    return new ResponseEntity<>(
        impactInsuranceService.getComparatorImpactInsurance(companyId, year), HttpStatus.OK);
  }

  @GetMapping(value = "/inv-portal/comparator/{companyId}/{year}")
  public ResponseEntity<ImpactInsuranceDto> getPortalComparatorImpactInsurance(
      @PathVariable Long companyId,
      @PathVariable Integer year) {
    return new ResponseEntity<>(
        impactInsuranceService.getComparatorImpactInsurance(companyId, year), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<ImpactDataDto> saveCompanyImpactInsurances(
      @RequestBody ImpactInsuranceDto impact) {
    try {
      return new ResponseEntity<>(impactCompanyService.saveImpacts(impact),
          HttpStatus.CREATED);
    } catch (CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
