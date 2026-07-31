package com.africinvest.erp.controller.quartzMail;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.quartzMail.MailHistoryDto;
import com.africinvest.erp.service.quartzMail.IMailReporterViewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("erp/mail-reporter")
@RequiredArgsConstructor
public class MailReporterController {

  private final IMailReporterViewService mailReporterViewService;

  @GetMapping
  public ResponseEntity<ResultListWrapper<MailHistoryDto>> getUserMailHistories(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam String mailReceiverType,
      @RequestParam Long mailReceiverId) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    return mailReporterViewService.getMailHistories(mailReceiverId, pageRequest, mailReceiverType);
  }
}
