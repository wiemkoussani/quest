package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.team.OtherTeamDto;
import com.africinvest.erp.service.Parameter.IOtherTeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/other-teams")
public class OtherTeamController {

  private final IOtherTeamService otherTeamService;

  @GetMapping()
  public ResponseEntity<List<OtherTeamDto>> getTeams() {
    return new ResponseEntity<>(otherTeamService.getTeams(), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<OtherTeamDto> saveTeams(@RequestBody OtherTeamDto otherTeam) {
    return new ResponseEntity<>(otherTeamService.saveTeam(otherTeam), HttpStatus.OK);
  }


  @DeleteMapping(value = "/{id}")
  public ResponseEntity<Void> deleteTeam(
      @PathVariable Long id) {
    otherTeamService.deleteTeam(id);
    return new ResponseEntity<>(HttpStatus.ACCEPTED);
  }


  @PostMapping(value = "/validate")
  public Boolean validateEmail(@RequestBody String email) {
    return otherTeamService.validateOtherTeamEmail(email);
  }

}
