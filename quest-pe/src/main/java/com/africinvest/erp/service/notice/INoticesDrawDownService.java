package com.africinvest.erp.service.notice;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.notice.*;

import java.util.List;

public interface INoticesDrawDownService {
  ResultListWrapper<DrawdownShortcutDto> getFiltredNoticesDrawdowns(NoticeFilterDto filter);

  void deleteSubDrawdown(Long id);

  void deleteDrawdown(Long id);

  public DrawdownDto saveDrawDown(DrawdownDto drawdownDto);

  List<DrawdownDto> getDrawDownsByNoticeId(Long noticeId);

  public List<NoticeInvestorDto> calculateDrawdownSubTypesContributions(
      DrawdownSubTypeDistributionDto repartitionDto);
}
