package com.africinvest.erp.controller.dealAndCompany;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.esg.APSValuationDto;
import com.africinvest.erp.dto.esg.ESGActionPlanDto;
import com.africinvest.erp.dto.esg.FicheESGDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.ESG.IESGService;
import com.africinvest.erp.service.ESG.IEsgGptPredictionService;
import com.africinvest.erp.service.exportExcelCSV.IFicheESGExportService;

import java.security.Principal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/deal-companies/esg")
public class DealCompanyESGController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IESGService esgService;
  private final IFicheESGExportService esgExportService;
  private final IEsgGptPredictionService esgGptPredictionService;

  public DealCompanyESGController(IESGService esgService, IFicheESGExportService esgExportService,
      IEsgGptPredictionService esgGptPredictionService) {
    this.esgService = esgService;
    this.esgExportService = esgExportService;
    this.esgGptPredictionService = esgGptPredictionService;
  }

  @PostMapping(value = "/{dealId}/action-plan")
  public ResponseEntity<ESGActionPlanDto> saveESGActionPlan(@PathVariable Long dealId,
      @RequestBody ESGActionPlanDto actionPlan) {
    try {
      return new ResponseEntity<>(esgService.saveESGActionPlan(dealId, actionPlan),
          HttpStatus.CREATED);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/{dealId}/fiche")
  public ResponseEntity<FicheESGDto> postFicheESG(@PathVariable Long dealId,
      @RequestBody FicheESGDto ficheESGDto) {
    ResponseEntity<FicheESGDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (ficheESGDto != null && dealId != null) {
      try {
        responseEntity = new ResponseEntity<>(esgService.saveFiche(dealId, ficheESGDto),
            HttpStatus.CREATED);
      } catch (DealNotFoundException | CompanyNotFoundException e) {
        responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
      }
    }
    return responseEntity;
  }

  @GetMapping(value = "/{dealId}/fiche")
  public ResponseEntity<FicheESGDto> getInvestor(@PathVariable Long dealId) {
    ResponseEntity<FicheESGDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (dealId != null) {
      try {
        responseEntity = new ResponseEntity<>(esgService.getFiche(dealId, null),
            HttpStatus.OK);
      } catch (DealNotFoundException | CompanyNotFoundException e) {
        responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
      }
    }
    return responseEntity;
  }

  @GetMapping(value = "/{dealId}/fiche/revision/{revisionId}")
  public ResponseEntity<FicheESGDto> getCompanyFicheESGAtSpecificRevision(@PathVariable Long dealId,
      @PathVariable Integer revisionId) {
    ResponseEntity<FicheESGDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (dealId != null) {
      try {
        responseEntity = new ResponseEntity<>(esgService.getFiche(dealId, revisionId),
            HttpStatus.OK);
      } catch (DealNotFoundException | CompanyNotFoundException e) {
        responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
      }
    }
    return responseEntity;
  }

  @PostMapping(value = "/{dealId}/fiche/export")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportFicheESG(@PathVariable Long dealId) {
    try {
      DocumentDto document = esgExportService.exportFicheESGByDeal(dealId);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException | CompanyNotFoundException | DealNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/inv-portal/{dealId}/fiche")
  public ResponseEntity<FicheESGDto> getPortalDealCompanyFicheEsg(@PathVariable Long dealId) {
    ResponseEntity<FicheESGDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (dealId != null) {
      try {
        responseEntity = new ResponseEntity<>(esgService.getFiche(dealId, null),
            HttpStatus.OK);
      } catch (DealNotFoundException | CompanyNotFoundException e) {
        responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
      }
    }
    return responseEntity;
  }

  @GetMapping(value = "/inv-portal/{dealId}/action-plan")
  public ResponseEntity<ResultListWrapper<ESGActionPlanDto>> getPortalESGActionPlanList(
      @PathVariable Long dealId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int pageNumber,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    try {
      return new ResponseEntity<>(
          esgService.getESGActionPlanList(dealId, pageNumber, itemPerPage), HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/{dealId}/ai-autofill")
  public ResponseEntity<APSValuationDto> getDealGptInsight(
      @PathVariable Long dealId,
      @RequestBody APSValuationDto apsValuation,
      Principal principal){
    return new ResponseEntity<>(esgGptPredictionService.analyseEsgUsingAi(dealId, apsValuation, principal), HttpStatus.OK);
  }
}
