package com.africinvest.erp.service.impl.Crm;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.ActivityMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fundRaising.ActivityFundRaisingDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingActivityFilterDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.specification.FundRaisingActivitySpecification;
import com.africinvest.erp.service.Crm.IActivityFundRaisingService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityFundRaisingServiceImpl implements IActivityFundRaisingService {


  private final ActivityRepository activityRepository;

  private final ActivityMapper activityMapper;

  private final IAccessRightsDefaultService accessRightsDefaultService;

  private final IAccessRightsSpecificationService accessRightsSpecificationService;

  @Override
  @Transactional
  public ResultListWrapper<ActivityFundRaisingDto> getFundRaisingActivityByFund(int page,
      int itemsPerPage, Long id) {
    List<ActivityFundRaisingDto> fundRaisingActivityList = new ArrayList<>();
    List<Activity> activities = activityRepository.findActivityRelatedToFund(id,
        PageRequest.of(page - 1, itemsPerPage));
    for (Activity activity : activities) {
      fundRaisingActivityList.add(activityMapper.activityToActivityFundRaisingDto((activity)));
    }
    Long count = activityRepository.countActivityRelatedToFund(id);
    return new ResultListWrapper<>(count, fundRaisingActivityList);
  }

  @Transactional
  @Override
  public ResultListWrapper<ActivityFundRaisingDto> getFundRaisingActivityByInvestor(Long id, int page, int itemsPerPage) {
    List<ActivityFundRaisingDto> fundRaisingActivityList = new ArrayList<>();
    for (Activity activity : activityRepository.findActivityRelatedToInvestor(id, PageRequest.of(page - 1, itemsPerPage))) {
      fundRaisingActivityList.add(activityMapper.activityToActivityFundRaisingDto((activity)));
    }
    Long count = activityRepository.countActivityRelatedToInvestor(id);
    return new ResultListWrapper<>(count, fundRaisingActivityList);
  }


  @Override
  @Transactional
  public ResultListWrapper<ActivityFundRaisingDto> getFundRaisingActivitiesPage(
      FundRaisingActivityFilterDto filter,
      PageRequest page, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList("relatedTo.name", "introducer.name", "introducedDate",
            "subject", "type.value", "extParticipants.firstName", "intParticipants.firstName",
            "extParticipants.lastName", "intParticipants.lastName"));
    Specification<Activity> specification = Specification.where(
        new EntitySpecification<Activity>(getFundRaisingActivitiesSpecification(filter),
            specificationConfig).and(accessRightsSpecificationService.getActivityAccessRightsSpecification(true)));
    List<Activity> fundRaisingActivities = activityRepository.findAll(specification, page)
        .getContent();
    Set<OwnedEntity> ownedEntities = new HashSet<>();
    ownedEntities.addAll(fundRaisingActivities);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getPrivilegeLevelMap(ownedEntities, AccessRightsModuleEnum.ACTIVITY);

    List<ActivityFundRaisingDto> fundRaisingActivitiesDTO = new ArrayList<>();
    for (Activity activity : fundRaisingActivities) {
      ActivityFundRaisingDto activityFundRaisingDto = activityMapper.activityToActivityFundRaisingDto((activity));
      activityFundRaisingDto.setPermissionLevel(privilegeMap.getOrDefault(activity.getId(), PrivilegeLevelsConstants.NO_ACCESS));
      fundRaisingActivitiesDTO.add(activityFundRaisingDto);
    }
    Long count = activityRepository.count(specification);
    return new ResultListWrapper<>(count, fundRaisingActivitiesDTO);
  }

  private FundRaisingActivitySpecification getFundRaisingActivitiesSpecification(
      FundRaisingActivityFilterDto filter) {

    return new FundRaisingActivitySpecification(filter.getInvestors(), filter.getFunds(),
        filter.getDate());
  }

  @Override
  @Transactional
  public ResultListWrapper<ActivityFundRaisingDto> getFilteredFundRaisingActivity(
      FundRaisingActivityFilterDto filter,
      int page, int itemsPerPage) {
    ResultListWrapper<Activity> activities = activityRepository.findFundRaisingActivityFilter(
        filter.getInvestors(),
        filter.getFunds(), filter.getDate(), PageRequest.of(page - 1, itemsPerPage));
    List<ActivityFundRaisingDto> activityDto = new ArrayList<>();
    for (Activity activity : activities.getResults()) {
      activityDto.add(activityMapper.activityToActivityFundRaisingDto((activity)));
    }
    return new ResultListWrapper<>(activities.getCount(), activityDto);
  }

}
