package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.esg.ESGActionPlanParametersDto;
import com.africinvest.erp.dto.esg.FicheESGParametersDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Parameter.IESGParameterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters")
public class ESGParameterController {


  private final IESGParameterService esgParameterService;


  @GetMapping(value = "/esg-action-plan")
  public ResponseEntity<ESGActionPlanParametersDto> getESGActionPlanParameters() {
    return new ResponseEntity<>(esgParameterService.getESGActionPlanParameters(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{dealId}/portal-fiche-esg")
  public ResponseEntity<FicheESGParametersDto> getESGPortalParameters(@PathVariable Long dealId) {
    ResponseEntity<FicheESGParametersDto> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          esgParameterService.getESGPortalFicheParameters(dealId),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }

  @GetMapping(value = "/{dealId}/fiche-esg")
  public ResponseEntity<FicheESGParametersDto> getFicheParameters(@PathVariable Long dealId) {
    ResponseEntity<FicheESGParametersDto> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          esgParameterService.getFicheParameters(dealId, null),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }

  @GetMapping(value = "/{dealId}/fiche-esg/revision/{revisionId}")
  public ResponseEntity<FicheESGParametersDto> getFicheParametersAtSpecificRevision(
      @PathVariable Long dealId,
      @PathVariable Integer revisionId) {
    ResponseEntity<FicheESGParametersDto> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          esgParameterService.getFicheParameters(dealId, revisionId),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }


  @GetMapping(value = "/companies/{companyId}/fiche-esg")
  public ResponseEntity<FicheESGParametersDto> getCompanyFicheParameters(
      @PathVariable Long companyId) {
    ResponseEntity<FicheESGParametersDto> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          esgParameterService.getCompanyFicheParameters(companyId),
          HttpStatus.OK);
    } catch (CompanyNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }

  /**** Investor portal ****/

  @GetMapping(value = "/inv-portal/{dealId}/portal-fiche-esg")
  public ResponseEntity<FicheESGParametersDto> getESGPortalFicheParameters(@PathVariable Long dealId) {
    ResponseEntity<FicheESGParametersDto> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          esgParameterService.getESGPortalFicheParameters(dealId),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }
}
