package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.task.ManualTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskTypeEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class ManualTaskSpecification implements FilterSpecification<ManualTask> {


  private AIUser user;
  private Long followUpId;


  @Override
  public Predicate toFilterPredicate(Root<ManualTask> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {

    List<Predicate> predicateList = new ArrayList<Predicate>();
    if (followUpId != null) {
      predicateList.add(builder.equal(root.join("followUp", JoinType.LEFT).get("id"), followUpId));
    }
    predicateList.add(
        builder.equal(root.<TaskTypeEnum>get("specificType"), SpecificTaskTypeEnum.MANUAL));
    Join<ManualTask, AIUser> createdByRoot = root.join("createdBy");
    predicateList.add(builder.equal(createdByRoot.get("id"), this.user.getId()));

    return builder.and(predicateList.toArray(new Predicate[0]));
  }

}
