package com.africinvest.erp.controller.committee;

import com.africinvest.erp.dto.committee.PresenceFormDto;
import com.africinvest.erp.exception.CommitteeDuplicateNonPermanentMemberException;
import com.africinvest.erp.exception.CommitteeDuplicatePermanentMemberException;
import com.africinvest.erp.service.committee.ICommitteePresenceFormsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/committees/presence-forms")
public class CommitteePresenceFormsController {

  private final ICommitteePresenceFormsService committeePresenceFormsService;


  @GetMapping(value = "/{committeeId}")
  public ResponseEntity<List<PresenceFormDto>> getPresenceForms(@PathVariable Long committeeId) {
    return new ResponseEntity<>(committeePresenceFormsService.getPresenceForms(committeeId, null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{committeeId}/revision/{revisionId}")
  public ResponseEntity<List<PresenceFormDto>> getPresenceFormsAtSpecificRevision(
      @PathVariable Long committeeId,
      @PathVariable Integer revisionId) {
    return new ResponseEntity<>(committeePresenceFormsService.getPresenceForms(committeeId, revisionId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/{committeeId}")
  public ResponseEntity<Void> saveCommitteePresenceForm(@PathVariable Long committeeId,
                                                        @RequestBody PresenceFormDto presenceFormDto) {
    try {
      committeePresenceFormsService.saveCommitteePresenceForm(committeeId, presenceFormDto);
      return new ResponseEntity<>(HttpStatus.CREATED);
    } catch (CommitteeDuplicateNonPermanentMemberException | CommitteeDuplicatePermanentMemberException ex) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

  @PutMapping(value = "/{presenceFormId}")
  public ResponseEntity<Void> updateCommitteeSignature(@PathVariable Long presenceFormId,
                                                       @RequestBody PresenceFormDto presenceFormDto) {
    committeePresenceFormsService.updateCommitteePresenceForm(presenceFormId, presenceFormDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @DeleteMapping(value = "/{committeeId}/{presenceFormId}")
  public ResponseEntity<Void> deleteCommitteePresenceForm(@PathVariable Long committeeId,
                                                          @PathVariable Long presenceFormId) {
    committeePresenceFormsService.deletePresenceForm(presenceFormId, committeeId);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
