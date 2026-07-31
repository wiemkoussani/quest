package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.FundMeetingDto;

public interface IFundMeetingService {

  public FundMeetingDto saveFundMeeting(FundMeetingDto fundMeetingDto);

  // public List<ParameterDto> getFundMeetingParametres();
  public ResultListWrapper<FundMeetingDto> getFundMeetingPage(int page, int itemPerPage);

  public ResultListWrapper<FundMeetingDto> getFundMeetingByFundIdPage(int page, int itemPerPage,
      Long id, Integer revisionId);

  public void deleteFundMeeting(Long id);

  public FundMeetingDto getFundMeetingRevisionById(Long entityId, Integer revisionNumber);

}
