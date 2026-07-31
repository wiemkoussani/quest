package com.africinvest.erp.controller.fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.fundRaising.EventDto;
import com.africinvest.erp.service.Fund.IFundRaisingEventsService;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/fund-raisings/events")
public class FundRaisingEventsController {

  private final IFundRaisingEventsService fundRaisingEventsService;

  @RequestMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<EventDto>> getFundRaisingEventPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "displayEventParam", required = false, defaultValue = "all")
      String displayEventParam,
      @RequestParam(name = "fundId", required = false) Long fundId,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        fundRaisingEventsService.getFundRaisingEventPage(pageRequest, displayEventParam,
            fundId, specificationConfig),
        HttpStatus.OK);
  }

  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'addEvent')")
  public ResponseEntity<EventDto> saveEvent(@RequestBody EventDto eventDto) {
    ResponseEntity<EventDto> responseEntity = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    if (eventDto != null) {
      responseEntity = new ResponseEntity<>(fundRaisingEventsService.saveEvent(eventDto),
          HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<EventDto>> getEvents(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {

    return new ResponseEntity<>(
        fundRaisingEventsService.getEvents(page, itemPerPage), HttpStatus.CREATED);
  }

  @GetMapping(value = "/calendar")
  public ResponseEntity<List<EventCalendarDto>> getEventsBetweenDates(
      @RequestParam(name = "startDate", required = true) String startDate,
      @RequestParam(name = "endDate", required = true) String endDate) {

    return new ResponseEntity<>(
        fundRaisingEventsService.getEventsBetweenDates(
            new Date(Long.valueOf(startDate)), new Date(Long.valueOf(endDate))),
        HttpStatus.CREATED);
  }

  @DeleteMapping(value = "/{eventId}")
  public void deleteEvent(@PathVariable Long eventId) {
    fundRaisingEventsService.deleteEvent(eventId);
  }

}
