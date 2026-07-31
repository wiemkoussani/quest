package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.committee.CommitteeMeetingParameters;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.service.Parameter.ICommitteeParameterService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters/committees")
public class CommitteeParameterController {

  private final ICommitteeParameterService committeeParameterService;


  @GetMapping()
  public ResponseEntity<CommitteeMeetingParameters> getCommitteeParameters() {
    return new ResponseEntity<>(
        committeeParameterService.getParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/status")
  public ResponseEntity<List<ParameterDto>> getCommitteeStatusParameter() {
    return new ResponseEntity<>(
        committeeParameterService.getCommitteeStatusParameter(), HttpStatus.OK);
  }

  @GetMapping(value = "/{memberTypeId}")
  public ResponseEntity<CommitteeMeetingParameters> getCommitteeParametersByMemberType(
      @PathVariable Long memberTypeId) {
    return new ResponseEntity<>(
        committeeParameterService.getCommitteeMeetingParametersByMemberTypeId(memberTypeId), HttpStatus.OK);
  }
}
