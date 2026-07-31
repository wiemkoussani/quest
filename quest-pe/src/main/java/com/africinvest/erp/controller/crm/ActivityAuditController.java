package com.africinvest.erp.controller.crm;

import com.africinvest.erp.dto.audit.RevisionDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.exception.ActivityNotFoundException;
import com.africinvest.erp.service.Crm.IActivityRevisionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/activities/revisions")
public class ActivityAuditController {

  private final IActivityRevisionService activityRevisionService;


  @GetMapping(value = "/page/{activityId:^[0-9]*$}")
  public ResponseEntity<ResultListWrapper<RevisionDto>> getActivityRevisionsPageOfActivity(
      @PathVariable Long activityId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    ResultListWrapper<RevisionDto> result = activityRevisionService.getActivityRevisionsPage(
        activityId, page, itemPerPage);
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

  @GetMapping(value = "/{activityId:^[0-9]*$}/revision/{revisionNumber:^[0-9]*$}")
  public ResponseEntity<ActivityDto> getActivityAtSpecificRevision(@PathVariable Long activityId,
                                                                   @PathVariable Integer revisionNumber) {
    ResponseEntity<ActivityDto> response;
    try {
      response = new ResponseEntity<>(
          activityRevisionService.getActivityRevision(activityId, revisionNumber), HttpStatus.OK);
    } catch (ActivityNotFoundException e) {
      response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return response;
  }

  @GetMapping(value = "/most-used-type/{id}/{revisionId}")
  public ResponseEntity<Map<String, String>> getMostUsedActivityTypeAtSpecificRevision(
      @PathVariable Long id, @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
        Collections.singletonMap("result", activityRevisionService.getMostActivityTypeRevision(id, revisionId)),
        HttpStatus.OK);
  }

  @GetMapping(value = "/last-date/{id}/{revisionId}")
  public long getLastActivityDateAtSpecificRevision(@PathVariable Long id,
                                                    @PathVariable Integer revisionId) {
    return activityRevisionService.getLastActivityDateAtSpecificRevision(id, revisionId);
  }

  @GetMapping(value = "/first-date/{id}/{revisionId}")
  public long getFirstActivityDateAtSpecificRevision(@PathVariable Long id,
                                                     @PathVariable Integer revisionId) {
    return activityRevisionService.getFirstActivityDateAtSpecificRevision(id, revisionId);
  }
}
