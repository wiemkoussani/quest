package com.africinvest.erp.controller.committee;

import com.africinvest.erp.dto.committee.CommitteeParticipantDto;
import com.africinvest.erp.service.committee.ICommitteeParticipantsService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/committees/participants")
public class CommitteeParticipantsController {

  private final ICommitteeParticipantsService committeeParticipantsService;


  @PostMapping(value = "/{committeeId}")
  public ResponseEntity<CommitteeParticipantDto> saveCommitteeParticipant(
      @PathVariable Long committeeId,
      @RequestBody CommitteeParticipantDto committeeParticipantDto) {
    return new ResponseEntity<>(
        committeeParticipantsService.saveCommitteeParticipant(committeeId, committeeParticipantDto),
        HttpStatus.OK);
  }

  @DeleteMapping(value = "/{committeeId}/{participantId}")
  public ResponseEntity<HttpStatus> deleteParticipantsCommittee(@PathVariable Long committeeId,
      @PathVariable Long participantId) {
    committeeParticipantsService.deleteParticipantsCommittee(committeeId, participantId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/{committeeId}/check-dependencies/{participantId}")
  public ResponseEntity<Map<String, Boolean>> checkSignatureOrPresenceFormExistence(
      @PathVariable Long committeeId,
      @PathVariable Long participantId) {
    Map<String, Boolean> result = new HashMap<>();
    result.put("result",
        committeeParticipantsService.checkSignatureOrPresenceFormExistence(committeeId, participantId));
    return new ResponseEntity<>(result, HttpStatus.OK);
  }
}
