package com.africinvest.erp.controller.Audit;

import com.africinvest.erp.dto.audit.RevisionDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.deal.BasicDealDetailsDto;
import com.africinvest.erp.dto.fundRaising.ActivityFundRaisingDto;
import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.service.Audit.IAuditService;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/entities/revisions")
@RequiredArgsConstructor
public class EntityAuditController {

  private final IAuditService revisionService;


  @GetMapping(value = "/{entityName}/page/{entityId:^[0-9]*$}")
  public ResponseEntity<ResultListWrapper<RevisionDto>> getEntityRevisionsPageOfEntity(
      @PathVariable Long entityId,
      @PathVariable String entityName,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {

    ResultListWrapper<RevisionDto> result = revisionService.getRevisionsPage(entityName, entityId,
        page, itemPerPage);
    return new ResponseEntity<>(result, HttpStatus.OK);

  }


  @GetMapping(value = "/{entityName}/{entityId:^[0-9]*$}/{revisionNumber:^[0-9]*$}")
  public ResponseEntity<Object> getActivityAtSpecificRevision(
      @PathVariable Long entityId,
      @PathVariable Integer revisionNumber,
      @PathVariable String entityName
  ) {
    ResponseEntity<Object> response;
    try {
      response = new ResponseEntity<>(
          revisionService.getRevision(entityName, entityId, revisionNumber), HttpStatus.OK);
    } catch (Exception e) {
      response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return response;
  }

  @GetMapping(value = "/{entityName}/{entityId:^[0-9]*$}/")
  public ResponseEntity<RevisionDto> getDeletedEntity(
      @PathVariable Long entityId,
      @PathVariable String entityName
  ) {
    ResponseEntity<RevisionDto> response;
    try {
      response = new ResponseEntity<>(
          revisionService.getDeletedEntity(entityName, entityId), HttpStatus.OK);
    } catch (Exception e) {
      response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return response;
  }

  @GetMapping(value = "/{entityName}")
  public ResponseEntity<ResultListWrapper<RevisionDto>> getDeletedContacts(
      @PathVariable String entityName,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {

    ResultListWrapper<RevisionDto> result = revisionService.getDeletedEntityPage(entityName, page,
        itemPerPage);
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

  @GetMapping(value = "/alerts/{entityId}/{revisionNumber}")
  public ResponseEntity<ResultListWrapper<AlertDto>> getEntityAlertsAtSpecificRevision(
      @PathVariable Long entityId, @PathVariable Integer revisionNumber) {
    ResponseEntity<ResultListWrapper<AlertDto>> response;

    try {
      response = new ResponseEntity<>(
          revisionService.getEntityAlertsAtSpecificRevision(entityId, revisionNumber),
          HttpStatus.OK);
    } catch (Exception e) {
      System.out.println(e);
      response = new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }
    return response;

  }


  @GetMapping(value = "/{entityId}/activities/{revisionNumber}")
  public ResponseEntity<List<ActivityDto>> getEntityActivitiesAtSpecificRevision(
      @PathVariable Long entityId, @PathVariable Integer revisionNumber) {
    ResponseEntity<List<ActivityDto>> response;

    try {
      response = new ResponseEntity<>(
          revisionService.getEntityActivitiesAtSpecificRevision(entityId, revisionNumber),
          HttpStatus.OK);
    } catch (Exception e) {
      response = new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }
    return response;

  }


  @GetMapping(value = "/loans/funds/{fundId}/{revisionNumber}")
  public ResponseEntity<ResultListWrapper<LoanDto>> getLoansPageSpecificRevision(
      @PathVariable Long fundId,
      @PathVariable Integer revisionNumber,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        revisionService.getLoansPageAtSpecificRevision(fundId, revisionNumber, page,
            itemPerPage), HttpStatus.OK);

  }

  //Temporary code, will be merged with getDealDetails in the future
  @GetMapping(value = "/deals/{dealId}/{revisionId}")
  public ResponseEntity<BasicDealDetailsDto> getDealDetailsAtSpecificRevision(
      @PathVariable Long dealId, @PathVariable Integer revisionId, Principal principal) {
    try {
      ResponseEntity<BasicDealDetailsDto> dealDetails;
      dealDetails = new ResponseEntity<>(
          revisionService.getMainDealDetailsAtSpecificRevision(dealId, revisionId, principal),
          HttpStatus.OK);
      return dealDetails;
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @GetMapping(value = "/fund-raising-activities/{fundId}/{revisionId}")
  public ResponseEntity<List<ActivityFundRaisingDto>> getFundRaisingActivitiesAtSpecificRevision(
      @PathVariable Long fundId, @PathVariable Integer revisionId) {
    try {
      return new ResponseEntity<>(
          revisionService.findFundRaisingActivitiesAtSpecificRevision(fundId, revisionId),
          HttpStatus.OK);
    } catch (Exception e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }

  }


}
