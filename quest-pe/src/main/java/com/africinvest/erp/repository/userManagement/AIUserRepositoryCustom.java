package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.List;
import org.springframework.data.domain.Page;

public interface AIUserRepositoryCustom {

  public ResultListWrapper<AIUser> findAuthorizedUsersByRoleCriteria(List<Long> offices,
      List<Long> funds,
      List<Long> staticRolesIds, List<Long> deals, List<Long> positionIds);

  Page getRemovedUsers(int page, int itemPerPage);

  Page getRemovedRoles(int page, int itemPerPage);
}
