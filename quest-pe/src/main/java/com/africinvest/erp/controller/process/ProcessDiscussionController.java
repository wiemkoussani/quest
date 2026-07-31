package com.africinvest.erp.controller.process;

import com.africinvest.erp.dto.workflow.ProcessCommentDto;
import com.africinvest.erp.service.process.IProcessDiscussionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/discussion")
public class ProcessDiscussionController {

  private final IProcessDiscussionService processDiscussionService;


  @GetMapping(value = "/step/{id}")
  public ResponseEntity<List<ProcessCommentDto>> getProcessStepDiscussion(@PathVariable Long id) {
    return new ResponseEntity<>(
        processDiscussionService.getProcessStepDiscussion(id),
        HttpStatus.OK);
  }

  @GetMapping(value = "/artifact/{id}")
  public ResponseEntity<List<ProcessCommentDto>> getProcessArtifactDiscussion(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processDiscussionService.getProcessArtifactDiscussion(id),
        HttpStatus.OK);
  }

}
