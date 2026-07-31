package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.dto.fund.SubFundDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class , uses ={FundMapper.class})
public interface SubFundMapper {
    SubFund subFundDtoToSubFund(SubFundDto dto);

    SubFundDto subFundToSubFundDto(SubFund en);
}
