package com.africinvest.erp.converters.mappers.mission;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.mission.Mission;
import com.africinvest.erp.domain.mission.Work;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.mission.WorkDto;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.SimpleDateFormat;
import java.util.TimeZone;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {MissionMapper.class})
public interface WorkMapper {

  @Mapping(target = "missionDto", source = "mission")
  WorkDto workToWorkDto(Work work);

  @Mapping(target = "mission", source = "missionDto")
  Work workDtoToWork(WorkDto workDto);

  @Mapping(target = "start", source = "startDate")
  @Mapping(target = "end", source = "endDate")
  @Mapping(target = "title", source = "work", qualifiedByName = "setWorkEventTitle")
  EventCalendarDto workToEventCalendarDto(Work work);

  @Named("setWorkEventTitle")
  default String setWorkEventTitle(Work work) {
    Mission mission = work.getMission();
    SimpleDateFormat formatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    formatter.setTimeZone(TimeZone.getTimeZone("Africa/Tunis"));
    String label = work.getLabel() != null ? work.getLabel() : "";
    String description = work.getDescription() != null ? work.getDescription() : "";
    String endDateAsString = work.getStartDate() != null ? formatter.format(work.getStartDate()) : "";
    String startDateAsString = work.getEndDate() != null ? formatter.format(work.getEndDate()) : "";
    return (mission != null && mission.getLabel() != null) ? work.getMission().getLabel() + ":" + label + "_" + description + "_"
        + startDateAsString + "_" + endDateAsString : "";
  }
}
