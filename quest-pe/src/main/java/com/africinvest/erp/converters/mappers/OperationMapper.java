package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.dto.userManagement.OperationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface OperationMapper {

  Operation operationDtoToOperation(OperationDto operationDto);

  OperationDto operationToOperationDto(Operation operation);

}
