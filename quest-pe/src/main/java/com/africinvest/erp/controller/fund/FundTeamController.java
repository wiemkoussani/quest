package com.africinvest.erp.controller.fund;


import com.africinvest.erp.dto.fund.DynamicFundTeamDto;
import com.africinvest.erp.dto.team.TeamDefinitionDto;
import com.africinvest.erp.dto.team.TeamGroupDto;
import com.africinvest.erp.service.Fund.IFundTeamService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/fund-teams")
public class FundTeamController {

  private final IFundTeamService fundTeamService;


  @PostMapping(value = "/definition")
  public ResponseEntity<Void> saveFundTeamDefinition(
      @RequestBody List<TeamGroupDto> teamGroupsDto) {
    fundTeamService.saveTeamDefinition(teamGroupsDto);
    return new ResponseEntity<>(HttpStatus.ACCEPTED);
  }

  @GetMapping(value = "/definition/last-definition")
  public ResponseEntity<TeamDefinitionDto> getLastFundTeamDefinition() {
    return new ResponseEntity<>(fundTeamService.getLastTeamDefinition(),
        HttpStatus.ACCEPTED);
  }

  @PostMapping(value = "/dynamic")
  public ResponseEntity<DynamicFundTeamDto> saveDynamicFundTeam(
      @RequestBody DynamicFundTeamDto dynamicFundTeamDto) {
      DynamicFundTeamDto savedDynamicFundTeamDto=fundTeamService.updateDynamicFundTeam(dynamicFundTeamDto);
    return new ResponseEntity<>(savedDynamicFundTeamDto,HttpStatus.OK);
  }

  @GetMapping(value = "/dynamic/{fundId}")
  public ResponseEntity<DynamicFundTeamDto> getDynamicFundTeam(@PathVariable Long fundId) {
    return new ResponseEntity<>(
        fundTeamService.getDynamicFundTeam(fundId, null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/dynamic/{fundId}/revision/{revisionId}")
  public ResponseEntity<DynamicFundTeamDto> getDynamicFundTeamAtSpecificRevision(
      @PathVariable Long fundId,
      @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
        fundTeamService.getDynamicFundTeam(fundId, revisionId),
        HttpStatus.OK);
  }


}
