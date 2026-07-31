package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.MeetingCategory;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.MeetingCategoryDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class})

public abstract class MeetingCategoryMapper {

  @Autowired
  protected ParameterRepository parameterRepository;
  @Autowired
  protected ParameterMapper parameterMapper;


  public abstract MeetingCategoryDto meetingCategoryToMeetingCategoryDto(MeetingCategory meetingCategory);


  @Mapping(target = "meetingTypes", source = "meetingCategoryDto", qualifiedByName = "getMeetingTypesFromMeetingCategoryDto")
  public abstract MeetingCategory meetingCategoryDtoToMeetingCategory(MeetingCategoryDto meetingCategoryDto);

  @Named("getMeetingTypesFromMeetingCategoryDto")
  public List<Parameter> getMeetingTypesFromMeetingCategoryDto(MeetingCategoryDto meetingCategoryDto) {
    if (meetingCategoryDto.getMeetingTypes() != null) {
      List<Parameter> parameters = new ArrayList<>();
      for (ParameterDto meetingType : meetingCategoryDto.getMeetingTypes()) {
        Parameter type = parameterMapper.parameterDtoToParameter(meetingType);
        type.setType(ParameterTypeEnum.MEETING_TYPE);
        parameters.add(parameterRepository.save(type));
      }
      return parameters;
    }
    return null;
  }
}
