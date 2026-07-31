package com.africinvest.erp.controller.investor;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.FundContactsDto;
import com.africinvest.erp.service.Fund.IFundContactsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/investors/fund-contacts")
public class InvestorFundContactController {

  private final IFundContactsService fundContactsService;


  @GetMapping(value = "/{investorId}")
  public ResponseEntity<ResultListWrapper<FundContactsDto>> getFundContactsByInvestorId(
      @PathVariable Long investorId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        fundContactsService.getFundContactsByInvestorId(investorId, null, page, itemPerPage),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{investorId}/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<FundContactsDto>> getInvestorFundContactsAtSpecificRevision(
      @PathVariable Long investorId, @PathVariable Integer revisionId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        fundContactsService.getFundContactsByInvestorId(investorId, revisionId, page, itemPerPage),
        HttpStatus.OK);
  }

  @PostMapping(value = "/{investorId}")
  public ResponseEntity<FundContactsDto> postFundContacts(@PathVariable Long investorId,
                                                          @RequestBody FundContactsDto fundContactsDto) {
    ResponseEntity<FundContactsDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (fundContactsDto != null) {
      responseEntity = new ResponseEntity<>(
          fundContactsService.saveFundContacts(investorId, fundContactsDto), HttpStatus.CREATED);
    }
    return responseEntity;
  }

}
