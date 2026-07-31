package com.africinvest.erp.service.impl.notice;

import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.notice.NoticeFilterDto;
import com.africinvest.erp.repository.specification.NoticeSpecification;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@SuppressWarnings("unused")
@Service
@RequiredArgsConstructor
public class NoticeUtilsService {

  public NoticeSpecification getNoticeSpecification(NoticeFilterDto filter) {
    List<Long> funds = new ArrayList<>();
    for (FundNameDto fund : filter.getFunds()) {
      funds.add(fund.getId());
    }
    return new NoticeSpecification(funds, filter.getFromDate(), filter.getToDate());
  }

}
