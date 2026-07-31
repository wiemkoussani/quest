package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.grantManagement.GrantProcessStep;
import com.africinvest.erp.dto.grantmanagement.GrantProcessStepDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, AIUserMapper.class, GrantTaskMapper.class})
public interface GrantProcessStepMapper {

  GrantProcessStep grantProcessStepDtoToGrantProcessStep(GrantProcessStepDto grantProcessStepDto);

  GrantProcessStepDto grantProcessStepToGrantProcessStepDto(GrantProcessStep grantProcessStep);

  List<GrantProcessStepDto> grantProcessListStepToGrantProcessStepDtoList(List<GrantProcessStep> grantProcessStepList);
}
