package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.deal.OtherDealParameter;
import com.africinvest.erp.domain.parameter.OtherCompanyParameter;
import com.africinvest.erp.dto.parameter.OtherAeParameterDto;
import com.africinvest.erp.enumerations.ParameterSectionEnum;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class})
public interface OtherAEParameterMapper {

  @Mapping(target = "section", expression = "java(setCompanyProfile())")
  @Mapping(target = "creationDate", ignore = true)
  OtherCompanyParameter otherAeParameterDtoToOtherCompanyParameter(OtherAeParameterDto otherAeParameterDto);

  @Mapping(target = "section", expression = "java(setDealInfo())")
  @Mapping(target = "creationDate", ignore = true)
  OtherDealParameter otherAeParameterDtoToOtherDealParameter(OtherAeParameterDto otherAeParameterDto);

  @Mapping(target = "creationDate", ignore = true)
  OtherAeParameterDto otherDealParameterToOtherAeParameterDto(OtherDealParameter otherDealParameter);

  @Mapping(target = "creationDate", ignore = true)
  OtherAeParameterDto otherCompanyParameterToOtherAeParameterDto(OtherCompanyParameter otherCompanyParameter);

  default ParameterSectionEnum setCompanyProfile() {
    return ParameterSectionEnum.COMPANY_PROFILE;
  }

  default ParameterSectionEnum setDealInfo() {
    return ParameterSectionEnum.DEAL_INFO;
  }
}
