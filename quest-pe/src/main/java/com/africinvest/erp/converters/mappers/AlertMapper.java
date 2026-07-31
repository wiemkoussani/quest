package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.alert.AlertModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.commons.AlertAssignee;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.dto.commons.AlertAssigneeDto;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.format.DateTimeFormatter;
import java.util.Date;

@Mapper(config = GlobalMapperConfig.class, uses = {AfricinvestEntityMapper.class,
    CommonMapperService.class, DealMapper.class, ParameterMapper.class,
    DealOverviewMapper.class})

public abstract class AlertMapper {

  @Autowired
  protected AfricinvestEntityMapper africinvestEntityMapper;


  @Mapping(source = "alertAssignee", target = "name", qualifiedByName = "getAssigneeName")
  public abstract AlertAssigneeDto alertAssigneeToAlertAssigneeDto(AlertAssignee alertAssignee);


  public abstract AlertAssignee alertAssigneeDtoToAlertAssignee(AlertAssigneeDto dto);


  @Mapping(target = "endDate", source = "endDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "startDate", source = "startDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "company", ignore = true)
  @Mapping(target = "fund", ignore = true)
  @Mapping(target = "relatedTo", ignore = true)
  @Mapping(target = "assignees", ignore = true)
  public abstract AlertDto alertToAlertDto(Alert alert);

  @Named("getAssigneeName")
  protected String getAssigneeName(AlertAssignee alertAssignee) {
    if (alertAssignee.getAssignee() == null && alertAssignee.getName() == null) {
      return null;
    }
    AfricinvestEntityDto africinvestEntityDto = africinvestEntityMapper
        .africinvestEntityToAfricinvestEntityDto(alertAssignee.getAssignee());
    return (africinvestEntityDto != null && africinvestEntityDto.getName() != null)
        ? africinvestEntityDto.getName() : alertAssignee.getName();
  }

  @Named("copyAlertAssignee")
  @Mapping(target = "id", ignore = true)
  public abstract AlertAssignee copyAlertAssignee(AlertAssignee alertAssignee);

  @Named("dateToString")
  protected String dateToString(Date value) {
    if (value == null) return null;
    return new java.sql.Timestamp(value.getTime())
            .toLocalDateTime()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
  }

  @Mapping(target = "startDate", source = "startDate",qualifiedByName = "dateToString")
  @Mapping(target = "endDate", source = "endDate",qualifiedByName = "dateToString")
  @Mapping(target = "reminderBeforeInDays", source = "reminderBefore" )
  public abstract AlertModelDTO alertToAlertModelDto(Alert alert);
}
