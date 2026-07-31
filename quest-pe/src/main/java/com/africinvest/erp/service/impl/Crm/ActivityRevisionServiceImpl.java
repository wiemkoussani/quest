package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.converters.mappers.ActivityMapper;
import com.africinvest.erp.converters.revision.RevisionConverter;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.dto.audit.RevisionDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.exception.ActivityNotFoundException;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.service.Crm.IActivityRevisionService;
import com.africinvest.erp.service.Crm.IActivitySearchService;
import com.africinvest.erp.service.Crm.IActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.history.Revision;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityRevisionServiceImpl implements IActivityRevisionService {

  private final ActivityRepository activityRepository;

  private final IActivityService activityService;

  private final IActivitySearchService activitySearchService;

  private final RevisionConverter<Activity, ActivityDto> revisionConverter;

  private final ActivityMapper activityMapper;


  @Override
  public ResultListWrapper<RevisionDto> getActivityRevisionsPage(Long activityId, int page,
                                                                 int itemPerPage) {
    Page<Revision<Integer, Activity>> activityRevisionsPage = activityRepository.findRevisions(
        activityId, PageRequest.of(page - 1, itemPerPage));
    List<RevisionDto> activityRevisionsList = activityRevisionsPage.get()
        .map(r -> revisionConverter.toRevisionDto(r,
            rev -> activityMapper.activityToActivityDto((rev.getEntity()))))
        .collect(Collectors.toList());
    return new ResultListWrapper<>(
        activityRevisionsPage.getTotalElements(), activityRevisionsList);
  }

  @Override
  public ActivityDto getActivityRevision(Long activityId, Integer revisionNumber)
      throws ActivityNotFoundException {
    return activityService.getActivity(activityId, revisionNumber);
  }

  @Override
  public String getMostActivityTypeRevision(long contact, Integer revisionId) {
    return activitySearchService.getMostActivityType(contact, revisionId);
  }

  @Override
  public long getLastActivityDateAtSpecificRevision(long contact, Integer revisionId) {
    return activitySearchService.getLastActivityDate(contact, revisionId);
  }

  @Override
  public long getFirstActivityDateAtSpecificRevision(long contact, Integer revisionId) {
    return activitySearchService.getFirstActivityDate(contact, revisionId);
  }
}
