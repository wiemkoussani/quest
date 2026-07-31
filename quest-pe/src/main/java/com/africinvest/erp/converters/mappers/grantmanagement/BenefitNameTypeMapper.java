package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.BenefitNameType;
import com.africinvest.erp.dto.grantmanagement.BenefitNameTypeDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class)
public interface BenefitNameTypeMapper {

  BenefitNameTypeDto benefitNameTypeToBenefitNameTypeDto(BenefitNameType benefitNameType);

  BenefitNameType benefitNameTypeDtoToBenefitNameType(BenefitNameTypeDto benefitNameTypeDto);

  List<BenefitNameTypeDto> benefitNameTypeListToBenefitNameTypeDtoList(List<BenefitNameType> benefitNameTypes);

}
