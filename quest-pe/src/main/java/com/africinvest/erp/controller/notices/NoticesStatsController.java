package com.africinvest.erp.controller.notices;

import com.africinvest.erp.dto.notice.DrawdownDto;
import com.africinvest.erp.dto.notice.NoticePDFAggregateStatDto;
import com.africinvest.erp.dto.notice.NoticePDFInfoDto;
import com.africinvest.erp.dto.notice.NoticeStatsDto;
import com.africinvest.erp.service.notice.INoticesStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/notices/stats")
public class NoticesStatsController {

  private final INoticesStatsService noticeStatsService;


  @PostMapping(value = "/shareholding")
  public ResponseEntity<DrawdownDto> getShareholdingStats(@RequestBody NoticeStatsDto statsDto) {
    return new ResponseEntity<>(noticeStatsService.getShareholdingStats(statsDto),
        HttpStatus.CREATED);
  }

  @PostMapping(value = "/cumulative")
  public ResponseEntity<DrawdownDto> getCumulativeStats(@RequestBody NoticeStatsDto statsDto) {
    return new ResponseEntity<>(noticeStatsService.getCumulativeStats(statsDto),
        HttpStatus.CREATED);
  }

  @PostMapping()
  public ResponseEntity<DrawdownDto> getStats(@RequestBody NoticeStatsDto statsDto) {
    return new ResponseEntity<>(noticeStatsService.getStats(statsDto), HttpStatus.CREATED);
  }

  @PostMapping(value = "/pdf/aggregate")
  public ResponseEntity<NoticePDFAggregateStatDto> getPdfAggregateStats(
      @RequestBody NoticePDFInfoDto infoDto) {
    return new ResponseEntity<>(
        noticeStatsService.getPdfAggregateStats(infoDto),
        HttpStatus.CREATED);
  }

}
