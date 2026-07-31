package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.fund.FundMeeting;
import com.africinvest.erp.dto.fund.FundMeetingDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {FundMapper.class, ParameterMapper.class,
    AfricinvestEntityMapper.class, DocumentMapper.class})

public interface FundMeetingMapper {


  FundMeetingDto fundMeetingToFundMeetingDto(FundMeeting fundMeeting);


  FundMeeting fundMeetingDtoToFundMeeting(FundMeetingDto fundMeetingDto);
}
