package com.africinvest.erp.converters.mappers.Cashflow;

import com.africinvest.erp.converters.mappers.InvestementCashflowTypeMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.CashflowListFieldConfiguration;
import com.africinvest.erp.dto.cashflow.CashflowListFieldConfigurationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class,uses = {InvestementCashflowTypeMapper.class})
public interface CashflowListFieldConfigurationMapper {
    CashflowListFieldConfigurationDto cashflowListFieldConfigurationToCashflowListFieldConfigurationDto(CashflowListFieldConfiguration cashflowListFieldConfiguration);
    CashflowListFieldConfiguration cashflowListFieldConfigurationDtoToCashflowListFieldConfiguration(CashflowListFieldConfigurationDto  cashflowListFieldConfigurationDto);
}
