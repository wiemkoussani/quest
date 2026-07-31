package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.Cashflow.CashflowFieldOptionMapper;
import com.africinvest.erp.converters.mappers.Cashflow.CashflowFieldsLiteMapper;
import com.africinvest.erp.converters.mappers.Cashflow.CashflowListFieldConfigurationMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.position.CashflowPositionFieldsLinkMapper;
import com.africinvest.erp.converters.mappers.position.PositionFieldsMapper;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.CashflowParametersConfiguration;
import com.africinvest.erp.dto.cashflow.CashflowFieldModelDTO;
import com.africinvest.erp.dto.cashflow.CashflowFieldsDto;
import com.africinvest.erp.dto.cashflow.CashflowParametersConfigurationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mapper(config = GlobalMapperConfig.class, uses = {InvestementCashflowTypeMapper.class,
        CashflowFieldsLiteMapper.class , CashflowFieldOptionMapper.class ,InvestementCashflowTypeMapper.class
        , CashflowPositionFieldsLinkMapper.class, CashflowListFieldConfigurationMapper.class,
        PositionFieldsMapper.class})

public interface CashflowConfigurationParametersMapper {


  @Mapping(target = "associatedField", ignore = true)
  CashflowParametersConfigurationDto cashflowParametersConfigurationToCashflowParametersConfigurationDto(
      CashflowParametersConfiguration cashflowConfig);


  @Mapping(target = "transactionNatureByParameter", source = "transactionNatureParameters", qualifiedByName = "createTransactionNatureByParameter")
  CashflowFieldsDto cashflowFieldsToCashflowFieldsDto(CashflowFields cashflowFields);



    @Mapping(target = "transactionNatureParameters", ignore = true)
  CashflowFields cashflowFieldsDtoToCashflowFields(CashflowFieldsDto dto);

  @Named("cashflowFieldsToCashflowFieldsDtoWithoutParameters")
  @Mapping(target = "transactionNatureParameters", ignore = true)
  @Mapping(target = "transactionNatureByParameter", ignore = true)
  CashflowFieldsDto cashflowFieldsToCashflowFieldsDtoWithoutParameters(CashflowFields cashflowFields);

  @Named("cashflowFieldsDtoToCashflowFieldsWithoutParameters")
  @Mapping(target = "transactionNatureParameters", ignore = true)
  CashflowFields cashflowFieldsDtoToCashflowFieldsWithoutParameters(CashflowFieldsDto dto);

  @Mapping(target = "associatedField", ignore = true)
  CashflowParametersConfiguration cashflowParametersConfigurationDtoToCashflowParametersConfiguration(
      CashflowParametersConfigurationDto dto);


  @Named("createTransactionNatureByParameter")
  default Map<String, CashflowParametersConfigurationDto> createTransactionNatureByParameter(
      List<CashflowParametersConfiguration> transactionNatureParameters) {
    Map<String, CashflowParametersConfigurationDto> configMap = new HashMap<>();
    if (transactionNatureParameters.size() > 0) {
      for (CashflowParametersConfiguration cashflowParametersConfig : transactionNatureParameters) {
        configMap.put(
            cashflowParametersConfig.getTransactionNature().getId().toString(),
            cashflowParametersConfigurationToCashflowParametersConfigurationDto(
                cashflowParametersConfig));
      }
    }
    return configMap;
  }
  CashflowFieldModelDTO cashflowFieldsToCashflowFieldModelDTO(CashflowFields cashflowFields);

  CashflowFields cashflowFieldModelDTOToCashflowFields(CashflowFieldModelDTO  cashflowFieldModelDto);



}
