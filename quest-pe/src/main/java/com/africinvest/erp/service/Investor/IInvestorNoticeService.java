package com.africinvest.erp.service.Investor;

import com.africinvest.erp.dto.notice.NoticeInvestorDto;
import com.africinvest.erp.dto.notice.NoticePDFInfoDto;
import java.util.List;

public interface IInvestorNoticeService {

  public List<NoticeInvestorDto> getNoticeInvestorsByFundId(NoticePDFInfoDto infoDto, Long fundId);

  public List<NoticeInvestorDto> getInvestorsByFundId(Long fundId);
}
