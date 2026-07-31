package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.FundContactCheckDto;
import com.africinvest.erp.dto.fund.FundContactsDto;
import com.africinvest.erp.dto.fund.FundContactsParametersDto;
import com.africinvest.erp.service.Fund.IFundContactsService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/fund-contacts")
public class FundContactsController {

  private final IFundContactsService fundContactsService;


  @GetMapping(value = "/parameters")
  public ResponseEntity<FundContactsParametersDto> getParameters() {
    return new ResponseEntity<>(
        fundContactsService.getFundContactsParameters(), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<FundContactsDto> saveFundContacts(
      @RequestBody FundContactsDto fundContactsDto) {
    ResponseEntity<FundContactsDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (fundContactsDto != null) {
      responseEntity = new ResponseEntity<>(
          fundContactsService.saveFundContacts(fundContactsDto),
          HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<FundContactsDto>> getFundContactsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page) {
    return new ResponseEntity<>(
        fundContactsService.getFundContactsPage(page),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{fundContactsId}")
  public ResponseEntity<FundContactsDto> getFundContacts(@PathVariable Long fundContactsId) {
    return new ResponseEntity<>(
        fundContactsService.getFundContactsById(fundContactsId, null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/funds/{fundId}")
  public ResponseEntity<ResultListWrapper<FundContactsDto>> getFundContactsByFundId(
      @PathVariable Long fundId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page) {
    return new ResponseEntity<>(
        fundContactsService.getFundContactsByFundId(fundId, null, page), HttpStatus.OK);
  }

  @GetMapping(value = "/funds/{fundId}/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<FundContactsDto>> getFundContactsByFundIdAtSpecificRevision(
      @PathVariable Long fundId,
      @PathVariable Integer revisionId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page) {
    return new ResponseEntity<>(
        fundContactsService.getFundContactsByFundId(fundId, revisionId, page), HttpStatus.OK);
  }

  @GetMapping(value = "/funds/{fundId}/{revisionNumber}")
  public ResponseEntity<ResultListWrapper<FundContactsDto>> getDeletedFundContactsByFundId(
      @PathVariable Long fundId, @PathVariable Integer revisionNumber,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page) {
    return new ResponseEntity<>(
        fundContactsService.getDeletedFundContactsByFundId(fundId, revisionNumber), HttpStatus.OK);

  }

  @PostMapping(value = "/check/existence")
  public ResponseEntity<Map<String, Boolean>> fundContactValidation(
      @RequestBody(required = true) FundContactCheckDto fundContactCheckDto) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", fundContactsService.checkFundContactExistence(fundContactCheckDto));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  /**** Investor portal ****/

  @GetMapping(value = "/inv-portal/funds/{fundId}")
  public ResponseEntity<ResultListWrapper<FundContactsDto>> getPortalFundContactsByFundId(
      @PathVariable Long fundId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page) {
    return new ResponseEntity<>(
        fundContactsService.getFundContactsByFundId(fundId, 0, page), HttpStatus.OK);

  }

  @DeleteMapping(value = "/{fundContactId}")
  public void removeCompany(@PathVariable Long fundContactId) {
    fundContactsService.deleteFundContact(fundContactId);
  }

}
