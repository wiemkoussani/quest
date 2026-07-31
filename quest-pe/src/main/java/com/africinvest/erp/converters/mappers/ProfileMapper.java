package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.deliverable.CompanyProfileMetricConfig;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.domain.userManagement.UserProfile;
import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.company.CompanyProfileMetricConfigDto;
import com.africinvest.erp.dto.userManagement.UserProfileDto;
import org.jsoup.Jsoup;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {LocationMapper.class, ParameterMapper.class, WorkflowDefinitionMapper.class, TemplateMapper.class,
    FundMapper.class, GICSMapper.class, DealCompanyParametersMapper.class})
public interface ProfileMapper {

  @Mapping(target = "sector", source = "companySector")
  @Mapping(target = "groupIndustry", source = "companyGroupIndustry")
  @Mapping(target = "industry", source = "companyIndustry")
  @Mapping(target = "subIndustry", source = "companySubIndustry")
  CompanyProfileDto companyProfileToCompanyProfileDto(CompanyProfile companyProfile);

  @Mapping(target = "companySector", source = "sector")
  @Mapping(target = "companyGroupIndustry", source = "groupIndustry")
  @Mapping(target = "companyIndustry", source = "industry")
  @Mapping(target = "companySubIndustry", source = "subIndustry")
  CompanyProfile companyProfileDtoToCompanyProfile(CompanyProfileDto companyProfileDto);

  UserProfileDto userProfileToUserProfileDto(UserProfile userProfile);

  @Mapping(target = "description", source = "description", qualifiedByName = "parseDescription")
  UserProfile userProfileDtoToUserProfile(UserProfileDto userProfileDto);

  @Named("parseDescription")
  default String parseDescription(String description) {
    return Jsoup.parse(description).text();
  }

  List<UserProfile> userProfileDtoListToUserProfileList(List<UserProfileDto> userProfileDtoList);

  List<CompanyProfile> companyProfileDtoListToCompanyProfileList(List<CompanyProfileDto> companyProfileDtoList);

  List<UserProfileDto> userProfileListToUserProfileDtoList(List<UserProfile> userProfileList);

  List<CompanyProfileDto> companyProfileListToCompanyProfileDtoList(List<CompanyProfile> companyProfileList);

  CompanyProfileMetricConfig companyProfileMetricConfigDtoToCompanyProfileMetricConfig(CompanyProfileMetricConfigDto companyProfileMetricConfigDto);

  CompanyProfileMetricConfigDto companyProfileMetricConfigToCompanyProfileMetricConfigDto(CompanyProfileMetricConfig companyProfileMetricConfig);
}
