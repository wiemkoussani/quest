package com.africinvest.erp.service.Crm;

import com.africinvest.erp.dto.audit.RevisionDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.exception.ActivityNotFoundException;

public interface IActivityRevisionService {

  ResultListWrapper<RevisionDto> getActivityRevisionsPage(Long activityId, int page,
                                                          int itemPerPage);

  ActivityDto getActivityRevision(Long activityId, Integer revisionNumber)
      throws ActivityNotFoundException;

  public String getMostActivityTypeRevision(long contact, Integer revisionId);

  public long getLastActivityDateAtSpecificRevision(long contact, Integer revisionId);

  long getFirstActivityDateAtSpecificRevision(long contact, Integer revisionId);


}
