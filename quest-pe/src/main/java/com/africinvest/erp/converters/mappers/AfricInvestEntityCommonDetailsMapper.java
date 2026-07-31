package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.dto.company.CompanyShortNameDto;
import com.africinvest.erp.dto.crm.AfricInvestEntityCommonDetailsDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface AfricInvestEntityCommonDetailsMapper {

  AfricInvestEntityCommonDetailsDto fundNameDtoToAfricInvestEntityCommonDetailsDto(FundNameDto fundNameDto);

  FundNameDto africInvestEntityCommonDetailsDtoToFundNameDto(AfricInvestEntityCommonDetailsDto africInvestEntityCommonDetailsDto);

  CompanyShortNameDto africInvestEntityCommonDetailsDtoToCompanyShortNameDto(AfricInvestEntityCommonDetailsDto africInvestEntityCommonDetailsDto);

  AfricInvestEntityCommonDetailsDto companyShortNameDtoToAfricInvestEntityCommonDetailsDto(CompanyShortNameDto companyShortNameDto);

}
