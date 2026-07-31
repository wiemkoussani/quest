package com.africinvest.erp.controller.crm;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ActivityColumnFilter;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.service.Crm.IActivitySearchService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/activities-search")
public class ActivitySearchController {

  private final IActivitySearchService activitySearchService;


  @GetMapping(value = "/subjects")
  public ResponseEntity<List<String>> getActivitySubject() {
    return new ResponseEntity<>(
        activitySearchService.getActivitySubject(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/notes")
  public ResponseEntity<List<String>> getActivityNotes() {
    return new ResponseEntity<>(
        activitySearchService.getActivityNotes(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/types")
  public ResponseEntity<List<String>> getActivityTypes() {
    return new ResponseEntity<>(
        activitySearchService.getActivityTypes(),
        HttpStatus.OK);
  }

  // TODO Review this WS with Dorra
  @GetMapping()
  public ResponseEntity<ResultListWrapper<ActivityDto>> getActivityFiltered(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage) {
    ActivityColumnFilter filter = new ActivityColumnFilter();
    return new ResponseEntity<>(
        activitySearchService.getFilteredActivity(filter, page, itemsPerPage), HttpStatus.OK);
  }

}
