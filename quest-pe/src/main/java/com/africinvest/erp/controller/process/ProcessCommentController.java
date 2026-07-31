package com.africinvest.erp.controller.process;

import com.africinvest.erp.dto.workflow.ProcessCommentDto;
import com.africinvest.erp.service.process.IProcessCommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/comments")
public class ProcessCommentController {
  
  private final IProcessCommentService processCommentService;


  @PostMapping(value = "/step")
  public ResponseEntity<Void> saveStepComment(@RequestBody ProcessCommentDto processCommentDto) {
    processCommentService.saveStepComment(processCommentDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/artifact")
  public ResponseEntity<Void> saveArtifactComment(
      @RequestBody ProcessCommentDto processCommentDto) {
    processCommentService.saveArtifactComment(processCommentDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/reply")
  public ResponseEntity<Void> saveCommentReply(@RequestBody ProcessCommentDto processCommentDto) {
    processCommentService.saveCommentReply(processCommentDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
