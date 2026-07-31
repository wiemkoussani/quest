package com.africinvest.erp.controller.committee;

import com.africinvest.erp.dto.committee.CommitteeUserMembershipDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.service.committee.ICommitteeMembershipService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/committees/memberships")
public class CommitteeMembershipController {

  private final ICommitteeMembershipService committeeMembershipService;


  @GetMapping()
  public ResponseEntity<ResultListWrapper<CommitteeUserMembershipDto>> getMembershipByType(
      @RequestParam(name = "committeeType", required = true) String committeeType) {
    ResultListWrapper<CommitteeUserMembershipDto> membershipConfig = committeeMembershipService
        .getMembershipConfigurationByType(committeeType);
    return new ResponseEntity<>(
        membershipConfig, HttpStatus.OK);
  }

  @GetMapping(value = "/type")
  public ResponseEntity<List<CommitteeUserMembershipDto>> getCommitteeUserList(
      @RequestParam(name = "committeeType", required = true) String committeeType) {
    List<CommitteeUserMembershipDto> membershipConfig = committeeMembershipService
        .getMembershipConfigByType(committeeType);
    return new ResponseEntity<>(
        membershipConfig, HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<Void> saveCommitteeMembership(
      @RequestParam(name = "committeeType", required = true) String committeeType,
      @RequestBody List<CommitteeUserMembershipDto> committeeMembershipsList) {
    committeeMembershipService.saveCommitteeMembership(committeeMembershipsList, committeeType);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }


  @GetMapping(value = "/{membershipId}")
  public ResponseEntity<List<CommitteeUserMembershipDto>> getCommitteeUserListByMembershipId(
      @PathVariable Long membershipId,
      @RequestParam(name = "committeeType", required = true) String committeeType) {
    List<CommitteeUserMembershipDto> membershipConfig = committeeMembershipService
        .getMembershipConfigById(membershipId, committeeType);
    return new ResponseEntity<>(
        membershipConfig, HttpStatus.OK);
  }

  @GetMapping(value = "/type/{committeeMeetingTypeId}")
  public ResponseEntity<List<AIUserDto>> getCommitteeUserMembership(
      @PathVariable Long committeeMeetingTypeId,
      @RequestParam(name = "permanent", required = true, defaultValue = "true") Boolean permanent) {
    return new ResponseEntity<>(
        committeeMembershipService.getCommiteeUserMembership(committeeMeetingTypeId, permanent),
        HttpStatus.OK);
  }
}
