package com.africinvest.erp.service.Crm;

import com.africinvest.erp.agentic.model.activity.ActivityModelDTO;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.crm.ActivityFilterDto;
import com.africinvest.erp.exception.ActivityNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IActivityService {


  public ActivityDto saveActivity(ActivityDto activityDto);

  public ActivityDto getActivity(Long id) throws ActivityNotFoundException;

  public List<Activity> getRawActivities(ActivityFilterDto filter) ;

  @Transactional
  ActivityDto getActivity(Long activityId, Integer revisionNumber) throws ActivityNotFoundException;

  public ResultListWrapper<ActivityDto> getActivityPage(ActivityFilterDto filter,
      PageRequest pageRequest,
      SpecificationConfig specificationConfig, String displayActivitiesParam, Long companyId, Long fundId, Long ruleId,
      Boolean applyAccessRights);

  List<ActivityModelDTO> getActivityForModel(ActivityFilterDto filter, String displayActivitiesParam, Long companyId, Long fundId);

  public void deleteActivity(Long id);

  public ResultListWrapper<ActivityDto> getInvestorActivities(Long investorId, int pageNumber,
      int itemPerPage);
  
}
