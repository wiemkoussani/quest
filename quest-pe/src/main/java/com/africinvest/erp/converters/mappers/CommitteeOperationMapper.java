package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.committee.CommitteeOperation;
import com.africinvest.erp.dto.committee.CommitteeOperationDto;
import com.africinvest.erp.dto.userManagement.OperationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, componentModel = "spring",
    uses = {ParameterMapper.class})
public interface CommitteeOperationMapper {

  CommitteeOperationDto committeeOperationToCommitteeOperationDto(
      CommitteeOperation committeeOperation);

  CommitteeOperation committeeOperationDtoToCommitteeOperation(
      CommitteeOperationDto committeeOperationDto);

  OperationDto committeeOperationDtoToOperationDto(CommitteeOperationDto committeeOperationDto);

  OperationDto committeeOperationToOperationDto(
      CommitteeOperation committeeOperation);

}
