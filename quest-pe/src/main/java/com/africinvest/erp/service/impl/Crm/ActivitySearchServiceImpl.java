package com.africinvest.erp.service.impl.Crm;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.activity.ActivityModelDTO;
import com.africinvest.erp.agentic.model.investor.ActivityInvestorModelDTO;
import com.africinvest.erp.converters.mappers.ActivityMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ActivityColumnFilter;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.specification.ActivitySpecification;
import com.africinvest.erp.service.Audit.IAuditService;
import com.africinvest.erp.service.Crm.IActivitySearchService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivitySearchServiceImpl implements IActivitySearchService {


  private final ActivityRepository activityRepository;

  private final ActivityMapper activityMapper;

  private final IAuditService auditService;

  private final IParameterTypesService parameterTypesService;

  private final IAccessRightsDefaultService accessRightsDefaultService;

  private final IAccessRightsSpecificationService accessRightsSpecificationService;

  private final InvestorRepository investorRepository;

  private final ContactRepository contactRepository;

  private final ParameterRepository parameterRepository;


  @Override
  public List<String> getActivitySubject() {
    return activityRepository.findSubject();
  }

  @Override
  public List<String> getActivityNotes() {
    return activityRepository.findNotes();
  }

  @Override
  public List<String> getActivityTypes() {
    List<String> types = new ArrayList<>();
    for (ParameterDto param : parameterTypesService.getCollectionByType(ParameterTypeEnum.ACTIVITY_TYPE)) {
      types.add(param.getValue());
    }
    return types;
  }

  @Override
  @Transactional
  public ResultListWrapper<ActivityDto> getFilteredActivity(ActivityColumnFilter filter, int page, int itemsPerPage) {
    StringTokenizer st = new StringTokenizer(filter.getExternalParticipant(), ";");
    List<String> externalParticipant = new ArrayList<>();
    while (st.hasMoreTokens()) {
      externalParticipant.add(st.nextToken());
    }
    StringTokenizer stk = new StringTokenizer(filter.getRelatedTo(), ";");
    List<String> relatedTo = new ArrayList<>();
    while (stk.hasMoreTokens()) {
      relatedTo.add(stk.nextToken());
    }
    ResultListWrapper<Activity> activities = activityRepository.findActivityCustomFilter(externalParticipant, relatedTo, filter.getTypes(),
        filter.getSubjects(), filter.getNotes(), filter.getStartDate(), filter.getEndDate(), PageRequest.of(page - 1, itemsPerPage));
    List<ActivityDto> activitiesDto = new ArrayList<>();
    for (Activity activity : activities.getResults()) {
      activitiesDto.add(activityMapper.activityToActivityDto(activity, false));
    }
    return new ResultListWrapper<>(activities.getCount(), activitiesDto);
  }

  @Override
  public List<ActivityDto> findActivitiesByExtParticipants(Long extParticipants, Integer revisionId) {

    List<Activity> activities = findActivitiesByExtParticipantsFromRepository(extParticipants, revisionId);
    List<ActivityDto> dto = new ArrayList<>();
    Set<OwnedEntity> ownedEntities = new HashSet<>();
    ownedEntities.addAll(activities);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getPrivilegeLevelMap(ownedEntities, AccessRightsModuleEnum.ACTIVITY);
    for (Activity activity : activities) {
      ActivityDto activityDto = activityMapper.activityToActivityDto(activity, false);
      activityDto.setPermissionLevel(privilegeMap.get(activity.getId()));
      dto.add(activityDto);
    }
    dto.sort(Comparator.comparing(ActivityDto::getIntroducedDate));
    return dto;
  }


  @Override
  public List<ActivityModelDTO> getActivitiesByExtParticipantForModel(Long extParticipantId) {

    List<Activity> activities = findActivitiesByExtParticipantsFromRepository(extParticipantId, null);
    List<ActivityModelDTO> dto = new ArrayList<>();
    Set<OwnedEntity> ownedEntities = new HashSet<>();
    ownedEntities.addAll(activities);
    for (Activity activity : activities) {
      ActivityModelDTO activityModelDTO = activityMapper.activityToActivityModelDTO(activity);
      dto.add(activityModelDTO);
    }
    return dto;
  }


  public List<Activity> findActivitiesByExtParticipantsFromRepository(Long extParticipants, Integer revisionId) {
    if (revisionId == null) {
      SpecificationConfig specificationConfig = new SpecificationConfig();
      ActivitySpecification activitySpecification = getActivitySpecification(extParticipants);
      Specification<Activity> specification = Specification.where(new EntitySpecification<>(activitySpecification, specificationConfig));
      specification = specification.and(accessRightsSpecificationService.getActivityAccessRightsSpecification(false));
      return activityRepository.findAll(specification);
    } else {
      return auditService.findActivitiesByExtParticipantsAtSpecificRevision(extParticipants, revisionId);
    }

  }

  private ActivitySpecification getActivitySpecification(Long extParticipant) {
    Set<Long> relatedOrExtParticipantsIds = new HashSet<>();
    relatedOrExtParticipantsIds.add(extParticipant);
    Investor investor = investorRepository.findByInvestorEntityId(extParticipant);
    if (investor != null) {
      relatedOrExtParticipantsIds.add(investor.getId());
    }
    return new ActivitySpecification("", null, null, new ArrayList<>(), new ArrayList<>(), relatedOrExtParticipantsIds);

  }

  @Override
  public List<ActivityInvestorModelDTO> getInvestorActivitiesForModel(Long investorEntityId) {
    List<Activity> activities = findActivitiesByExtParticipantsFromRepository(investorEntityId, null);
    return activities.stream()
            .map(activityMapper::activityToActivityInvestorModelDTO)
            .toList();
  }

  @Override
  public long getLastActivityDate(long contact, Integer revisionId) {
    List<Activity> allActivities = new ArrayList<>();
    long date = 0;
    LocalDate currentDate = LocalDate.now();
    List<ActivityDto> activities = findActivitiesByExtParticipants(contact, revisionId);
    for (ActivityDto dto : activities) {
      LocalDate currentActDate = Instant.ofEpochMilli(activityMapper.activityDtoToActivity(dto).getIntroducedDate().getTime())
          .atZone(ZoneId.systemDefault()).toLocalDate();
      if (currentDate.compareTo(currentActDate) >= 0) {
        allActivities.add(activityMapper.activityDtoToActivity(dto));
      }
    }
    Date lastDate;
    if (!allActivities.isEmpty()) {
      lastDate = allActivities.get(0).getIntroducedDate();
      LocalDate lastActivityDate = Instant.ofEpochMilli(lastDate.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
      if (currentDate.compareTo(lastActivityDate) <= 0) {
        date = lastDate.getTime();
      } else {
        for (Activity act : allActivities) {
          LocalDate currentActivityDate = Instant.ofEpochMilli(act.getIntroducedDate().getTime()).atZone(ZoneId.systemDefault())
              .toLocalDate();
          if (currentActivityDate.compareTo(lastActivityDate) >= 0 && currentActivityDate.compareTo(currentDate) <= 0) {
            lastActivityDate = currentActivityDate;
            date = act.getIntroducedDate().getTime();
          }
        }
      }
    } else {
      date = 0;
    }
    return date;
  }

  @Override
  public long getFirstActivityDate(long contact, Integer revisionId) {
    List<ActivityDto> activities = findActivitiesByExtParticipants(contact, revisionId);

    List<LocalDate> filteredDates = activities.stream().map(dto -> activityMapper.activityDtoToActivity(dto).getIntroducedDate())
        .filter(Objects::nonNull).map(date -> Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDate())
        .filter(activityDate -> LocalDate.now().compareTo(activityDate) >= 0).toList();

    Optional<LocalDate> lastActivityDateOpt = filteredDates.stream().min(LocalDate::compareTo);

    return lastActivityDateOpt.map(localDate -> Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant()).getTime()).orElse(0L);

  }

  public String getMostActivityType(long contact, Integer revisionId) {
    HashMap<String, Integer> countMap = new HashMap<>();
    List<ActivityDto> activities = findActivitiesByExtParticipants(contact, revisionId);
    for (ActivityDto activity : activities) {
      if (activity.getType() != null) {
        String value = activity.getType().getValue();
        countMap.put(value, countMap.getOrDefault(value, 0) + 1);
      }
    }
    String maxType = null;
    int maxCount = 0;
    for (Map.Entry<String, Integer> entry : countMap.entrySet()) {
      if (entry.getValue() > maxCount) {
        maxType = entry.getKey();
        maxCount = entry.getValue();
      }
    }
    return maxType;
  }

  @Override
  public List<ActivityDto> getActivityRelatedToCompany(Long id) {
    List<ActivityDto> activities = new ArrayList<>();
    for (Activity activity : activityRepository.findActivityRelatedToCompany(id)) {
      activities.add(activityMapper.activityToActivityDto(activity, false));
    }
    return activities;
  }

  @Override
  public List<ActivityDto> getActivitiesByMissionId(Long id) {
    List<ActivityDto> activities = new ArrayList<>();
    for (Activity activity : activityRepository.findActivityByMissionId(id)) {
      activities.add(activityMapper.activityToActivityDto(activity, false));
    }
    return activities;
  }

  @Override
  public List<int[]> findActivitiesByExtParticipantsAndType(Long extParticipants, String type, String... filter) {
    Contact contact = contactRepository.findById(extParticipants).orElse(null);
    List<int[]> activities = new ArrayList<>();
    List<Integer> listActivityDays = new ArrayList<>();
    List<Integer> listActivityMonths = new ArrayList<>();
    List<Integer> listActivityYears = new ArrayList<>();
    Calendar calendar = new GregorianCalendar();
    List<Activity> all_activities = new ArrayList<>();
    LocalDate currentdate = LocalDate.now();
    List<Activity> lastMonthActivities = new ArrayList<>();
    List<Activity> lastYearActivities = new ArrayList<>();
    List<Parameter> param = parameterRepository.findParameterByValueAndType(type, ParameterTypeEnum.ACTIVITY_TYPE);
    for (Parameter par : param) {
      all_activities = activityRepository.findActivitiesByExtParticipantsAndType(contact, par);
    }
    if (Arrays.stream(filter).findFirst().get().equals("LM")) {
      getLastMonthActivities(all_activities, calendar, currentdate, lastMonthActivities, listActivityDays, activities);
    } else if (Arrays.stream(filter).findFirst().get().equals("LY")) {
      getLastYearActivity(all_activities, calendar, currentdate, lastYearActivities, listActivityMonths, activities);
    } else if (Arrays.stream(filter).findFirst().get().equals("ALL")) {
      getAllActivities(all_activities, calendar, listActivityYears, listActivityMonths, activities);
    }

    return activities;
  }

  public void getAllActivities(List<Activity> all_activities, Calendar calendar, List<Integer> listActivityYears,
      List<Integer> listActivityMonths, List<int[]> activities) {
    int year;
    int month;
    int count;
    int j = 0;
    for (Activity activity : all_activities) {
      calendar.setTime(activity.getIntroducedDate());
      year = calendar.get(Calendar.YEAR);
      listActivityYears.add(year);
    }
    Collections.sort(listActivityYears);
    Set<Integer> yearSet = new HashSet<>(listActivityYears);
    listActivityYears = new ArrayList<>(yearSet);
    for (Activity activity : all_activities) {
      calendar.setTime(activity.getIntroducedDate());
      month = calendar.get(Calendar.MONTH) + 1;
      listActivityMonths.add(month);
    }
    Collections.sort(listActivityMonths);
    Set<Integer> monthSet = new HashSet<>(listActivityMonths);
    listActivityMonths = new ArrayList<>(monthSet);
    for (int activity_year : listActivityYears) {
      for (int activity_month : listActivityMonths) {
        count = 0;
        for (Activity act : all_activities) {
          calendar.setTime(act.getIntroducedDate());
          month = calendar.get(Calendar.MONTH) + 1;
          calendar.setTime(act.getIntroducedDate());
          year = calendar.get(Calendar.YEAR);
          if (activity_year == year && activity_month == month) {
            count += 1;
          }
        }
        if (count > 0) {
          activities.add(new int[]{0, activity_month, activity_year});
          activities.get(j)[0] += count;
          j = j + 1;
        }
      }
    }
  }

  public void getLastYearActivity(List<Activity> all_activities, Calendar calendar, LocalDate currentdate,
      List<Activity> lastYearActivities,
      List<Integer> listActivityMonths, List<int[]> activities) {
    int year;
    int i;
    for (Activity activity : all_activities) {
      calendar.setTime(activity.getIntroducedDate());
      year = calendar.get(Calendar.YEAR);
      int lastyear = currentdate.getYear() - 1;
      if (year == lastyear) {
        lastYearActivities.add(activity);
      }
    }
    for (i = 0; i < lastYearActivities.size(); i++) {
      calendar.setTime(lastYearActivities.get(i).getIntroducedDate());
      listActivityMonths.add(calendar.get(Calendar.MONTH));
    }
    Collections.sort(listActivityMonths);
    for (i = 0; i < listActivityMonths.size(); i++) {
      activities.add(new int[]{1, listActivityMonths.get(i)});
      for (int k = i + 1; k < listActivityMonths.size(); k++) {
        if (listActivityMonths.get(i) == listActivityMonths.get(k)) {
          activities.get(i)[0] += 1;
          i = k;
        }
      }
    }
  }

  public void getLastMonthActivities(List<Activity> all_activities, Calendar calendar, LocalDate currentdate,
      List<Activity> lastMonthActivities,
      List<Integer> listActivityDays, List<int[]> activities) {
    int i;
    int year;
    int month;
    for (Activity activity : all_activities) {
      calendar.setTime(activity.getIntroducedDate());
      year = calendar.get(Calendar.YEAR);
      month = calendar.get(Calendar.MONTH) + 1;
      int lastmonth = (currentdate.getMonth().getValue()) - 1;
      if ((year == currentdate.getYear()) && (month == lastmonth)) {
        lastMonthActivities.add(activity);
      }
    }
    for (i = 0; i < lastMonthActivities.size(); i++) {
      calendar.setTime(lastMonthActivities.get(i).getIntroducedDate());
      listActivityDays.add(calendar.get(Calendar.DAY_OF_MONTH));
    }
    Collections.sort(listActivityDays);
    for (i = 0; i < listActivityDays.size(); i++) {
      activities.add(new int[]{1, listActivityDays.get(i)});
      for (int k = i + 1; k < listActivityDays.size(); k++) {
        if (listActivityDays.get(i) == listActivityDays.get(k)) {
          activities.get(i)[0] += 1;
          i = k;
        }
      }
    }
  }


  @Override
  public String getMostActivityTypeByMission(long missionId) {
    HashMap<String, Integer> countMap = new HashMap<>();
    List<ActivityDto> activities = getActivitiesByMissionId(missionId);
    for (ActivityDto activity : activities) {
      if (activity.getType() != null) {
        String value = activity.getType().getValue();
        countMap.put(value, countMap.getOrDefault(value, 0) + 1);
      }
    }
    String maxType = null;
    int maxCount = 0;
    for (Map.Entry<String, Integer> entry : countMap.entrySet()) {
      if (entry.getValue() > maxCount) {
        maxType = entry.getKey();
        maxCount = entry.getValue();
      }
    }
    return maxType;
  }

  @Override
  public long getLastActivityDateByMission(long missionId) {
    List<Activity> allActivities = new ArrayList<>();
    long date = 0;
    LocalDate currentDate = LocalDate.now();
    List<ActivityDto> activities = getActivitiesByMissionId(missionId);
    for (ActivityDto dto : activities) {
      LocalDate currentActDate = Instant.ofEpochMilli(activityMapper.activityDtoToActivity(dto).getIntroducedDate().getTime())
          .atZone(ZoneId.systemDefault()).toLocalDate();
      if (currentDate.compareTo(currentActDate) >= 0) {
        allActivities.add(activityMapper.activityDtoToActivity(dto));
      }
    }
    Date lastDate;
    if (!allActivities.isEmpty()) {
      lastDate = allActivities.get(0).getIntroducedDate();
      LocalDate lastActivityDate = Instant.ofEpochMilli(lastDate.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
      if (currentDate.compareTo(lastActivityDate) <= 0) {
        date = lastDate.getTime();
      } else {
        for (Activity act : allActivities) {
          LocalDate currentActivityDate = Instant.ofEpochMilli(act.getIntroducedDate().getTime()).atZone(ZoneId.systemDefault())
              .toLocalDate();
          if (currentActivityDate.compareTo(lastActivityDate) >= 0 && currentActivityDate.compareTo(currentDate) <= 0) {
            lastActivityDate = currentActivityDate;
            date = act.getIntroducedDate().getTime();
          }
        }
      }
    } else {
      date = 0;
    }
    return date;
  }


}
