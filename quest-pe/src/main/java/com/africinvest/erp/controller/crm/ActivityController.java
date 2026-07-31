package com.africinvest.erp.controller.crm;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.crm.ActivityFilterDto;
import com.africinvest.erp.exception.ActivityNotFoundException;
import com.africinvest.erp.service.Crm.IActivityAccessRightsService;
import com.africinvest.erp.service.Crm.IActivitySearchService;
import com.africinvest.erp.service.Crm.IActivityService;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/activities")
public class ActivityController {

  private final IActivityService activityService;
  private final IActivitySearchService activitySearchService;
  private final IActivityAccessRightsService activityAccessRightsService;


  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'addActivity')")
  public ResponseEntity<ActivityDto> postActivity(@RequestBody ActivityDto activity) {
    ResponseEntity<ActivityDto> activityDto = null;
    if (activity != null) {
      activityDto = new ResponseEntity<>(activityService.saveActivity(activity), HttpStatus.CREATED);
    }
    return activityDto;
  }


  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<ActivityDto> getActivity(@PathVariable Long id) {
    ResponseEntity<ActivityDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {
      try {
        ActivityDto activityDto = activityService.getActivity(id);
        return new ResponseEntity<>(activityDto, HttpStatus.OK);
      } catch (ActivityNotFoundException e) {
        return response;
      }
    }
    return response;
  }


  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<ActivityDto>> getActivityPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "displayActivitiesParam", required = false, defaultValue = "all") String displayActivitiesParam,
      @RequestParam(name = "companyId", required = false) Long companyId,
      @RequestParam(name = "fundId", required = false) Long fundId,
      @RequestParam(name = "ruleId", required = false) Long ruleId,
      @RequestParam(name = "applyAccessRights", required = false, defaultValue = "true") boolean applyAccessRights,
      @RequestBody ActivityFilterDto filter) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order, groupByField, searchTerm);
    return new ResponseEntity<>(
        activityService.getActivityPage(filter, pageRequest, specificationConfig, displayActivitiesParam, companyId, fundId, ruleId,
            applyAccessRights),
        HttpStatus.OK);
  }


  @DeleteMapping(value = "/{activityId}")
  public void deleteActivity(@PathVariable Long activityId) {
    activityService.deleteActivity(activityId);
  }

  @PostMapping(value = "/participants")
  public List<ActivityDto> findActivitiesByExtParticipants(@RequestBody Long extParticipants) {
    return activitySearchService.findActivitiesByExtParticipants(extParticipants, null);
  }


  @GetMapping(value = "/participants/type/{id}")
  public List<int[]> findActivitiesByExtParticipantsAndType(@PathVariable Long id, @RequestParam(name = "type") String type,
      @RequestParam(name = "filter") String filter) {
    return activitySearchService.findActivitiesByExtParticipantsAndType(id, type, filter);
  }

  @GetMapping(value = "/last-date/{id}")
  public long getLastActivityDate(@PathVariable Long id) {
    return activitySearchService.getLastActivityDate(id, null);
  }

  @GetMapping(value = "/first-date/{id}")
  public long getFirstActivityDate(@PathVariable Long id) {
    return activitySearchService.getFirstActivityDate(id, null);
  }

  @GetMapping("/lastActivityDateByMission/{id}")
  public long getLastActivityDateByMission(@PathVariable Long id) {
    return activitySearchService.getLastActivityDateByMission(id);
  }


  @GetMapping(value = "/most-used-type/{id}")
  public ResponseEntity<Map<String, String>> getMostUsedActivityType(@PathVariable Long id) {
    return new ResponseEntity<>(Collections.singletonMap("result", activitySearchService.getMostActivityType(id, null)), HttpStatus.OK);
  }

  @GetMapping("/mostUsedActivityTypeByMission/{id}")
  public ResponseEntity<Map<String, String>> getMostUsedActivityTypeByMission(@PathVariable Long id) {
    return new ResponseEntity<>(Collections.singletonMap("result", activitySearchService.getMostActivityTypeByMission(id)), HttpStatus.OK);
  }


  @GetMapping(value = "/companies/{companyId}")
  public ResponseEntity<List<ActivityDto>> getActivities(@PathVariable Long companyId) {
    ResponseEntity<List<ActivityDto>> responseEntity;
    responseEntity = new ResponseEntity<>(activitySearchService.getActivityRelatedToCompany(companyId), HttpStatus.OK);
    return responseEntity;
  }

  @GetMapping("/permission/{id}")
  public long getActivityPermissionLevel(@PathVariable Long id) {
    return activityAccessRightsService.getActivityPermissionLevel(id);
  }
}
