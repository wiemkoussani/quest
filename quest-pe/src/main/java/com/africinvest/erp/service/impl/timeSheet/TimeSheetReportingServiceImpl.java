package com.africinvest.erp.service.impl.timeSheet;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.timeSheet.MonthlyTimeSheet;
import com.africinvest.erp.domain.timeSheet.WorkCategory;
import com.africinvest.erp.domain.timeSheet.WorkLoad;
import com.africinvest.erp.dto.commons.PieChartData;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.timesheet.TimeSheetFilterParams;
import com.africinvest.erp.dto.timesheet.TimeSheetReportingFilter;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.timesheet.MonthlyTimeSheetRepository;
import com.africinvest.erp.repository.timesheet.TimeSheetSpecification;
import com.africinvest.erp.repository.timesheet.WorkCategoryRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.timeSheet.ITimeSheetReportingService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TimeSheetReportingServiceImpl implements ITimeSheetReportingService {

  private final WorkCategoryRepository workCategoryRepository;
  private final MonthlyTimeSheetRepository monthlyTimeSheetRepository;
  private final AIUserRepository userRepository;
  private final AIUserMapper aiUserMapper;
  private final ParameterRepository parameterRepository;
  private final ParameterMapper parameterMapper;


  @Override
  public List<PieChartData> getTotalActivityByPosition(TimeSheetReportingFilter filter) {
    List<WorkCategory> topLevelCategories = workCategoryRepository.findRoots();
    Specification<MonthlyTimeSheet> specification = Specification.where(
        new TimeSheetSpecification(filter));
    List<MonthlyTimeSheet> monthlyTimeSheetList = monthlyTimeSheetRepository.findAll(specification);
    Map<String, PieChartData> activityMothlyBreakDownMap = new HashMap<>();
    for (MonthlyTimeSheet monthlyTimeSheet : monthlyTimeSheetList) {
      for (WorkLoad workLoad : monthlyTimeSheet.getWorkLoadDistribution()) {
        if (topLevelCategories.contains(workLoad.getCategory())) {
          if (activityMothlyBreakDownMap.containsKey(workLoad.getCategory().getLabel())) {
            activityMothlyBreakDownMap.get(workLoad.getCategory().getLabel())
                .addVolume(workLoad.getVolume());
          } else {
            activityMothlyBreakDownMap.put(workLoad.getCategory().getLabel(),
                new PieChartData(workLoad.getCategory().getLabel(), workLoad.getVolume()));
          }
        }
      }
    }
    return new ArrayList<>(activityMothlyBreakDownMap.values());
  }

  @Override
  public List<PieChartData> getActivitiesByPosition(TimeSheetReportingFilter filter,
      Long workCategoryId) {
    Specification<MonthlyTimeSheet> specification = Specification.where(
        new TimeSheetSpecification(filter));
    Map<String, PieChartData> activityMothlyBreakDownMap = new HashMap<>();
    List<WorkCategory> subCategories = workCategoryRepository.findById(workCategoryId).orElse(null)
        .getSubCategories();
    List<MonthlyTimeSheet> monthlyTimeSheetList = monthlyTimeSheetRepository.findAll(specification);
    for (MonthlyTimeSheet monthlyTimeSheet : monthlyTimeSheetList) {
      for (WorkLoad workLoad : monthlyTimeSheet.getWorkLoadDistribution()) {
        if (subCategories.contains(workLoad.getCategory())) {
          if (activityMothlyBreakDownMap.containsKey(workLoad.getCategory().getLabel())) {
            activityMothlyBreakDownMap.get(workLoad.getCategory().getLabel())
                .addVolume(workLoad.getVolume());
          } else {
            activityMothlyBreakDownMap.put(workLoad.getCategory().getLabel(),
                new PieChartData(workLoad.getCategory().getLabel(), workLoad.getVolume()));
          }
        }
      }
    }
    return new ArrayList<>(activityMothlyBreakDownMap.values());
  }

  @Override
  public List<PieChartData> getOtherActivitiesByPosition(TimeSheetReportingFilter filter) {
    Specification<MonthlyTimeSheet> specification = Specification.where(
        new TimeSheetSpecification(filter));
    List<MonthlyTimeSheet> monthlyTimeSheetList = monthlyTimeSheetRepository.findAll(specification);
    PieChartData msrBreakDown = new PieChartData("MSR");
    PieChartData mscBreakDown = new PieChartData("Miscellaneous");
    PieChartData leaveBreakDown = new PieChartData("Leave");
    PieChartData trainingBreakDown = new PieChartData("Training");
    PieChartData kiaBreakDown = new PieChartData("KIA requirements");
    PieChartData adminBreakDown = new PieChartData("Admin. Tasks");
    PieChartData seminarBreakDown = new PieChartData("Seminar");
    for (MonthlyTimeSheet monthlyTimeSheet : monthlyTimeSheetList) {
      for (WorkLoad workLoad : monthlyTimeSheet.getWorkLoadDistribution()) {
        if (workLoad.getCategory().getLabel().equalsIgnoreCase("MSR")) {
          msrBreakDown.addVolume(workLoad.getVolume());
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("Miscellaneous")) {
          mscBreakDown.addVolume(workLoad.getVolume());
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("Leave")) {
          leaveBreakDown.addVolume(workLoad.getVolume());
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("Training")) {
          trainingBreakDown.addVolume(workLoad.getVolume());
        } else if (workLoad.getCategory().getLabel()
            .equalsIgnoreCase("KIA requirements / requests")) {
          kiaBreakDown.addVolume(workLoad.getVolume());
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("Admin.  Tasks")) {
          adminBreakDown.addVolume(workLoad.getVolume());
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("Seminar")) {
          seminarBreakDown.addVolume(workLoad.getVolume());
        }
      }
    }
    return new ArrayList<>(
        Arrays.asList(msrBreakDown, mscBreakDown, leaveBreakDown, trainingBreakDown,
            kiaBreakDown, adminBreakDown, seminarBreakDown));
  }

  @Override
  public List<PieChartData> getExistingPortfolioByPosition(TimeSheetReportingFilter filter) {
    PieChartData monitoringBreakDown = new PieChartData("Monitoring & particular issues");
    PieChartData meetingsBreakDown = new PieChartData("Meetings and Committees requirements");
    PieChartData exitBreakDown = new PieChartData("Exit");
    Specification<MonthlyTimeSheet> specification = Specification.where(
        new TimeSheetSpecification(filter));
    List<MonthlyTimeSheet> monthlyTimeSheetList = monthlyTimeSheetRepository.findAll(specification);
    for (MonthlyTimeSheet monthlyTimeSheet : monthlyTimeSheetList) {
      for (WorkLoad workLoad : monthlyTimeSheet.getWorkLoadDistribution()) {
        if (workLoad.getCategory().getLabel().equalsIgnoreCase("Monitoring & particular issues")) {
          monitoringBreakDown.addVolume(workLoad.getVolume());
        } else if (workLoad.getCategory().getLabel()
            .equalsIgnoreCase("Meetings and Committees requirements")) {
          meetingsBreakDown.addVolume(workLoad.getVolume());
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("Exit")) {
          exitBreakDown.addVolume(workLoad.getVolume());
        }
      }
    }
    return new ArrayList<>(Arrays.asList(monitoringBreakDown, meetingsBreakDown, exitBreakDown));
  }

  @Override
  public List<PieChartData> getOngoingByPosition(TimeSheetReportingFilter filter) {
    PieChartData dsmToDomBreakDown = new PieChartData("DSM  =>  DOM");
    PieChartData domToDamBreakDown = new PieChartData("DOM  =>  DAM");
    PieChartData damToClosingBreakDown = new PieChartData("DAM  =>  Closing");
    Specification<MonthlyTimeSheet> specification = Specification.where(
        new TimeSheetSpecification(filter));
    List<MonthlyTimeSheet> monthlyTimeSheetList = monthlyTimeSheetRepository.findAll(specification);
    for (MonthlyTimeSheet monthlyTimeSheet : monthlyTimeSheetList) {
      for (WorkLoad workLoad : monthlyTimeSheet.getWorkLoadDistribution()) {
        if (workLoad.getCategory().getLabel().equalsIgnoreCase("DSM  =>  DOM")) {
          dsmToDomBreakDown.addVolume(workLoad.getVolume());
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("DOM  =>  DAM")) {
          domToDamBreakDown.addVolume(workLoad.getVolume());
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("DAM  =>  Closing")) {
          damToClosingBreakDown.addVolume(workLoad.getVolume());
        }
      }
    }
    return new ArrayList<>(
        Arrays.asList(dsmToDomBreakDown, domToDamBreakDown, damToClosingBreakDown));

  }

  @Override
  public TimeSheetFilterParams getParams() {
    List<ParameterDto> positions = parameterMapper.parameterListToParameterDtoList(
        parameterRepository.findByTypeOrderBySortRankAsc(ParameterTypeEnum.USER_POSITION));
    List<AIUserDto> dealManagers = aiUserMapper.aiUserListToAIUserDtoList(
        userRepository.findByPosition("Deal Managers"));
    List<AIUserDto> associates = aiUserMapper.aiUserListToAIUserDtoList(
        userRepository.findByPosition("Associates"));
    List<AIUserDto> analysts = aiUserMapper.aiUserListToAIUserDtoList(
        userRepository.findByPosition("Analysts"));
    List<AIUserDto> admins = aiUserMapper.aiUserListToAIUserDtoList(
        userRepository.findBySuperAdminTrueAndDisabledFalse());
    return new TimeSheetFilterParams(positions, dealManagers, associates, analysts, admins);
  }
}
