package com.africinvest.erp.controller.outlook;

import com.africinvest.erp.dto.commons.OutlookActivityParametersDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.crm.ActivityFilterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.ExcessFileSize;
import com.africinvest.erp.exception.NotAllowedFileContentType;
import com.africinvest.erp.service.outlook.IOutlookActivityService;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/outlook/activities")
public class OutlookActivityController {

  private final IOutlookActivityService outlookActivityService;

  @PostMapping(value = "/multiple-upload")
  public @ResponseBody ResponseEntity<List<DocumentDto>> uploadMultipleDocument(
      MultipartHttpServletRequest request,
      HttpServletResponse response) {
    try {
      return new ResponseEntity<>(
          outlookActivityService.uploadMultipleDocument(request, response),
          HttpStatus.ACCEPTED);
    } catch (IOException exception) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    } catch (NotAllowedFileContentType e) {
      throw new RuntimeException(e);
    }
  }

  @PostMapping(value = "/list")
  public ResponseEntity<ResultListWrapper<ActivityDto>> getActivitiesByPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int pageNumber,
      @RequestParam(name = "user") String username,
      @RequestBody ActivityFilterDto filter) {
    return new ResponseEntity<>(
        outlookActivityService.getActivitiesByPage(pageNumber, username, filter), HttpStatus.OK);
  }

  @GetMapping(value = "/parameters")
  public ResponseEntity<OutlookActivityParametersDto> getActivityParameters() {
    return new ResponseEntity<>(outlookActivityService.getActivityParameters(),
        HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<ActivityDto> saveActivity(@RequestBody ActivityDto activity) {
    return new ResponseEntity<>(outlookActivityService.saveActivity(activity),
        HttpStatus.CREATED);
  }

  @PostMapping(value = "/upload")
  public @ResponseBody ResponseEntity<DocumentDto> uploadDocument(
      MultipartHttpServletRequest request,
      HttpServletResponse response) {
    try {
      return new ResponseEntity<>(outlookActivityService.uploadDocument(request, response),
          HttpStatus.ACCEPTED);
    } catch (IOException | NotAllowedFileContentType exception) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    } catch (ExcessFileSize e) {
      throw new RuntimeException(e);
    }
  }
}
