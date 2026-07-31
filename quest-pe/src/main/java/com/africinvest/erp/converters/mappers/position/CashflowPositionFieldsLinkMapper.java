package com.africinvest.erp.converters.mappers.position;

import com.africinvest.erp.converters.mappers.Cashflow.CashflowFieldsLiteMapper;
import com.africinvest.erp.converters.mappers.CashflowConfigurationParametersMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.positionFieldsConfig.CashflowPositionFieldsLink;
import com.africinvest.erp.dto.positionFieldsConfig.CashflowPositionFieldsLinkDto;
import com.africinvest.erp.dto.positionFieldsConfig.CashflowPositionFieldsLinkLiteDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, CashflowConfigurationParametersMapper.class,
    PositionFieldsMapper.class, CashflowFieldsLiteMapper.class})
public interface CashflowPositionFieldsLinkMapper {

  @Mapping(target = "cashflowField", source = "cashflowField", qualifiedByName = "cashflowFieldsToCashflowFieldsDtoWithoutParameters")
  CashflowPositionFieldsLinkDto cashflowPositionFieldsLinkTocashflowPositionFieldsLinkDto(
      CashflowPositionFieldsLink cashflowPositionFieldsLink);

  @Mapping(target = "cashflowField", source = "cashflowField", qualifiedByName = "cashflowFieldsDtoToCashflowFieldsWithoutParameters")
  CashflowPositionFieldsLink cashflowPositionFieldsLinkDtoTocashflowPositionFieldsLink(
      CashflowPositionFieldsLinkDto cashflowPositionFieldsLinkDto);

  @Mapping(target = "cashflowField", source = "cashflowField", qualifiedByName = "cashflowFieldsDtoToCashflowFieldsWithoutParameters")
  List<CashflowPositionFieldsLinkDto> cashflowPositionFieldsLinkListToCashflowPositionFieldsLinkDtosList(
      List<CashflowPositionFieldsLink> cashflowPositionFieldsLinkDto);

  CashflowPositionFieldsLink cashflowPositionFieldsLinkLiteDtoTocashflowPositionFieldsLink(
          CashflowPositionFieldsLinkLiteDto cashflowPositionFieldsLinkLiteDto);

  CashflowPositionFieldsLinkLiteDto cashflowPositionFieldsLinkToCashflowPositionFieldsLinkLiteDto(
          CashflowPositionFieldsLink cashflowPositionFieldsLinkLiteDto);
}


