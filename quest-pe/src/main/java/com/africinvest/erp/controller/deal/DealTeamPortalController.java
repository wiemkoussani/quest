package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.deal.DealTeamDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Deal.IDealTeamService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/portal-deals/inv-portal/deal-teams")
public class DealTeamPortalController {

  private final IDealTeamService dealTeamService;


  @GetMapping()
  public ResponseEntity<DealTeamDto> getPortalDealTeam(
      @RequestParam(name = "id", required = true) Long dealId) {
    try {
      return new ResponseEntity<>(dealTeamService.getDealTeam(dealId), HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/investment")
  public ResponseEntity<Map<String, List<AIUserDto>>> getPortalInvestmentDealTeam(
      @RequestParam(name = "id", required = true) Long dealId) {
    try {
      return new ResponseEntity<>(
          dealTeamService.getInvestmentDealTeam(dealId),
          HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
