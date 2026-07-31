package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.accessRights.DefaultPermissionType;
import com.africinvest.erp.domain.committee.CommitteeFollowUp;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.repository.specification.DealSpecification;
import com.africinvest.erp.repository.specification.InPortfolioDealSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsCommitteeFollowUpSpecification implements Specification<CommitteeFollowUp> {

  List<DefaultPermissionType> permissionType;
  Set<Long> permittedEntities;
  private AccessRightsCompanySpecification accessRightsCompanySpecification;
  private AccessRightsFundSpecification accessRightsFundSpecification;
  private AccessRightsDealSpecification accessRightsDealSpecification;
  private DealSpecification dealSpecification;
  private InPortfolioDealSpecification inPortfolioDealSpecification;

  @Override
  public Predicate toPredicate(Root<CommitteeFollowUp> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    return toCustomPredicate(root, query, builder);
  }

  private Predicate toCustomPredicate(Root<CommitteeFollowUp> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    if (permissionType != null && !permissionType.isEmpty()) {
      return builder.and();
    }
    if (!permittedEntities.isEmpty()) {
      Predicate permittedEntityPredicate = root.get("id").in(permittedEntities);
      predicateList.add(permittedEntityPredicate);
    }
    if (accessRightsDealSpecification != null) {
      Subquery<Long> dealSubquery = query.subquery(Long.class);
      Root<Deal> dealRoot = dealSubquery.from(Deal.class);
      Predicate dealPredicate = dealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      Predicate inPortfolioDealPredicate = inPortfolioDealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      Predicate accessRightsDealPredicate = accessRightsDealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      dealSubquery.select(dealRoot.get("id"))
          .where(builder.and(builder.or(dealPredicate, inPortfolioDealPredicate), accessRightsDealPredicate));
      Predicate accessRights = root.get("committeTopic").get("deal").get("id").in(dealSubquery);
      predicateList.add(accessRights);
    }

    if (accessRightsCompanySpecification != null) {
      Subquery<Long> companySubquery = query.subquery(Long.class);
      Root<Company> companyRoot = companySubquery.from(Company.class);
      Predicate companyPredicate = accessRightsCompanySpecification.toCustomPredicate(companyRoot, companySubquery, builder);
      companySubquery.select(companyRoot.get("id")).where(companyPredicate);
      Predicate accessRights = root.get("committeTopic").get("deal").get("company").get("id").in(companySubquery);
      predicateList.add(accessRights);
    }

    if (accessRightsFundSpecification != null) {
      Subquery<Long> fundSubquery = query.subquery(Long.class);
      Subquery<Long> fundSubquerySecond = query.subquery(Long.class);

      Root<Fund> fundRoot = fundSubquery.from(Fund.class);
      Root<Fund> fundRootSecond = fundSubquerySecond.from(Fund.class);

      Predicate fundPredicate = accessRightsFundSpecification.toCustomPredicate(fundRoot, fundSubquery, builder);
      fundSubquery.select(fundRoot.get("id")).where(fundPredicate);

      Predicate fundPredicateSecond = accessRightsFundSpecification.toCustomPredicate(fundRootSecond, fundSubquerySecond, builder);
      fundSubquerySecond.select(fundRootSecond.get("id")).where(fundPredicateSecond);

      Predicate firstInvestmentFundPredicate = root.join("committeTopic", JoinType.LEFT).join("deal", JoinType.LEFT)
          .join("firstInvestment", JoinType.LEFT).join("investmentEntity", JoinType.LEFT)
          .get("id").in(fundSubquery);

      Predicate secondInvestmentFundPredicate = root.join("committeTopic", JoinType.LEFT).join("deal", JoinType.LEFT)
          .join("coInvestments", JoinType.LEFT).join("investmentEntity", JoinType.LEFT)
          .get("id").in(fundSubquery);

      Predicate combinedFundPredicate = builder.or(firstInvestmentFundPredicate, secondInvestmentFundPredicate);

      predicateList.add(combinedFundPredicate);
    }

    if (predicateList.isEmpty()) {
      return builder.and();
    } else {
      return builder.or(predicateList.toArray(new Predicate[0]));
    }
  }

}
