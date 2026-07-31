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
@RequestMapping("/erp/investor-vehicles")
public class InvestorVehicleFundContactController {

  private final IFundContactsService fundContactsService;

  @GetMapping(value = "/{investorVehicleId}/fund-contacts")
  public ResponseEntity<ResultListWrapper<FundContactsDto>> getFundContactsByInvestorVehicleId(
      @PathVariable Long investorVehicleId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        fundContactsService.getFundContactsByInvestorVehicleId(investorVehicleId, null, page, itemPerPage),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{investorVehicleId}/fund-contacts/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<FundContactsDto>> getInvestorVehicleFundContactsAtSpecificRevision(
      @PathVariable Long investorVehicleId, @PathVariable Integer revisionId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        fundContactsService.getFundContactsByInvestorVehicleId(investorVehicleId, revisionId, page, itemPerPage),
        HttpStatus.OK);
  }
}
