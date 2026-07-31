package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.FundDocumentMapper;
import com.africinvest.erp.converters.mappers.RoleBasedAccessConfigurationMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.grantManagement.GrantTask;
import com.africinvest.erp.dto.grantmanagement.GrantTaskDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, DocumentValidationMapper.class, AIUserMapper.class, DocumentMapper.class, FundDocumentMapper.class, RoleBasedAccessConfigurationMapper.class})
public interface GrantTaskMapper {

  GrantTask grantTaskDtoToGrantTask(GrantTaskDto grantTaskDto);

  GrantTaskDto grantTaskToGrantTaskDto(GrantTask grantTask);

  List<GrantTaskDto> grantTaskListToGrantTaskDtoList(List<GrantTask> grantTasks);
}
