package com.africinvest.erp.controller.commons;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.AlertFilter;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.AlertDelegationDto;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.service.Company.IAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/alerts")
public class AlertController {

  private final IAlertService alertService;


  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<AlertDto>> getAlertsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "startDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "alertType", required = false, defaultValue = "all") String alertType,
      @RequestBody AlertFilter filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
            groupByField, searchTerm);
    return new ResponseEntity<>(
        alertService.getAlertsPage(filter, pageRequest, specificationConfig, alertType),
        HttpStatus.OK);
  }

  @PostMapping(value = "/filter")
  public ResponseEntity<ResultListWrapper<AlertDto>> getFilteredAlerts(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage,
      @RequestBody AlertFilter filter) {
    return new ResponseEntity<>(
        alertService.getFiltredAlert(filter, page, itemsPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/event/calendar")
  public ResponseEntity<List<EventCalendarDto>> getEventAlerts(
      @RequestParam(name = "startDate", required = true) String startDate,
      @RequestParam(name = "endDate", required = true) String endDate) {
    return new ResponseEntity<>(
        alertService.getEventsBetweenDates(new Date(Long.valueOf(startDate)),
            new Date(Long.valueOf(endDate))),
        HttpStatus.OK);
  }

  @PostMapping(value = "/event/calendar/relatedTo")
  public ResponseEntity<List<EventCalendarDto>> getEventAlertsByRelatedTo(
      @RequestParam(name = "startDate", required = true) String startDate,
      @RequestParam(name = "endDate", required = true) String endDate,
      @RequestBody List<AfricinvestEntityDto> relatedToList) {
    return new ResponseEntity<>(
        alertService.getEventsByRelatedToAndBetweenDates(new Date(Long.parseLong(startDate)),
            new Date(Long.parseLong(endDate)), relatedToList),
        HttpStatus.OK);
  }

  @GetMapping("/permission/{id}")
  public long getAlertPermissionLevel(@PathVariable Long id) {
    return alertService.getAlertPermissionLevel(id);
  }

  @PostMapping(value = "/delegate")
  public ResponseEntity<?> forwardAlert(@RequestBody AlertDelegationDto alertDelegationDto) {
    alertService.forwardAlert(alertDelegationDto);
    return new ResponseEntity<>(HttpStatus.OK);

  }

}
