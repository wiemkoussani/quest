package com.africinvest.erp.repository.specification;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.task.ChatEntity;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.*;
import org.springframework.beans.factory.annotation.Autowired;

public class ChatEntitySpecification implements FilterSpecification<ChatEntity> {

  @Autowired
  private SessionBean sessionBean;

  private AIUser user;

  public ChatEntitySpecification(AIUser user) {
    this.user = user;
  }

  @Override
  public Predicate toFilterPredicate(Root<ChatEntity> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {

    List<Predicate> predicateList = new ArrayList<Predicate>();

    Join<ChatEntity, AIUser> createdByRoot = root.join("sender");
    predicateList.add(builder.equal(createdByRoot.get("id"), this.user.getId()));

    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
