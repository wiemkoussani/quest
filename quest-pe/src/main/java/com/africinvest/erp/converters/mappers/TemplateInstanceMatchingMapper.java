package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.TemplateInstanceMatchingService;
import com.africinvest.erp.domain.deliverable.TemplateInstanceMatching;
import com.africinvest.erp.dto.deliverables.TemplateMatchingDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {TemplateMapper.class, TemplateInstanceMatchingService.class})
public interface TemplateInstanceMatchingMapper {

  @Mapping(target = "metricMatchingList", source = "metricMatchList")
  TemplateMatchingDto templateInstanceMatchingToTemplateMatchingDto(TemplateInstanceMatching templateInstanceMatching);

  List<TemplateMatchingDto> templateInstanceMatchingListToTemplateMatchingDtoList(List<TemplateInstanceMatching> templateInstanceMatchingList);

  @Mapping(target = "metricMatchList", source = "metricMatchingList")
  @Mapping(target = "firstTemplate", source = "firstTemplate", qualifiedByName = "templateInstanceDtoToTemplateInstance")
  @Mapping(target = "secondTemplate", source = "secondTemplate", qualifiedByName = "templateInstanceDtoToTemplateInstance")
  TemplateInstanceMatching templateMatchingDtoToTemplateInstanceMatching(TemplateMatchingDto templateMatchingDto);
}
