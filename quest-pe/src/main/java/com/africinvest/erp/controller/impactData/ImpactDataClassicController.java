package com.africinvest.erp.controller.impactData;

import com.africinvest.erp.dto.impactData.ImpactClassicDto;
import com.africinvest.erp.dto.impactData.ImpactDataDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.service.impactData.IImpactClassicService;
import com.africinvest.erp.service.impactData.IImpactCompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/impacts/classic")
public class ImpactDataClassicController {

  private final IImpactClassicService impactClassicService;
  private final IImpactCompanyService impactCompanyService;


  @GetMapping(value = "/{impactClassicId}")
  public ResponseEntity<ImpactClassicDto> getImpactClassic(@PathVariable Long impactClassicId) {

    return new ResponseEntity<>(
        impactClassicService.getImpactClassicById(impactClassicId), HttpStatus.OK);
  }

  @GetMapping(value = "/comparator/{companyId}/{year}")
  public ResponseEntity<ImpactClassicDto> getComparatorImpactClassic(@PathVariable Long companyId,
      @PathVariable Integer year) {

    return new ResponseEntity<>(
        impactClassicService.getComparatorImpactClassic(companyId, year), HttpStatus.OK);
  }

  @GetMapping(value = "/inv-portal/comparator/{companyId}/{year}")
  public ResponseEntity<ImpactClassicDto> getPortalComparatorImpactClassic(
      @PathVariable Long companyId,
      @PathVariable Integer year) {
    return new ResponseEntity<>(
        impactClassicService.getComparatorImpactClassic(companyId, year), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<ImpactDataDto> saveCompanyImpactClassics(
      @RequestBody ImpactClassicDto impact) {
    try {
      return new ResponseEntity<>(impactCompanyService.saveImpacts(impact),
          HttpStatus.CREATED);
    } catch (CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
