package com.africinvest.erp.controller.notices;

import com.africinvest.erp.dto.notice.NoticeReportConfigurationDto;
import com.africinvest.erp.service.notice.INoticesConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/notices/report-configurations")
public class NoticesConfigurationController {

  private final INoticesConfigurationService noticeConfigurationService;


  @PostMapping(value = "/{fundId}")
  public ResponseEntity<NoticeReportConfigurationDto> saveNoticeReportConfiguration(
      @PathVariable Long fundId,
      @RequestBody NoticeReportConfigurationDto config) {
    return new ResponseEntity<>(
        noticeConfigurationService.saveNoticeReportConfiguration(config, fundId), HttpStatus.OK);
  }

  @GetMapping(value = "/{fundId}")
  public ResponseEntity<NoticeReportConfigurationDto> getNoticeReportConfiguration(
      @PathVariable Long fundId) {
    return new ResponseEntity<>(
        noticeConfigurationService.getNoticeReportConfiguration(fundId),
        HttpStatus.OK);
  }
}
