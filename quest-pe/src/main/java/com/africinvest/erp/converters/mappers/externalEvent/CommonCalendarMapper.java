package com.africinvest.erp.converters.mappers.externalEvent;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.dto.ExternalEvent.CommonCalendar;
import com.google.api.services.calendar.model.CalendarListEntry;
import com.microsoft.graph.models.Calendar;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class)
public interface CommonCalendarMapper {

  @Named("microsoftCalendarToCommonCalendar")
  CommonCalendar microsoftCalendarToCommonCalendar(Calendar microsoftCalendar);

  @IterableMapping(qualifiedByName = "microsoftCalendarToCommonCalendar")
  List<CommonCalendar> microsoftCalendarListToCommonCalendarList(List<Calendar> microsoftCalendarList);

  @Named("googleCalendarToCommonCalendar")
  @Mapping(target = "name", source = "summary")
  CommonCalendar googleCalendarToCommonCalendar(CalendarListEntry googleCalendar);

  @IterableMapping(qualifiedByName = "googleCalendarToCommonCalendar")
  List<CommonCalendar> googleCalendarListToCommonCalendarList(List<CalendarListEntry> googleCalendarList);
}
