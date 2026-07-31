package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.TimeSheetMapperService;
import com.africinvest.erp.domain.timeSheet.*;
import com.africinvest.erp.dto.parameter.WorkCategoryDto;
import com.africinvest.erp.dto.timesheet.AnnualTimeSheetDto;
import com.africinvest.erp.dto.timesheet.DailyTimeSheetDto;
import com.africinvest.erp.dto.timesheet.MonthlyTimeSheetDto;
import com.africinvest.erp.dto.timesheet.WorkLoadDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class, TimeSheetMapperService.class})
public interface TimeSheetMapper {

  @Mapping(target = "subCategories", ignore = true)
  @Mapping(target = "parent", ignore = true)
  WorkCategoryDto workCategoryToWorkCategoryDto(WorkCategory workCategory);

  @Mapping(target = "subCategories", ignore = true)
  @Mapping(target = "parent", ignore = true)
  WorkCategory workCategoryDtoToWorkCategory(WorkCategoryDto workCategoryDto);

  List<DailyTimeSheetDto> dailyTimeSheetListToDailyTimeSheetDtoList(List<DailyTimeSheet> dailyTimeSheetList);

  @Mapping(target = "workLoadDistributionDto", source = "workLoadDistribution")
  @Mapping(target = "workLoadDistribution", ignore = true)
  DailyTimeSheetDto dailyTimeSheetToDailyTimeSheetDto(DailyTimeSheet dailyTimeSheet);

  List<WorkLoadDto> workLoadListToWorkLoadDtoList(List<WorkLoad> workLoadList);

  WorkLoadDto workLoadToWorkLoadDto(WorkLoad workLoad);

  List<WorkLoad> workLoadDtoListToWorkLoadList(List<WorkLoadDto> workLoadDtoList);

  WorkLoad workLoadDtoToWorkLoad(WorkLoadDto workLoadDto);

  List<DailyTimeSheet> dailyTimeSheetDtoListToDailyTimeSheetList(List<DailyTimeSheetDto> dailyTimeSheetDtoList);

  @Mapping(target = "collaborator", source = "collaborator", qualifiedByName = "getTimeSheetCollaborator")
  DailyTimeSheet dailyTimeSheetDtoToDailyTimeSheet(DailyTimeSheetDto dailyTimeSheetDto);

  @Mapping(target = "collaborator", source = "collaborator", qualifiedByName = "getTimeSheetCollaborator")
  MonthlyTimeSheet monthlyTimeSheetDtoToMonthlyTimeSheet(MonthlyTimeSheetDto monthlyTimeSheetDto);

  @Mapping(target = "workLoadDistributionDto", source = "workLoadDistribution")
  @Mapping(target = "workLoadDistribution", ignore = true)
  MonthlyTimeSheetDto monthlyTimeSheetToMonthlyTimeSheetDto(MonthlyTimeSheet monthlyTimeSheet);

  @Mapping(target = "collaborator", source = "collaborator", qualifiedByName = "getTimeSheetCollaborator")
  AnnualTimeSheet annualTimeSheetDtoToAnnualTimeSheet(AnnualTimeSheetDto annualTimeSheetDto);

  @Mapping(target = "workLoadDistributionDto", source = "workLoadDistribution")
  @Mapping(target = "workLoadDistribution", ignore = true)
  AnnualTimeSheetDto annualTimeSheetToAnnualTimeSheetDto(AnnualTimeSheet annualTimeSheet);
}
