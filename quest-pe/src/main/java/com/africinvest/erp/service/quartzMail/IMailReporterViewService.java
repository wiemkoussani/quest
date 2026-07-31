package com.africinvest.erp.service.quartzMail;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.quartzMail.MailHistoryDto;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;

public interface IMailReporterViewService {
  ResponseEntity<ResultListWrapper<MailHistoryDto>> getMailHistories(
      Long userId, PageRequest pageRequest, String userType);
}
