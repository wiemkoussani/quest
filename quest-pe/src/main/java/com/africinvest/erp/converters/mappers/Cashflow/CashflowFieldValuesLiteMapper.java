package com.africinvest.erp.converters.mappers.Cashflow;


import com.africinvest.erp.converters.mappers.CashflowConfigurationParametersMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.fund.CashflowFieldValues;
import com.africinvest.erp.dto.fund.CashflowFieldValuesLiteDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {CashflowConfigurationParametersMapper.class,
        CashflowFieldSingularValueMapper.class,CashflowFieldsLiteMapper.class,CashflowFieldOptionMapper.class})
public interface CashflowFieldValuesLiteMapper {

    CashflowFieldValuesLiteDto cashflowFieldValuesToCashflowFieldValuesLiteDto(CashflowFieldValues cashflowFieldValues);
    CashflowFieldValues cashflowFieldValuesLiteDtoToCashflowFieldValues(CashflowFieldValuesLiteDto  cashflowFieldValuesLiteDto);
}
