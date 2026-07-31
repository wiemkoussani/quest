package com.africinvest.erp.converters.mappers.position;

import com.africinvest.erp.converters.mappers.InvestementCashflowTypeMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFieldsTransactionConfig;
import com.africinvest.erp.dto.positionFieldsConfig.PositionFieldsTransactionConfigDto;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, InvestementCashflowTypeMapper.class,
    CashflowPositionFieldsLinkMapper.class})
public interface PositionFieldsTransactionConfigMapper {

  PositionFieldsTransactionConfigDto positionFieldsTransactionConfigToPositionFieldsTransactionConfigDto(
      PositionFieldsTransactionConfig positionFieldsTransactionConfig);

  PositionFieldsTransactionConfig positionFieldsTransactionConfigDtoToPositionFieldsTransactionConfig(
      PositionFieldsTransactionConfigDto positionFieldsTransactionConfigDto);

  List<PositionFieldsTransactionConfigDto> positionFieldsTransactionConfigListToPositionFieldsTransactionConfigDtoList(
      List<PositionFieldsTransactionConfig> positionFieldsTransactionConfig);

  List<PositionFieldsTransactionConfig> positionFieldsTransactionConfigDtoListToPositionFieldsTransactionConfigList(
      List<PositionFieldsTransactionConfigDto> positionFieldsTransactionConfigDto);
}
