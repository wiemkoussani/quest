package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import com.africinvest.erp.dto.parameter.InvestmentCashflowTypeModelDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)

public interface InvestementCashflowTypeMapper {

  @Mapping(target = "instrument", source = "instrumentCategory")
  InvestementCashflowType investementCashflowTypeDtoToInvestementCashflowType(
      InvestementCashflowTypeDto investementCashflowTypeDto);


  @Mapping(target = "label", source = "code")
  @Mapping(target = "instrumentCategory", source = "instrument")
  InvestementCashflowTypeDto investementCashflowTypeToInvestementCashflowTypeDto(
      InvestementCashflowType investementCashflowType);

  InvestementCashflowType investmetnCashflowTypeModelDTOToInvestementCashflowType(InvestmentCashflowTypeModelDTO investmentCashflowTypeModelDTO );
  InvestmentCashflowTypeModelDTO investmentCashflowTypeToInvestmentCashflowTypeModelDTO(InvestementCashflowType investmentCashflowType);
}
