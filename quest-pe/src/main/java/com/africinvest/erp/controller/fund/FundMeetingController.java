package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.FundMeetingDto;
import com.africinvest.erp.service.Fund.IFundMeetingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("erp/fund-meetings")
public class FundMeetingController {

  private final IFundMeetingService fundMeetingService;


  @PostMapping()
  public ResponseEntity<FundMeetingDto> saveFundMeeting(
      @RequestBody FundMeetingDto fundMeetingDto) {
    ResponseEntity<FundMeetingDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (fundMeetingDto != null) {
      responseEntity = new ResponseEntity<>(
          fundMeetingService.saveFundMeeting(fundMeetingDto),
          HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<FundMeetingDto>> getFundMeetingPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {

    return new ResponseEntity<>(
        fundMeetingService.getFundMeetingPage(page, itemPerPage), HttpStatus.OK);

  }

  @GetMapping(value = "/funds/{fundId}")
  public ResponseEntity<ResultListWrapper<FundMeetingDto>> getFundMeetingByFundIdPage(
      @PathVariable Long fundId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        fundMeetingService.getFundMeetingByFundIdPage(page, itemPerPage, fundId, null),
        HttpStatus.OK);

  }

  @GetMapping(value = "/funds/{fundid}/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<FundMeetingDto>> getFundMeetingByFundIdPageAtSpecificRevision(
      @PathVariable Long fundid, @PathVariable Integer revisionId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        fundMeetingService.getFundMeetingByFundIdPage(page, itemPerPage, fundid, revisionId),
        HttpStatus.OK);

  }

  @DeleteMapping(value = "/{fundMeetingId}")
  public void deleteFundMeeting(@PathVariable Long fundMeetingId) {
    this.fundMeetingService.deleteFundMeeting(fundMeetingId);
  }

}
