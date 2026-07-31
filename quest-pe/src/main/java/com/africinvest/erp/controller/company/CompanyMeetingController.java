package com.africinvest.erp.controller.company;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.dto.company.MeetingDto;
import com.africinvest.erp.dto.parameter.MeetingCategoryDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Company.ICompanyMeetingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies/meetings")
public class CompanyMeetingController {

  private final SessionBean sessionBean;
  private final ICompanyMeetingService companyMeetingService;


  @GetMapping(value = "/{companyId}/{categoryId}")
  public ResponseEntity<List<MeetingDto>> getCompanyMeeting(@PathVariable Long companyId,
                                                            @PathVariable Long categoryId) {
    ResponseEntity<List<MeetingDto>> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          companyMeetingService.getMeetingsByEntityAndCategory(companyId, categoryId, null),
          HttpStatus.OK);
    } catch (CompanyNotFoundException | DealNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }

  @PostMapping(value = "/{companyId}")
  public ResponseEntity<MeetingDto> saveCompanyMeeting(@PathVariable Long companyId,
                                                       @RequestBody MeetingDto meeting) {
    ResponseEntity<MeetingDto> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          companyMeetingService.saveMeetingByEntity(companyId, meeting, sessionBean.getUser()),
          HttpStatus.OK);
    } catch (CompanyNotFoundException | DealNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }

  @GetMapping(value = "/categories")
  public ResponseEntity<List<MeetingCategoryDto>> getActiveMeetingCategories() {
    return new ResponseEntity<>(
        companyMeetingService.getCompanyActiveMeetingCategories(), HttpStatus.OK);
  }

  @GetMapping(value = "/deals/{dealId}/{categoryId}")
  public ResponseEntity<List<MeetingDto>> getCompanyMeetingByCategory(@PathVariable Long dealId,
                                                                      @PathVariable Long categoryId) {
    ResponseEntity<List<MeetingDto>> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          companyMeetingService.getMeetingsByEntityAndCategory(dealId, categoryId, null,
              true), HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }

  @GetMapping(value = "/deals/{dealId}/{categoryId}/revision/{revisionId}")
  public ResponseEntity<List<MeetingDto>> getCompanyMeetingByCategoryAtSpecificRevision(
      @PathVariable Long dealId,
      @PathVariable Long categoryId,
      @PathVariable Integer revisionId) {
    ResponseEntity<List<MeetingDto>> responseEntity = null;
    try {
      responseEntity = new ResponseEntity<>(
          companyMeetingService.getMeetingsByEntityAndCategory(dealId, categoryId, revisionId,
              true), HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }

  @PostMapping(value = "/deals/{dealId}")
  public ResponseEntity<MeetingDto> saveDealCompanyMeeting(@PathVariable Long dealId,
                                                           @RequestBody MeetingDto meeting) {
    ResponseEntity<MeetingDto> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          companyMeetingService.saveMeetingByEntity(dealId, meeting, sessionBean.getUser(), true),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }

  @GetMapping(value = "/deals/{dealId}")
  public ResponseEntity<List<MeetingDto>> getCompanyMeeting(@PathVariable Long dealId) {
    ResponseEntity<List<MeetingDto>> responseEntity;
    try {
      responseEntity = new ResponseEntity<>(
          companyMeetingService.getCompanyMeetings(dealId),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }

  @DeleteMapping(value = "/{meetingId}")
  public void deleteMeetings(@PathVariable Long meetingId) {
    companyMeetingService.deleteMeetings(meetingId);
  }

}
