package com.africinvest.erp.controller.company;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.esg.ESGActionPlanDto;
import com.africinvest.erp.dto.esg.FicheESGDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.service.ESG.IESGService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies/esg")
public class CompanyESGController {

  private final IESGService esgService;


  @PostMapping(value = "/{companyId}/fiche")
  public ResponseEntity<FicheESGDto> saveFicheESG(@PathVariable Long companyId,
      @RequestBody FicheESGDto ficheESGDto) {
    ResponseEntity<FicheESGDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (ficheESGDto != null && companyId != null) {
      try {
        responseEntity = new ResponseEntity<>(
            esgService.saveFicheByCompany(companyId, ficheESGDto), HttpStatus.CREATED);
      } catch (CompanyNotFoundException e) {
        responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
      }
    }
    return responseEntity;
  }

  @GetMapping(value = "/{companyId}/fiche")
  public ResponseEntity<FicheESGDto> getFicheESG(@PathVariable Long companyId) {
    ResponseEntity<FicheESGDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (companyId != null) {
      try {
        responseEntity = new ResponseEntity<>(esgService.getFicheByCompany(companyId),
            HttpStatus.OK);
      } catch (CompanyNotFoundException e) {
        responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
      }
    }
    return responseEntity;
  }

  /*** ESG action plan ***/
  @PostMapping(value = "{companyId}/action-plan")
  public ResponseEntity<ESGActionPlanDto> saveESGActionPlan(@PathVariable Long companyId,
      @RequestBody ESGActionPlanDto actionPlan) {
    try {
      return new ResponseEntity<>(
          esgService.saveCompanyESGActionPlan(companyId, actionPlan), HttpStatus.CREATED);
    } catch (CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{companyId}/action-plan")
  public ResponseEntity<ResultListWrapper<ESGActionPlanDto>> getESGActionPlanList(
      @PathVariable Long companyId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int pageNumber,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    try {
      return new ResponseEntity<>(
          esgService.getESGActionPlanListByCompany(companyId, pageNumber, itemPerPage),
          HttpStatus.OK);
    } catch (CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


}
