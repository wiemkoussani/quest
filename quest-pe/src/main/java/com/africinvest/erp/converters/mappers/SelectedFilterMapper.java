package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.dashboard.ReportingFilter;
import com.africinvest.erp.dto.dashboard.SelectedFilterDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {FundMapper.class, CompanyMapper.class, LoanMapper.class,
    DealCompanyParametersMapper.class, WorkflowDefinitionMapper.class, GICSMapper.class, InvestorMapper.class,
    ParameterMapper.class, OperationMapper.class, LocationMapper.class})
public interface SelectedFilterMapper {

  @Mapping(target = "sectors", source = "gics")
  SelectedFilterDto reportingFilterToSelectedFilterDto(ReportingFilter reportingFilter);
}
