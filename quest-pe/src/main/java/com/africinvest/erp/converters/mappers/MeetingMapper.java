package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.company.Meeting;
import com.africinvest.erp.dto.company.MeetingDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, DocumentMapper.class, ParameterMapper.class, MeetingCategoryMapper.class, AfricinvestEntityMapper.class})
public interface MeetingMapper {

  @Mapping(target = "meetingDate", source = "meetingDate", qualifiedByName = "convertTimestampToDate")
  Meeting meetingDtoToMeeting(MeetingDto meetingDto);


  @Mapping(target = "meetingDate", source = "meetingDate", qualifiedByName = "convertDateToTimestamp")
  MeetingDto meetingToMeetingDto(Meeting meeting);

  List<MeetingDto> meetingListToMeetingDtoList(List<Meeting> meetings);

}
