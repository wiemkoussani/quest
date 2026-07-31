package com.africinvest.erp.repository.specification;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQuery;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class FundSpecification implements FilterSpecification<Fund> {

  private AIUser currentUser;


  @Override
  public Predicate toFilterPredicate(Root<Fund> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> filterPredicateList = new ArrayList<Predicate>();
    if (currentUser != null) {
      Join<AIUser, Fund> fundOwner = root.join("fundOwners", JoinType.LEFT);
      Predicate ownerPredicate = builder.equal(fundOwner.get("id"), currentUser.getId());

      Subquery<RoleBasedAccessConfiguration> subqueryConfig = query.subquery(
          RoleBasedAccessConfiguration.class);
      Root<RoleBasedAccessConfiguration> configurationRoot = subqueryConfig
          .from(RoleBasedAccessConfiguration.class);
      subqueryConfig.select(configurationRoot.get("id"));

      Predicate configIsViewPredicate = builder.equal(
          configurationRoot.<OperationTypeEnum>get("operation"),
          OperationTypeEnum.VIEW);
      Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> dynamicConfig = configurationRoot
          .join("relatedConfiguration", JoinType.LEFT);
      Join<Fund, DynamicRoleBasedAccessConfiguration> configFund = dynamicConfig.join("relatedTo");
      Subquery<Long> userSubQuery = generateAuthorizedUsersSubQuery(query, builder,
          configurationRoot, currentUser);
      subqueryConfig.where(
          builder.and(builder.exists(userSubQuery), configIsViewPredicate,
              builder.equal(configFund.get("id"), root.get("id"))));

      Subquery<RoleBasedAccessConfiguration> emptySubqueryConfig = query
          .subquery(RoleBasedAccessConfiguration.class);
      Root<RoleBasedAccessConfiguration> emptyConfigurationRoot = emptySubqueryConfig
          .from(RoleBasedAccessConfiguration.class);
      emptySubqueryConfig.select(emptyConfigurationRoot.get("id"));

      Predicate emptyConfigIsViewPredicate = builder
          .equal(emptyConfigurationRoot.<OperationTypeEnum>get("operation"),
              OperationTypeEnum.VIEW);
      Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> emptyDynamicConfig = emptyConfigurationRoot
          .join("relatedConfiguration", JoinType.LEFT);
      Join<Fund, DynamicRoleBasedAccessConfiguration> emptyonfigFund = emptyDynamicConfig.join(
          "relatedTo");
      Subquery<Long> emptyUserSubQuery = generateEmptyRolesAuthorizedUsersSubQuery(query, builder,
          emptyConfigurationRoot, currentUser);
      emptySubqueryConfig.where(
          builder.and(builder.exists(emptyUserSubQuery), emptyConfigIsViewPredicate,
              builder.equal(emptyonfigFund.get("id"), root.get("id"))));

      Subquery<Long> superAdminSubQuery = query.subquery(Long.class);
      Root<AIUser> superAdmin = superAdminSubQuery.from(AIUser.class);
      superAdminSubQuery.select(superAdmin.get("id"));
      Predicate idPredicate = builder.equal(superAdmin.get("id"), currentUser.getId());
      Predicate superAdminPredicate = builder.equal(superAdmin.get("superAdmin"),
          builder.literal(true));
      superAdminSubQuery.where(builder.and(idPredicate, superAdminPredicate));
      filterPredicateList.add(builder.or(builder.exists(superAdminSubQuery), ownerPredicate,
          builder.exists(subqueryConfig), builder.exists(emptySubqueryConfig)));
      filterPredicateList.add(builder.isFalse(root.get("global")));
    }

    Predicate filterPredicate = builder.and(filterPredicateList.toArray(new Predicate[0]));
    return filterPredicate;
  }


}
