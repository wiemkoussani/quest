package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.erp.enumerations.MonitoringTargetingTypeEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class ComplianceAlertSpecification implements FilterSpecification<ComplianceAlert> {

  private String classPath;
  private List<Long> monitoringTargets;

  @Override
  public Predicate toFilterPredicate(Root<ComplianceAlert> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    Predicate predicate = builder.and();
    if (classPath != null) {
      Path<String> classPathPath = root.join("rule", JoinType.LEFT).join("scope", JoinType.LEFT).get("classPath");
      predicate = builder.and(predicate, builder.equal(classPathPath, classPath));
      if (monitoringTargets != null && !monitoringTargets.isEmpty()) {
        Join<ComplianceAlert, ?> monitoringTargetsJoin = root.join("monitoringTargets", JoinType.LEFT);
        predicate = builder.and(predicate, monitoringTargetsJoin.in(monitoringTargets));
        predicate = builder.and(predicate, builder.equal(root.get("monitoringTargetingType"), MonitoringTargetingTypeEnum.INCLUDE));
      }
    }
    return predicate;
  }
}
