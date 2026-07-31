package com.africinvest.erp.controller.process;

import com.africinvest.erp.dto.ResultMessageDto;
import com.africinvest.erp.dto.workflow.ProcessArtifactInstanceVersionDto;
import com.africinvest.erp.service.process.IProcessService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process")
public class ProcessController {

  private final IProcessService processService;


  @GetMapping(value = "/artifact/versions/{id}")
  public ResponseEntity<List<ProcessArtifactInstanceVersionDto>> getProcessArtifactVersions(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processService.getProcessArtifactVersions(id), HttpStatus.OK);
  }


  @PostMapping(value = "/document/{id}/recent-versions")
  public ResponseEntity<ResultMessageDto> replaceOneWithMultiple(@PathVariable Long id,
      @RequestBody List<Long> recentVersionsIdList) {
    ;
    return new ResponseEntity<>(
        processService.updateDocument(id, recentVersionsIdList), HttpStatus.OK);
  }
}
