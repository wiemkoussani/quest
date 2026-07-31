package com.africinvest.erp.service.notice;

import com.africinvest.erp.dto.notice.DrawdownDto;
import com.africinvest.erp.dto.notice.NoticePDFAggregateStatDto;
import com.africinvest.erp.dto.notice.NoticePDFInfoDto;
import com.africinvest.erp.dto.notice.NoticeStatsDto;

public interface INoticesStatsService {

  public DrawdownDto getShareholdingStats(NoticeStatsDto statsDto);

  public DrawdownDto getCumulativeStats(NoticeStatsDto statsDto);

  public DrawdownDto getStats(NoticeStatsDto statsDto);


  public NoticePDFAggregateStatDto getPdfAggregateStats(NoticePDFInfoDto infoDto);

}
