package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.deal.DealTeamDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.team.TeamMemberInstanceDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Deal.IDealTeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deal-teams")
public class DealTeamController {

  private final IDealTeamService dealTeamService;


  @GetMapping()
  public ResponseEntity<DealTeamDto> getDealTeam(@RequestParam(name = "id") Long dealId) {
    try {
      return new ResponseEntity<>(dealTeamService.getDealTeam(dealId), HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/default")
  public ResponseEntity<List<TeamMemberInstanceDto>> getDefaultDealTeamByOffice(
      @RequestParam(name = "id", required = true) Long officeId) {
    return new ResponseEntity<>(
        dealTeamService.getDefaultDealTeam(officeId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/default")
  public ResponseEntity<OfficeDto> saveDefaultDealTeamByOffice(@RequestBody OfficeDto officeReq) {
    return new ResponseEntity<>(dealTeamService.saveDefaultDealTeam(officeReq),
        HttpStatus.CREATED);

  }

  @GetMapping(value = "/check/defined")
  ResponseEntity<Map<String, Boolean>> testDealTeamValidation(@RequestParam Long id) {
    Map<String, Boolean> map = new HashMap<>();
    try {
      map.put("teamDefined", dealTeamService.teamDefindedValidation(id));
      return new ResponseEntity<>(map, HttpStatus.OK);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping()
  public ResponseEntity<DealTeamDto> saveDealTeam(
      @RequestParam(name = "id", required = true) Long dealId, @RequestBody DealTeamDto dealTeam) {
    try {
      return new ResponseEntity<>(dealTeamService.saveDealTeam(dealId, dealTeam),
          HttpStatus.CREATED);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }
}
