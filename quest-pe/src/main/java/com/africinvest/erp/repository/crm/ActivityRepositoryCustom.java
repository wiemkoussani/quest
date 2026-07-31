package com.africinvest.erp.repository.crm;

import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.Date;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ActivityRepositoryCustom {

  public ResultListWrapper<Activity> findActivityCustomFilter(List<String> externalParticipant,
      List<String> relatedTo, List<String> types, List<String> subjects, List<String> notes,
      Date startDate,
      Date endDate, Pageable pageable);

  public ResultListWrapper<Activity> findFundRaisingActivityFilter(List<Long> investors,
      List<Long> funds, Date date,
      Pageable pageable);

  public Page getRemovedActivities(int page, int itemPerPage);

}
