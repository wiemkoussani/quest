package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.mission.Budget;
import com.africinvest.erp.domain.mission.Mission;
import com.africinvest.erp.domain.mission.MissionRequest;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public class BudgetSpecification implements FilterSpecification<Budget> {

  List<Long> missionIds;
  List<Long> missionRequestIds;

  @Override
  public Predicate toFilterPredicate(Root<Budget> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    if (!missionIds.isEmpty()) {
      Subquery<Long> missionSubquery = query.subquery(Long.class);
      Root<Mission> missionRoot = missionSubquery.from(Mission.class);
      missionSubquery.select(missionRoot.join("budget").get("id")).where(missionRoot.get("id").in(missionIds));
      Predicate budgetPredicate = root.get("id").in(missionSubquery);
      predicateList.add(budgetPredicate);
    }

    if (!missionRequestIds.isEmpty()) {
      Subquery<Long> missionRequestSubquery = query.subquery(Long.class);
      Root<MissionRequest> missionRequestRoot = missionRequestSubquery.from(MissionRequest.class);
      missionRequestSubquery.select(missionRequestRoot.join("budget").get("id")).where(missionRequestRoot.get("id").in(missionRequestIds));
      Predicate budgetPredicate = root.get("id").in(missionRequestSubquery);
      predicateList.add(budgetPredicate);
    }
    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
