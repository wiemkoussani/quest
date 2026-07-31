package com.africinvest.erp.controller.externalCalendars;


import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.ExternalEvent.CommonCalendar;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.thirdParty.ExternalCalendarDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import com.africinvest.erp.service.IExternalCalendars.IExternalCalendarsService;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/external-calendars")
@CrossOrigin("*")
@RequiredArgsConstructor
public class ExternalCalendarsController {


  private final IExternalCalendarsService iExternalCalendarsService;


  @PostMapping()
  public Map<String, String> savePickedCalendar(@RequestBody CommonCalendar commonCalendar, @Param("provider") String provider) {
    Map<String, String> result = new HashMap<>();
    try {
      return iExternalCalendarsService.createPickedGoogleCalendarJsonFile(commonCalendar, provider);
    } catch (IOException e) {
      result.put("status", "error");
      return result;
    }
  }


  @GetMapping()
  public List<ExternalCalendarDto> getExternalCalendarsChoices() {
    return iExternalCalendarsService.getExternalCalendarsChoices();
  }


  @GetMapping("/configurations")
  public List<ThirdPartyConfigurationDto> getConfigurationsPerProvider(@Param("provider") String provider) {
    return iExternalCalendarsService.getConfigurationsPerProvider(provider);
  }

  @PostMapping("/configuration/calendars")
  public List<ExternalCalendarDto> getCalendarsPerConfiguration(
      @Param("provider") String provider,
      @RequestBody ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    return iExternalCalendarsService.getCalendarsPerConfiguration(thirdPartyConfigurationDto, provider);
  }

  @PostMapping("/save/picked/calendar")
  public ThirdPartyConfigurationDto savePickedCalendar(
      @RequestBody ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    return iExternalCalendarsService.savePickedCalendar(thirdPartyConfigurationDto);
  }

  @PostMapping(value = "/configurations-list/{provider}")
  public ResponseEntity<ResultListWrapper<ThirdPartyConfigurationDto>> getConfigurationsList(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @PathVariable(name = "provider") String provider) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        iExternalCalendarsService.getThirdPartyConfigurationsPage(provider, pageRequest, specificationConfig),
        HttpStatus.OK);
  }

  @PostMapping(value = "/picked-calendars-list/{provider}")
  public ResponseEntity<ResultListWrapper<ExternalCalendarDto>> getPickedCalendarsList(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @PathVariable(name = "provider") String provider) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        iExternalCalendarsService.getPickedCalendarsPage(provider, pageRequest, specificationConfig),
        HttpStatus.OK);
  }

  @GetMapping(value = "/configurations-list")
  public ResponseEntity<List<ThirdPartyConfigurationDto>> getConfigurationsOptionsList() {
    return new ResponseEntity<>(
        iExternalCalendarsService.getConfigurationsOptionsList(),
        HttpStatus.OK);
  }

  @GetMapping("/check/calendar/existence")
  public ResponseEntity<Boolean> checkCalendarNameExists(@RequestParam String name) {
    return new ResponseEntity<>(iExternalCalendarsService.checkCalendarNameExists(name), HttpStatus.OK);
  }

  @PostMapping("/update/picked/calendar")
  public ExternalCalendarDto updatePickedCalendar(
      @RequestBody ExternalCalendarDto externalCalendarDto) {
    return iExternalCalendarsService.updatePickedCalendar(externalCalendarDto);
  }

  @DeleteMapping("/delete/picked/calendar/{id}")
  public void deletePickedCalendar(
      @PathVariable Long id) {
    iExternalCalendarsService.deletePickedCalendar(id);
  }

  @DeleteMapping("/delete/account/{id}")
  public void deleteExternalAccount(
      @PathVariable Long id) {
    iExternalCalendarsService.deleteExternalAccount(id);
  }

  @PostMapping("/update/external/account")
  public ThirdPartyConfigurationDto updateExternalAccount(
      @RequestBody ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    return iExternalCalendarsService.updateExternalAccount(thirdPartyConfigurationDto);
  }
}
