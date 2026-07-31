package com.africinvest.erp.controller.committee;

import com.africinvest.erp.dto.committee.CommitteeDetailDto;
import com.africinvest.erp.service.committee.ICommitteeDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/committees/details")
public class CommitteeDetailController {

  private final ICommitteeDetailService committeeDetailsService;


  @PostMapping()
  public ResponseEntity<CommitteeDetailDto> saveCommitteeDetail(
      @RequestBody CommitteeDetailDto committeeDetailDto) {
    return new ResponseEntity<>(
        committeeDetailsService.saveCommitteeDetail(committeeDetailDto),
        HttpStatus.OK);
  }


  @GetMapping(value = "/{id}")
  public ResponseEntity<CommitteeDetailDto> getCommittEeDetail(@PathVariable Long id) {
    return new ResponseEntity<>(
        committeeDetailsService.getCommitteeDetailById(id, null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{id}/revision/{revisionId}")
  public ResponseEntity<CommitteeDetailDto> getCommittEeDetailAtSpecificRevision(
      @PathVariable Long id,
      @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
        committeeDetailsService.getCommitteeDetailById(id, revisionId),
        HttpStatus.OK);
  }
}
