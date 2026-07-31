package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.gitCommits.BuildInfo;
import com.africinvest.erp.dto.gitCommits.BuildInfoDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {GitCommitInfoMapper.class})

public interface BuildInfoMapper {


  BuildInfo buildInfoDtoToBuildInfo(BuildInfoDto buildInfoDto);


  BuildInfoDto buildInfoToBuildInfoDto(BuildInfo buildInfo);

}
