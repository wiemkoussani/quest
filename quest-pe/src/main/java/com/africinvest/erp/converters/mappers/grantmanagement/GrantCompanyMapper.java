package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.dto.grantmanagement.GrantCompanyDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, ParameterMapper.class})
public interface GrantCompanyMapper {

  GrantCompanyDto companyToGrantCompanyDto(Company company);

  Company grantCompanyDtoToCompany(GrantCompanyDto companyDto);

  List<GrantCompanyDto> companyListToGrantCompanyDtoList(List<GrantCompanyDto> companyDtoList);
}
