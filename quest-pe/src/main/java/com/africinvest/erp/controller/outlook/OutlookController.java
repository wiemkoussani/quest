package com.africinvest.erp.controller.outlook;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.MeetingDto;
import com.africinvest.erp.dto.company.OutlookMeetingParametersDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.task.ManualTaskDto;
import com.africinvest.erp.exception.NotAllowedFileContentType;
import com.africinvest.erp.service.outlook.IOutlookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/outlook")
public class OutlookController {


  private final IOutlookService outlookService;


  @PostMapping(value = "/manual-task")
  public ResponseEntity<ManualTaskDto> saveManualTask(@RequestBody ManualTaskDto task) {
    ResponseEntity<ManualTaskDto> manualTaskDto = null;
    if (task != null) {
      manualTaskDto = new ResponseEntity<>(outlookService.saveManualTask(task),
          HttpStatus.CREATED);
    }
    return manualTaskDto;
  }

  @GetMapping(value = "/meetings/parameters")
  public ResponseEntity<OutlookMeetingParametersDto> getMeetingParameters() {
    return new ResponseEntity<>(outlookService.getMeetingParameters(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/meetings/list")
  public ResponseEntity<ResultListWrapper<MeetingDto>> getMeetingsByPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int pageNumber
  ) {
    return new ResponseEntity<>(
        outlookService.getMeetingsByPage(pageNumber), HttpStatus.OK);
  }

  @PostMapping(value = "/document")
  public @ResponseBody
  ResponseEntity<DocumentDto> uploadDocumentWithOwner(HttpServletRequest request,
                                                      HttpServletResponse response) throws IllegalStateException {
    try {
      return new ResponseEntity<>(
          outlookService.uploadDocumentWithOwner(request, response),
          HttpStatus.ACCEPTED);
    } catch (IOException | NotAllowedFileContentType exception) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    }
  }

}
