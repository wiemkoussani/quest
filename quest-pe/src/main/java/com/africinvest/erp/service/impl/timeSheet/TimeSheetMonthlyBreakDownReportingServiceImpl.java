package com.africinvest.erp.service.impl.timeSheet;

import com.africinvest.erp.domain.timeSheet.MonthlyTimeSheet;
import com.africinvest.erp.domain.timeSheet.WorkCategory;
import com.africinvest.erp.domain.timeSheet.WorkLoad;
import com.africinvest.erp.dto.timesheet.ActivityMonthlyBreakDown;
import com.africinvest.erp.dto.timesheet.MonthlyWorkLoad;
import com.africinvest.erp.dto.timesheet.TimeSheetReportingFilter;
import com.africinvest.erp.repository.timesheet.MonthlyTimeSheetRepository;
import com.africinvest.erp.repository.timesheet.TimeSheetSpecification;
import com.africinvest.erp.repository.timesheet.WorkCategoryRepository;
import com.africinvest.erp.service.timeSheet.ITimeSheetMonthlyBreakDownReportingService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TimeSheetMonthlyBreakDownReportingServiceImpl implements
    ITimeSheetMonthlyBreakDownReportingService {

  private final WorkCategoryRepository workCategoryRepository;
  private final MonthlyTimeSheetRepository monthlyTimeSheetRepository;

  @Override
  public List<ActivityMonthlyBreakDown> getTotalActivityMonthlyBreakDown(
      TimeSheetReportingFilter filter) {
    List<WorkCategory> topLevelCategories = workCategoryRepository.findRoots();
    Specification<MonthlyTimeSheet> specification = Specification.where(
        new TimeSheetSpecification(filter));
    List<MonthlyTimeSheet> monthlyTimeSheetList = monthlyTimeSheetRepository.findAll(specification);
    Map<String, ActivityMonthlyBreakDown> activityMothlyBreakDownMap = new HashMap<>();
    for (MonthlyTimeSheet monthlyTimeSheet : monthlyTimeSheetList) {
      for (WorkLoad workLoad : monthlyTimeSheet.getWorkLoadDistribution()) {
        if (topLevelCategories.contains(workLoad.getCategory())) {
          if (activityMothlyBreakDownMap.containsKey(workLoad.getCategory().getLabel())) {
            addActivityMonthlyBreakDown(
                activityMothlyBreakDownMap.get(workLoad.getCategory().getLabel()),
                new MonthlyWorkLoad(monthlyTimeSheet.getMonth(), workLoad.getVolume(),
                    monthlyTimeSheet.getYear()));
          } else {
            List<MonthlyWorkLoad> value = new ArrayList<>();
            value.add(new MonthlyWorkLoad(monthlyTimeSheet.getMonth(), workLoad.getVolume(),
                monthlyTimeSheet.getYear()));
            activityMothlyBreakDownMap.put(workLoad.getCategory().getLabel(),
                new ActivityMonthlyBreakDown(workLoad.getCategory().getLabel(), value));
          }
        }
      }
    }
    return new ArrayList<>(activityMothlyBreakDownMap.values());
  }


  @Override
  public List<ActivityMonthlyBreakDown> getOtherActivitiesMonthlyBreakDown(
      TimeSheetReportingFilter filter) {
    Specification<MonthlyTimeSheet> specification = Specification.where(
        new TimeSheetSpecification(filter));
    List<MonthlyTimeSheet> monthlyTimeSheetList = monthlyTimeSheetRepository.findAll(specification);
    ActivityMonthlyBreakDown msrBreakDown = new ActivityMonthlyBreakDown("MSR");
    ActivityMonthlyBreakDown mscBreakDown = new ActivityMonthlyBreakDown("Miscellaneous");
    ActivityMonthlyBreakDown leaveBreakDown = new ActivityMonthlyBreakDown("Leave");
    ActivityMonthlyBreakDown trainingBreakDown = new ActivityMonthlyBreakDown("Training");
    ActivityMonthlyBreakDown kiaBreakDown = new ActivityMonthlyBreakDown("KIA requirements");
    ActivityMonthlyBreakDown adminBreakDown = new ActivityMonthlyBreakDown("Admin. Tasks");
    ActivityMonthlyBreakDown seminarBreakDown = new ActivityMonthlyBreakDown("Seminar");
    for (MonthlyTimeSheet monthlyTimeSheet : monthlyTimeSheetList) {
      for (WorkLoad workLoad : monthlyTimeSheet.getWorkLoadDistribution()) {
        MonthlyWorkLoad monthlyWorkLoad = new MonthlyWorkLoad(monthlyTimeSheet.getMonth(),
            workLoad.getVolume(),
            monthlyTimeSheet.getYear());
        if (workLoad.getCategory().getLabel().equalsIgnoreCase("MSR")) {
          addActivityMonthlyBreakDown(msrBreakDown, monthlyWorkLoad);
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("Miscellaneous")) {
          addActivityMonthlyBreakDown(mscBreakDown, monthlyWorkLoad);
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("Leave")) {
          addActivityMonthlyBreakDown(leaveBreakDown, monthlyWorkLoad);
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("Training")) {
          addActivityMonthlyBreakDown(trainingBreakDown, monthlyWorkLoad);
        } else if (workLoad.getCategory().getLabel()
            .equalsIgnoreCase("KIA requirements / requests")) {
          addActivityMonthlyBreakDown(kiaBreakDown, monthlyWorkLoad);
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("Admin.  Tasks")) {
          addActivityMonthlyBreakDown(adminBreakDown, monthlyWorkLoad);
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("Seminar")) {
          addActivityMonthlyBreakDown(seminarBreakDown, monthlyWorkLoad);
        }
      }

    }
    return new ArrayList<>(
        Arrays.asList(msrBreakDown, mscBreakDown, leaveBreakDown, trainingBreakDown,
            kiaBreakDown, adminBreakDown, seminarBreakDown));
  }

  @Override
  public List<ActivityMonthlyBreakDown> getExistingPortfolioMonthlyBreakDown(
      TimeSheetReportingFilter filter) {
    ActivityMonthlyBreakDown monitoringBreakDown = new ActivityMonthlyBreakDown(
        "Monitoring & particular issues");
    ActivityMonthlyBreakDown meetingsBreakDown = new ActivityMonthlyBreakDown(
        "Meetings and Committees requirements");
    ActivityMonthlyBreakDown exitBreakDown = new ActivityMonthlyBreakDown("Exit");
    Specification<MonthlyTimeSheet> specification = Specification.where(
        new TimeSheetSpecification(filter));
    List<MonthlyTimeSheet> monthlyTimeSheetList = monthlyTimeSheetRepository.findAll(specification);
    for (MonthlyTimeSheet monthlyTimeSheet : monthlyTimeSheetList) {
      for (WorkLoad workLoad : monthlyTimeSheet.getWorkLoadDistribution()) {
        MonthlyWorkLoad monthlyWorkLoad = new MonthlyWorkLoad(monthlyTimeSheet.getMonth(),
            workLoad.getVolume(),
            monthlyTimeSheet.getYear());
        if (workLoad.getCategory().getLabel().equalsIgnoreCase("Monitoring & particular issues")) {
          addActivityMonthlyBreakDown(monitoringBreakDown, monthlyWorkLoad);
        } else if (workLoad.getCategory().getLabel()
            .equalsIgnoreCase("Meetings and Committees requirements")) {
          addActivityMonthlyBreakDown(meetingsBreakDown, monthlyWorkLoad);
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("Exit")) {
          addActivityMonthlyBreakDown(exitBreakDown, monthlyWorkLoad);
        }
      }
    }
    return new ArrayList<>(Arrays.asList(monitoringBreakDown, meetingsBreakDown, exitBreakDown));
  }

  @Override
  public List<ActivityMonthlyBreakDown> getOngoingOpportunityMonthlyBreakDown(
      TimeSheetReportingFilter filter) {
    ActivityMonthlyBreakDown dsmToDomBreakDown = new ActivityMonthlyBreakDown("DSM  =>  DOM");
    ActivityMonthlyBreakDown domToDamBreakDown = new ActivityMonthlyBreakDown("DOM  =>  DAM");
    ActivityMonthlyBreakDown damToClosingBreakDown = new ActivityMonthlyBreakDown(
        "DAM  =>  Closing");
    Specification<MonthlyTimeSheet> specification = Specification.where(
        new TimeSheetSpecification(filter));
    List<MonthlyTimeSheet> monthlyTimeSheetList = monthlyTimeSheetRepository.findAll(specification);
    for (MonthlyTimeSheet monthlyTimeSheet : monthlyTimeSheetList) {
      for (WorkLoad workLoad : monthlyTimeSheet.getWorkLoadDistribution()) {
        MonthlyWorkLoad monthlyWorkLoad = new MonthlyWorkLoad(monthlyTimeSheet.getMonth(),
            workLoad.getVolume(),
            monthlyTimeSheet.getYear());
        if (workLoad.getCategory().getLabel().equalsIgnoreCase("DSM  =>  DOM")) {
          addActivityMonthlyBreakDown(dsmToDomBreakDown, monthlyWorkLoad);
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("DOM  =>  DAM")) {
          addActivityMonthlyBreakDown(domToDamBreakDown, monthlyWorkLoad);
        } else if (workLoad.getCategory().getLabel().equalsIgnoreCase("DAM  =>  Closing")) {
          addActivityMonthlyBreakDown(damToClosingBreakDown, monthlyWorkLoad);
        }
      }
    }
    return new ArrayList<>(
        Arrays.asList(dsmToDomBreakDown, domToDamBreakDown, damToClosingBreakDown));
  }

  @Override
  public List<ActivityMonthlyBreakDown> getActivitiesMonthlyBreakDownByCategory(
      TimeSheetReportingFilter filter,
      Long workCategoryId) {
    Specification<MonthlyTimeSheet> specification = Specification.where(
        new TimeSheetSpecification(filter));
    Map<String, ActivityMonthlyBreakDown> activityMothlyBreakDownMap = new HashMap<>();
    List<WorkCategory> subCategories = workCategoryRepository.findById(workCategoryId).orElse(null)
        .getSubCategories();

    List<MonthlyTimeSheet> monthlyTimeSheetList = monthlyTimeSheetRepository.findAll(specification);
    for (MonthlyTimeSheet monthlyTimeSheet : monthlyTimeSheetList) {
      for (WorkLoad workLoad : monthlyTimeSheet.getWorkLoadDistribution()) {
        if (subCategories.contains(workLoad.getCategory())) {
          if (activityMothlyBreakDownMap.containsKey(workLoad.getCategory().getLabel())) {
            addActivityMonthlyBreakDown(
                activityMothlyBreakDownMap.get(workLoad.getCategory().getLabel()),
                new MonthlyWorkLoad(monthlyTimeSheet.getMonth(), workLoad.getVolume(),
                    monthlyTimeSheet.getYear()));
          } else {
            List<MonthlyWorkLoad> value = new ArrayList<>();
            value.add(new MonthlyWorkLoad(monthlyTimeSheet.getMonth(), workLoad.getVolume(),
                monthlyTimeSheet.getYear()));
            activityMothlyBreakDownMap.put(workLoad.getCategory().getLabel(),
                new ActivityMonthlyBreakDown(workLoad.getCategory().getLabel(), value));
          }
        }
      }
    }
    return new ArrayList<>(activityMothlyBreakDownMap.values());
  }


  void addActivityMonthlyBreakDown(ActivityMonthlyBreakDown activityMonthlyBreakDown,
      MonthlyWorkLoad monthlyWorkLoad) {
    MonthlyWorkLoad monthlyWorkLoad1 = activityMonthlyBreakDown.getMonthlyWorkLoadBreakDown()
        .stream().filter(localMonthlyWorkLoad ->
            equalActivityMonthlyBreakDown(localMonthlyWorkLoad, monthlyWorkLoad)).findFirst()
        .orElse(null);
    if (monthlyWorkLoad1 != null) {
      monthlyWorkLoad1.addVolume(monthlyWorkLoad.getVolume());
    } else {
      activityMonthlyBreakDown.getMonthlyWorkLoadBreakDown().add(monthlyWorkLoad);
    }
  }

  boolean equalActivityMonthlyBreakDown(MonthlyWorkLoad monthlyWorkLoad1,
      MonthlyWorkLoad monthlyWorkLoad2) {
    return monthlyWorkLoad1.getYear() == monthlyWorkLoad2.getYear() && monthlyWorkLoad1.getMonth()
        .equals(monthlyWorkLoad2.getMonth());
  }
}
