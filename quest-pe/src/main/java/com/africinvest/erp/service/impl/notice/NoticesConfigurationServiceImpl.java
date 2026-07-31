package com.africinvest.erp.service.impl.notice;

import com.africinvest.erp.converters.mappers.NoticeMapper;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.notice.NoticeReportConfiguration;
import com.africinvest.erp.dto.notice.NoticeReportConfigurationDto;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.notice.NoticeReportConfigurationRepository;
import com.africinvest.erp.service.notice.INoticesConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NoticesConfigurationServiceImpl implements INoticesConfigurationService {

  private final NoticeReportConfigurationRepository noticeReportConfigurationRepository;
  private final NoticeMapper noticeMapper;
  private final FundRepository fundRepository;


  @Override
  public NoticeReportConfigurationDto getNoticeReportConfiguration(Long fundId) {
    NoticeReportConfiguration config = noticeReportConfigurationRepository.findByFundId(fundId);
    NoticeReportConfigurationDto dto = null;
    if (config != null) {
      dto = noticeMapper.noticeReportConfigurationToNoticeReportConfigurationDto(config);
    }
    return dto;
  }

  @Override
  public NoticeReportConfigurationDto saveNoticeReportConfiguration(
      NoticeReportConfigurationDto config, Long fundId) {
    Fund fund = fundRepository.findById(fundId).orElse(null);
    NoticeReportConfiguration configuration = noticeMapper.noticeReportConfigurationDtoToNoticeReportConfiguration(
        config);
    configuration.setFund(fund);
    NoticeReportConfiguration savedConfig = noticeReportConfigurationRepository.save(configuration);
    return noticeMapper.noticeReportConfigurationToNoticeReportConfigurationDto(savedConfig);
  }
}
