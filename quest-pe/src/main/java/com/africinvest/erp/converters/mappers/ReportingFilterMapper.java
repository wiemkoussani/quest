package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.ReportingFilterMapperService;
import com.africinvest.erp.domain.dashboard.ReportingFilter;
import com.africinvest.erp.dto.reporting.ReportingFilterDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {FundMapper.class, CompanyMapper.class, LocationMapper.class, ReportingFilterMapperService.class})
public interface ReportingFilterMapper {

  @Mapping(target = "funds", source = "funds", qualifiedByName = "getFundsByIds")
  @Mapping(target = "companies", source = "companies", qualifiedByName = "getCompaniesByIds")
  @Mapping(target = "locations", source = "locations", qualifiedByName = "getLocationsByIds")
  @Mapping(target = "gics", source = "sectors", qualifiedByName = "getGicsByIds")
  @Mapping(target = "operationTypes", source = "operationTypes", qualifiedByName = "getOperationsByIds")
  @Mapping(target = "officeInCharge", source = "officeInCharge", qualifiedByName = "getOfficesByIds")
  @Mapping(target = "status", source = "status", qualifiedByName = "getStatusByLabels")
  @Mapping(target = "investementRanges", source = "investementRanges", qualifiedByName = "getParametersByValues")
  @Mapping(target = "exitTypes", source = "exitTypes", qualifiedByName = "getParametersByValues")
  @Mapping(target = "EAndsCategories", source = "EAndsCategories", qualifiedByName = "getParametersByValues")
  @Mapping(target = "investors", source = "investors", qualifiedByName = "getInvestorsByIds")
  ReportingFilter reportingFilterDtoToReportingFilter(ReportingFilterDto reportingFilterDto);

  @Mapping(target = "funds", source = "funds", qualifiedByName = "getFundsIdList")
  @Mapping(target = "companies", source = "companies", qualifiedByName = "getCompaniesIdList")
  @Mapping(target = "locations", source = "locations", qualifiedByName = "getLocationsIdList")
  @Mapping(target = "sectors", source = "gics", qualifiedByName = "getGicsIdList")
  @Mapping(target = "operationTypes", source = "operationTypes", qualifiedByName = "getOperationsIdList")
  @Mapping(target = "officeInCharge", source = "officeInCharge", qualifiedByName = "getOfficesIdList")
  @Mapping(target = "status", source = "status", qualifiedByName = "getStatusLabelsList")
  @Mapping(target = "investementRanges", source = "investementRanges", qualifiedByName = "getParametersValueList")
  @Mapping(target = "exitTypes", source = "exitTypes", qualifiedByName = "getParametersValueList")
  @Mapping(target = "EAndsCategories", source = "EAndsCategories", qualifiedByName = "getParametersValueList")
  @Mapping(target = "investors", source = "investors", qualifiedByName = "getInvestorsIdList")
  ReportingFilterDto reportingFilterToReportingFilterDto(ReportingFilter reportingFilter);
}
