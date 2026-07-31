package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.GrantTeamDto;
import com.africinvest.erp.service.grantmanagement.IGrantTeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/grant/teams")
public class GrantTeamController {

  private final IGrantTeamService grantTeamService;

  @PostMapping
  public ResponseEntity<GrantTeamDto> saveGrantTeam(@RequestBody GrantTeamDto grantTeamDto) {
    return new ResponseEntity<>(grantTeamService.saveGrantTeam(grantTeamDto), HttpStatus.OK);
  }

  @GetMapping("/{id}")
  public ResponseEntity<GrantTeamDto> getTeamByGrantId(@PathVariable Long id) {
    return new ResponseEntity<>(grantTeamService.getTeamByGrantId(id), HttpStatus.OK);
  }
}
