package com.africinvest.erp.converters.mappers.Cashflow;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.fund.CashflowFieldSingularValue;
import com.africinvest.erp.dto.cashflow.CashflowFieldSingularValueDto;
import com.africinvest.erp.dto.cashflow.CashflowFieldSingularValueModelDTO;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class ,uses =  {DocumentMapper.class})
public interface CashflowFieldSingularValueMapper {
    CashflowFieldSingularValueDto cashflowFieldSingularValueToCashflowFieldSingularValueDto(CashflowFieldSingularValue cashflowFieldSingularValue);
    CashflowFieldSingularValue cashflowFieldSingularValueDtoToCashflowFieldSingularValue(CashflowFieldSingularValueDto  cashflowFieldSingularValueDto);

    CashflowFieldSingularValueModelDTO cashflowFieldSingularValueToCashflowFieldSingularValueModelDTO(CashflowFieldSingularValue cashflowFieldSingularValue);
    CashflowFieldSingularValue cashflowFieldSingularValueModelDTOToCashflowFieldSingularValue(CashflowFieldSingularValueModelDTO  cashflowFieldSingularValueModelDTO);
}
