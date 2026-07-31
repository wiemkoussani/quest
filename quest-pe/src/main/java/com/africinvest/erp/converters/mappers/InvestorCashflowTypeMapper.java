package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.InvestorCashflowType;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.enumerations.InvestorCashflowRecallableEnum;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class)

public interface InvestorCashflowTypeMapper {


  @Mapping(target = "defaultRecallableValue", source = "cashflowTypeDto", qualifiedByName = "getDefaultRecallableValueFromDto")
  InvestorCashflowType investorCashflowTypeDtoToInvestorCashflowType(
      InvestorCashflowTypeDto cashflowTypeDto);


  @Mapping(target = "defaultRecallableValue", source = "cashflowType", qualifiedByName = "getDefaultRecallableValueFromEntity")
  @Mapping(target = "label", source = "code")
  InvestorCashflowTypeDto investorCashflowTypeToInvestorCashflowTypeDto(
      InvestorCashflowType cashflowType);


  @Named("getDefaultRecallableValueFromDto")
  default InvestorCashflowRecallableEnum getDefaultRecallableValue(
      InvestorCashflowTypeDto investorCashflowTypeDto) {
    return investorCashflowTypeDto.isRecallable()
        ? investorCashflowTypeDto.getDefaultRecallableValue() : null;
  }

  @Named("getDefaultRecallableValueFromEntity")
  default InvestorCashflowRecallableEnum getDefaultRecallableValue(
      InvestorCashflowType investorCashflowType) {
    return investorCashflowType.isRecallable()
        ? investorCashflowType.getDefaultRecallableValue() : null;
  }

}
