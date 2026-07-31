package com.africinvest.erp.repository.rbac;

import com.africinvest.erp.domain.rbac.FundDocumentCategoryAccess;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface FundDocumentCategoryAccessRepository extends
    CrudRepository<FundDocumentCategoryAccess, Long>,
    RevisionRepository<FundDocumentCategoryAccess, Long, Integer> {

  public List<FundDocumentCategoryAccess> findByWhiteListUsersContainsOrBlackListUsersContainsOrAuthorizedUsersContains(
      AIUser user, AIUser user2, AIUser user3);
}
