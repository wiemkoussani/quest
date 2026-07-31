package com.africinvest.erp.controller.committee;

import com.africinvest.erp.dto.committee.SignatureDto;
import com.africinvest.erp.exception.CommitteeDuplicateNonPermanentMemberException;
import com.africinvest.erp.exception.CommitteeDuplicatePermanentMemberException;
import com.africinvest.erp.service.committee.ICommitteeSignaturesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/committees/signatures")
public class CommitteeSignaturesController {

  private final ICommitteeSignaturesService committeeSignaturesService;


  @GetMapping(value = "/{committeeId}")
  public ResponseEntity<List<SignatureDto>> getSignatures(@PathVariable Long committeeId) {
    return new ResponseEntity<>(committeeSignaturesService.getSignatures(committeeId, null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{committeeId}/revision/{revisionId}")
  public ResponseEntity<List<SignatureDto>> getSignaturesAtSpecificRevision(
      @PathVariable Long committeeId,
      @PathVariable Integer revisionId) {
    return new ResponseEntity<>(committeeSignaturesService.getSignatures(committeeId, revisionId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/{committeeId}")
  public ResponseEntity<Void> saveCommitteeSignature(@PathVariable Long committeeId,
                                                     @RequestBody SignatureDto signatureDto) {
    try {
      committeeSignaturesService.saveCommitteeSignature(committeeId, signatureDto);
      return new ResponseEntity<>(HttpStatus.CREATED);
    } catch (CommitteeDuplicatePermanentMemberException | CommitteeDuplicateNonPermanentMemberException ex) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }


  @PutMapping(value = "/{signatureId}")
  public ResponseEntity<Void> updateCommitteeSignature(@PathVariable Long signatureId,
                                                       @RequestBody SignatureDto signatureDto) {
    committeeSignaturesService.updateCommitteeSignature(signatureId, signatureDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @DeleteMapping(value = "/{committeeId}/{signatureId}")
  public ResponseEntity<Void> deleteCommitteeSignature(@PathVariable Long committeeId,
                                                       @PathVariable Long signatureId) {
    committeeSignaturesService.deleteSignature(signatureId, committeeId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

}
