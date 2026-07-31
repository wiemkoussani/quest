package com.africinvest.erp.controller.notices;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.BankAccountDto;
import com.africinvest.erp.dto.notice.NoticeDto;
import com.africinvest.erp.dto.notice.NoticeFilterDto;
import com.africinvest.erp.dto.notice.NoticeShortcutDto;
import com.africinvest.erp.dto.notice.NoticeValidationDto;
import com.africinvest.erp.service.notice.INoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/notices")
public class NoticesController {


  private final INoticeService noticeService;


  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<NoticeShortcutDto>> getNoticesPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody NoticeFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        noticeService.getNoticesPage(filter, pageRequest, specificationConfig, null),
        HttpStatus.OK);
  }

  @PostMapping(value = "/page/revision")
  public ResponseEntity<ResultListWrapper<NoticeShortcutDto>> getNoticesPageAtSpecificRevision(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "revisionId", required = false) Integer revisionId,
      @RequestBody NoticeFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig();
    return new ResponseEntity<>(
        noticeService.getNoticesPage(filter, pageRequest, specificationConfig, revisionId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/allNotices")
  public ResponseEntity<ResultListWrapper<NoticeDto>> getAllNotices(
      @RequestBody NoticeFilterDto filter) {
    return new ResponseEntity<>(noticeService.getAllNotices(filter),
        HttpStatus.OK);
  }


  @PostMapping()
  public ResponseEntity<Void> saveNotice(@RequestBody NoticeDto noticeDto) {
    noticeService.saveNotice(noticeDto);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

  @DeleteMapping(value = "/{noticeId}")
  public void deleteNotice(@PathVariable Long noticeId) {
    noticeService.deleteNotice(noticeId);
  }


  @PostMapping(value = "/validation")
  public ResponseEntity<Map<String, Boolean>> fundAndDueDateValidation(
      @RequestBody NoticeValidationDto validationDto) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("exist", noticeService.fundAndDueDateValidation(validationDto));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }


  @GetMapping(value = "/bank-account/{fundId}")
  public ResponseEntity<BankAccountDto> getBankAccountByFund(@PathVariable Long fundId) {
    return new ResponseEntity<>(noticeService.getBankAccountByFund(fundId),
        HttpStatus.OK);
  }


  @GetMapping(value = "/duplicate-records")
  public ResponseEntity<Void> removeDuplicateRecords() {
    noticeService.removeDuplicateRecords();
    return new ResponseEntity<>(HttpStatus.OK);
  }

}
