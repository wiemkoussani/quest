package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.dto.grantmanagement.UnlockRequestHistoryDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, GrantProcessStepMapper.class})
public interface UnlockRequestHistoryMapper {

  @Mapping(target = "launchDate", source = "launchDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "validationOrRejectionDate", source = "validationOrRejectionDate", qualifiedByName = "convertTimestampToDate")
  UnlockRequestHistory unlockRequestHistoryDtotoUnlockRequestHistory(UnlockRequestHistoryDto unlockRequestHistoryDto);

  @Mapping(target = "launchDate", source = "launchDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "validationOrRejectionDate", source = "validationOrRejectionDate", qualifiedByName = "convertDateToTimestamp")
  UnlockRequestHistoryDto unlockRequestHistorytoUnlockRequestHistoryDto(UnlockRequestHistory unlockRequestHistory);


  List<UnlockRequestHistoryDto> unlockRequestHistoryListToUnlockRequestHistoryDtoList(List<UnlockRequestHistory> unlockRequestHistories);
}
