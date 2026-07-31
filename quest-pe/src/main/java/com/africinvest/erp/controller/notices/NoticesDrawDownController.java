package com.africinvest.erp.controller.notices;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.notice.*;
import com.africinvest.erp.service.notice.INoticesDrawDownService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/notices/drawdowns")
public class NoticesDrawDownController {


  private final INoticesDrawDownService noticeDrawDownService;


  @PostMapping(value = "/filter")
  public ResponseEntity<ResultListWrapper<DrawdownShortcutDto>> getAllNoticesDrawDown(
      @RequestBody NoticeFilterDto filter) {
    return new ResponseEntity<>(
        noticeDrawDownService.getFiltredNoticesDrawdowns(filter),
        HttpStatus.OK);
  }

  @DeleteMapping(value = "/subtype/{id}")
  public void deleteSubDrawDown(@PathVariable Long id) {
    noticeDrawDownService.deleteSubDrawdown(id);
  }

  @DeleteMapping(value = "/{id}")
  public void deleteDrawDown(@PathVariable Long id) {
    noticeDrawDownService.deleteDrawdown(id);
  }

  @PostMapping()
  public ResponseEntity<DrawdownDto> saveDrawDown(@RequestBody DrawdownDto drawdownDto) {
    return new ResponseEntity<>(noticeDrawDownService.saveDrawDown(drawdownDto),
        HttpStatus.CREATED);
  }

  @GetMapping(value = "/{noticeId}")
  public List<DrawdownDto> getDrawDownsByNoticeId(@PathVariable Long noticeId) {
    return noticeDrawDownService.getDrawDownsByNoticeId(noticeId);
  }


  @PostMapping(value = "/subtype/contribution")
  public ResponseEntity<List<NoticeInvestorDto>> calculateDrawDownSubTypesContributions(
      @RequestBody DrawdownSubTypeDistributionDto repartitionDto) {
    return new ResponseEntity<>(
        noticeDrawDownService.calculateDrawdownSubTypesContributions(repartitionDto), HttpStatus.CREATED);
  }


}
