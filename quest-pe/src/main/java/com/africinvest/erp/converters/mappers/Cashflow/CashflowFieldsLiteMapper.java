package com.africinvest.erp.converters.mappers.Cashflow;


import com.africinvest.erp.converters.mappers.CashflowConfigurationParametersMapper;
import com.africinvest.erp.converters.mappers.InvestementCashflowTypeMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.position.PositionFieldsMapper;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.dto.cashflow.CashflowFieldsLiteDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class ,uses = {CashflowFieldOptionMapper.class,
        InvestementCashflowTypeMapper.class, CashflowListFieldConfigurationMapper.class,
        PositionFieldsMapper.class})
public interface CashflowFieldsLiteMapper {
    CashflowFieldsLiteDto cashflowFieldsToCashflowFieldsLiteDto(CashflowFields cashflowFields);
    CashflowFields cashflowFieldsLiteDtoToCashflowFields(CashflowFieldsLiteDto  cashflowFieldsDto);
}
