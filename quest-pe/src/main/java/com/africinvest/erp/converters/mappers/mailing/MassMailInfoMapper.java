package com.africinvest.erp.converters.mappers.mailing;

import com.africinvest.erp.converters.mappers.BatchMailReporterMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.mailing.MassMailInfo;
import com.africinvest.erp.dto.mailing.MassMailInfoDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {BatchMailReporterMapper.class})
public interface MassMailInfoMapper {

  @Mapping(target = "jobId", source = "mailJobId")
  MassMailInfoDto massMailInfoToMassMailInfoDto(MassMailInfo massMailInfo);

  @Mapping(target = "mailJobId", source = "jobId")
  MassMailInfo massMailInfoDtoToMassMailInfo(MassMailInfoDto massMailInfoDto);
}
