package com.africinvest.erp.service.notice;

import com.africinvest.erp.dto.notice.NoticeReportConfigurationDto;

public interface INoticesConfigurationService {

  public NoticeReportConfigurationDto getNoticeReportConfiguration(Long fundId);

  public NoticeReportConfigurationDto saveNoticeReportConfiguration(
      NoticeReportConfigurationDto config, Long fundId);
}
