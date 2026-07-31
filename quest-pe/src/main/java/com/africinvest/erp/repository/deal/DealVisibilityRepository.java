package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

public interface DealVisibilityRepository {

  Subquery<Long> generatePublicDealSubQuery(CriteriaQuery<?> query,
      CriteriaBuilder builder,
      Root<RoleBasedAccessConfiguration> configurationRoot);
}
