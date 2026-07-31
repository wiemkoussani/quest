package com.africinvest.erp.converters.mappers.Cashflow;


import com.africinvest.erp.converters.mappers.CashflowConfigurationParametersMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.fund.CashflowFieldValues;
import com.africinvest.erp.dto.cashflow.CashflowFieldValueModelDTO;
import com.africinvest.erp.dto.cashflow.CashflowFieldValuesDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",config = GlobalMapperConfig.class, uses = {CashflowConfigurationParametersMapper.class,
        CashflowFieldSingularValueMapper.class, CashflowFieldsLiteMapper.class})
public interface CashflowFieldValuesMapper {

    CashflowFieldValuesDto cashflowFieldValuesToCashflowFieldValuesDto(CashflowFieldValues cashflowFieldValues);
    CashflowFieldValues cashflowFieldValuesDtoToCashflowFieldValues(CashflowFieldValuesDto  cashflowFieldValuesDto);

    @Mapping(target = "cashflowField", source = "cashflowField")
    @Mapping(target = "values", source = "values")
    CashflowFieldValueModelDTO cashflowFieldValuesToCashflowFieldValueModelDTO(CashflowFieldValues cashflowFieldValues);

    @Mapping(target = "cashflowField", source = "cashflowField")
    @Mapping(target = "values", source = "values")
    CashflowFieldValues cashflowFieldValueModelDTOToCashflowFieldValues(CashflowFieldValueModelDTO  cashflowFieldValueModelDTO);
}
