package com.africinvest.erp.controller.coInvestor;

import com.africinvest.erp.dto.company.CoInvestorDto;
import com.africinvest.erp.service.Deal.IDealCoInvestorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/co-investors")
public class DealCoInvestorController {

  private final IDealCoInvestorService dealCoInvestorService;


  @PostMapping(value = "/{dealId}")
  public ResponseEntity<CoInvestorDto> saveCoInvestor(@PathVariable Long dealId,
                                                      @RequestBody CoInvestorDto coInvestor) {
      return new ResponseEntity<>(
          dealCoInvestorService.saveCoInvestorByDeal(dealId, coInvestor),
          HttpStatus.CREATED);
  }


  @GetMapping(value = "/{dealId}")
  public ResponseEntity<Set<CoInvestorDto>> getCoInvestorsList(@PathVariable Long dealId) {
      return new ResponseEntity<>(
          dealCoInvestorService.getCoInvestorsListByDeal(dealId, null),
          HttpStatus.OK);
  }

  @GetMapping(value = "/{dealId}/revision/{revisionId}")
  public ResponseEntity<Set<CoInvestorDto>> getCoInvestorsListAtSpecificRevision(
      @PathVariable Long dealId,
      @PathVariable Integer revisionId) {
      return new ResponseEntity<>(
          dealCoInvestorService.getCoInvestorsListByDeal(dealId, revisionId),
          HttpStatus.OK);

  }

  @GetMapping(value = "/inv-portal/{dealId}")
  public ResponseEntity<Set<CoInvestorDto>> getPortalCoInvestorsList(@PathVariable Long dealId) {
      return new ResponseEntity<>(
          dealCoInvestorService.getCoInvestorsListByDeal(dealId, null), HttpStatus.OK);

  }
}
