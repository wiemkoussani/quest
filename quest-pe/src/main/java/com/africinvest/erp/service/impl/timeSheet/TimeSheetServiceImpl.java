package com.africinvest.erp.service.impl.timeSheet;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.TimeSheetMapper;
import com.africinvest.erp.domain.timeSheet.AnnualTimeSheet;
import com.africinvest.erp.domain.timeSheet.DailyTimeSheet;
import com.africinvest.erp.domain.timeSheet.MonthlyTimeSheet;
import com.africinvest.erp.domain.timeSheet.WorkCategory;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.parameter.WorkCategoryDto;
import com.africinvest.erp.dto.timesheet.AnnualTimeSheetDto;
import com.africinvest.erp.dto.timesheet.DailyTimeSheetDto;
import com.africinvest.erp.dto.timesheet.MonthlyTimeSheetDto;
import com.africinvest.erp.repository.timesheet.AnnualTimeSheetRepository;
import com.africinvest.erp.repository.timesheet.MonthlyTimeSheetRepository;
import com.africinvest.erp.repository.timesheet.TimeSheetRepository;
import com.africinvest.erp.repository.timesheet.WorkCategoryRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.timeSheet.ITimeSheetService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TimeSheetServiceImpl implements ITimeSheetService {

  private static Comparator<WorkCategory> WorkComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };
  private final WorkCategoryRepository workCategoryRepository;
  private final TimeSheetRepository timeSheetRepository;
  private final MonthlyTimeSheetRepository monthlyTimeSheetRepository;
  private final TimeSheetMapper timeSheetMapper;
  private final AnnualTimeSheetRepository annualTimeSheetRepository;
  private final AIUserRepository userRepository;
  private final SessionBean sessionBean;


  @Override
  @Transactional
  public List<WorkCategoryDto> getWorkCategories() {
    List<WorkCategory> rootCategories = workCategoryRepository.findRoots();
    List<WorkCategoryDto> rootCategoriesDtoList = new ArrayList<>();
    for (WorkCategory workCategory : rootCategories) {
      WorkCategoryDto rootCategoryDto;
      if (workCategory.getSubCategories() != null && !workCategory.getSubCategories().isEmpty()) {
        rootCategoryDto = getSubCategories(workCategory);
        rootCategoryDto.setId(workCategory.getId());
        rootCategoryDto.setLabel(workCategory.getLabel());
        rootCategoryDto.setActive(workCategory.getActive());
        rootCategoryDto.setSortRank(workCategory.getSortRank());
      } else {
        rootCategoryDto = timeSheetMapper.workCategoryToWorkCategoryDto(workCategory);
      }
      rootCategoriesDtoList.add(rootCategoryDto);
    }
    return rootCategoriesDtoList;
  }

  private WorkCategoryDto getSubCategories(WorkCategory workCategory) {
    WorkCategoryDto workCategoryDto = new WorkCategoryDto();
    if (workCategory.getSubCategories() != null) {
      List<WorkCategory> workCategories = workCategory.getSubCategories();
      Collections.sort(workCategories, WorkComparator);
      for (WorkCategory subCategory : workCategory.getSubCategories()) {
        if (subCategory.getActive()) {
          if (subCategory.getSubCategories() != null && subCategory.getSubCategories().isEmpty()) {
            workCategoryDto.getSubCategories()
                .add(timeSheetMapper.workCategoryToWorkCategoryDto(subCategory));
          } else {
            WorkCategoryDto subCategoryDto = getSubCategories(subCategory);
            subCategoryDto.setId(subCategory.getId());
            subCategoryDto.setLabel(subCategory.getLabel());
            subCategoryDto.setActive(subCategory.getActive());
            workCategoryDto.setSortRank(subCategory.getSortRank());
            workCategoryDto.getSubCategories().add(subCategoryDto);
          }
        }
      }
    }
    return workCategoryDto;
  }

  @Override
  @Transactional
  public List<WorkCategoryDto> saveWorkCategories(List<WorkCategoryDto> workCategoryDtoList) {
    for (WorkCategoryDto workCategoryDto : workCategoryDtoList) {
      WorkCategory workCategory = new WorkCategory();
      workCategory.setId(workCategoryDto.getId());
      workCategory.setLabel(workCategoryDto.getLabel());
      workCategory.setActive(workCategoryDto.getActive());
      workCategory.setSortRank(workCategoryDto.getSortRank());
      if (!workCategoryDto.getSubCategories().isEmpty()) {
        workCategory.setSubCategories(
            getSubCategories(workCategoryDto.getSubCategories(), workCategory));
      }
      workCategoryRepository.save(workCategory);
    }
    return workCategoryDtoList;
  }

  private List<WorkCategory> getSubCategories(List<WorkCategoryDto> workCategoryDtoList,
      WorkCategory parent) {
    List<WorkCategory> workCategoryList = new ArrayList<>();
    for (WorkCategoryDto workCategoryDto : workCategoryDtoList) {
      WorkCategory workCategory = new WorkCategory();
      workCategory.setId(workCategoryDto.getId());
      workCategory.setLabel(workCategoryDto.getLabel());
      workCategory.setActive(workCategoryDto.getActive());
      workCategory.setParent(parent);
      workCategory.setSortRank(workCategoryDto.getSortRank());
      if (!workCategoryDto.getSubCategories().isEmpty()) {
        workCategory.setSubCategories(
            getSubCategories(workCategoryDto.getSubCategories(), workCategory));
      }
      workCategoryList.add(workCategory);
    }
    Collections.sort(workCategoryList, WorkComparator);
    return workCategoryList;
  }

  @Override
  public void deleteWorkCategory(Long id) {
    workCategoryRepository.setActiveFalse(id);
  }

  @Override
  public List<DailyTimeSheetDto> getDailyTimeSheetList(String month, int year,
      Long collaborator_id) {
    AIUser user = userRepository.findById(collaborator_id).orElse(null);
    List<DailyTimeSheet> dailyTimeSheetList = timeSheetRepository
        .findByMonthAndYearAndCollaboratorOrderByDateAsc(month, year, user);

    if (!dailyTimeSheetList.isEmpty()) {
      return timeSheetMapper.dailyTimeSheetListToDailyTimeSheetDtoList(dailyTimeSheetList);
    }
    return new ArrayList<>();
  }

  @Override
  public List<DailyTimeSheetDto> getDailyTimeSheetToExport(java.sql.Date startDate,
      java.sql.Date endDate,
      Long collaborator_id) {
    AIUser user = userRepository.findById(collaborator_id).orElse(null);

    List<DailyTimeSheet> dailyTimeSheetList = timeSheetRepository.findTimeSheetToExport(startDate,
        endDate, user);
    if (!dailyTimeSheetList.isEmpty()) {
      return timeSheetMapper.dailyTimeSheetListToDailyTimeSheetDtoList(dailyTimeSheetList);
    }
    return new ArrayList<>();
  }

  @Override
  public List<DailyTimeSheetDto> saveDailyTimeSheetList(
      List<DailyTimeSheetDto> dailyTimeSheetDtoList) {
    List<DailyTimeSheet> dailyTimeSheetList = timeSheetMapper.dailyTimeSheetDtoListToDailyTimeSheetList(
        dailyTimeSheetDtoList);
    return timeSheetMapper.dailyTimeSheetListToDailyTimeSheetDtoList(timeSheetRepository.saveAll(dailyTimeSheetList));
  }

  @Override
  public MonthlyTimeSheetDto saveMonthlyTimeSheet(MonthlyTimeSheetDto monthlyTimeSheetDto) {
    MonthlyTimeSheet monthlyTimeSheet = timeSheetMapper.monthlyTimeSheetDtoToMonthlyTimeSheet(
        monthlyTimeSheetDto);
    return timeSheetMapper.monthlyTimeSheetToMonthlyTimeSheetDto(
        monthlyTimeSheetRepository.save(monthlyTimeSheet));
  }

  @Override
  public List<MonthlyTimeSheetDto> getMonthlyTimeSheet(String month, int year,
      Long collaborator_id) {
    AIUser user = userRepository.findById(collaborator_id).orElse(null);
    List<MonthlyTimeSheet> monthlyTimeSheetList = monthlyTimeSheetRepository
        .findByMonthAndYearAndCollaborator(month, year, user);
    List<MonthlyTimeSheetDto> monthlyTimeSheetDtoList = new ArrayList<>();
    if (!monthlyTimeSheetList.isEmpty()) {
      monthlyTimeSheetDtoList.add(
          timeSheetMapper.monthlyTimeSheetToMonthlyTimeSheetDto(monthlyTimeSheetList.get(0)));
    }
    return monthlyTimeSheetDtoList;
  }


  @Override
  public AnnualTimeSheetDto saveAnnualTimeSheet(AnnualTimeSheetDto annualTimeSheetDto) {
    AnnualTimeSheet annualTimeSheet = timeSheetMapper.annualTimeSheetDtoToAnnualTimeSheet(
        annualTimeSheetDto);
    return timeSheetMapper.annualTimeSheetToAnnualTimeSheetDto(
        annualTimeSheetRepository.save(annualTimeSheet));
  }

  @Override
  public List<AnnualTimeSheetDto> getAnnualTimeSheet(int year, Long collaborator_id) {
    AIUser user = userRepository.findById(collaborator_id).orElse(null);
    List<AnnualTimeSheet> annualTimeSheetList = annualTimeSheetRepository.findByYearAndCollaborator(
        year, user);

    List<AnnualTimeSheetDto> annualTimeSheetDtoList = new ArrayList<>();
    if (!annualTimeSheetList.isEmpty()) {
      annualTimeSheetDtoList.add(
          timeSheetMapper.annualTimeSheetToAnnualTimeSheetDto(annualTimeSheetList.get(0)));
    }
    return annualTimeSheetDtoList;
  }

}
