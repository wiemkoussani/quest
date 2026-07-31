package com.africinvest.erp.converters.mappers.Cashflow;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.CashflowFieldOption;
import com.africinvest.erp.dto.cashflow.CashflowFieldOptionDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface CashflowFieldOptionMapper {
    CashflowFieldOptionDto cashflowFieldOptionToCashflowFieldOptionDto(CashflowFieldOption cashflowFieldOption);
    CashflowFieldOption cashflowFieldOptionDtoToCashflowFieldOption(CashflowFieldOptionDto  cashflowFieldOptionDto);
}
