package com.africinvest.erp.converters.mappers.mission;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.mission.MissionAdvance;
import com.africinvest.erp.dto.mission.MissionAdvanceDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {DocumentMapper.class})
public interface MissionAdvanceMapper {
  MissionAdvanceDto missionAdvanceToMissionAdvanceDto(MissionAdvance missionAdvance);

  MissionAdvance missionAdvanceDtoToMissionAdvance(MissionAdvanceDto missionAdvanceDto);
}
