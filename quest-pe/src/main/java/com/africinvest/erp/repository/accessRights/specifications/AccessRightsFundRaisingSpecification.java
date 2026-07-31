package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.investor.Investor;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsFundRaisingSpecification implements Specification<FundRaising> {

  AccessRightsFundSpecification accessRightsFundSpecification;
  AccessRightsInvestorSpecification accessRightsInvestorSpecification;

  @Override
  public Predicate toPredicate(Root<FundRaising> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    return toCustomPredicate(root, query, builder);
  }

  Predicate toCustomPredicate(Root<FundRaising> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    if (accessRightsFundSpecification != null) {
      Subquery<Long> fundSubquery = query.subquery(Long.class);
      Root<Fund> fundRoot = fundSubquery.from(Fund.class);
      Predicate fundPredicate = accessRightsFundSpecification.toCustomPredicate(fundRoot, fundSubquery, builder);
      fundSubquery.select(fundRoot.get("id")).where(fundPredicate);
      Predicate accessRightsFundPredicate = root.get("fundName").get("id").in(fundSubquery);
      predicateList.add(accessRightsFundPredicate);
    }

    if (accessRightsInvestorSpecification != null) {
      Subquery<Long> investorSubquery = query.subquery(Long.class);
      Root<Investor> investorRoot = investorSubquery.from(Investor.class);
      Predicate investorPredicate = accessRightsInvestorSpecification.toCustomPredicate(investorRoot, investorSubquery, builder);
      investorSubquery.select(investorRoot.get("id")).where(investorPredicate);
      Predicate accessRightsInvestorPredicate = root.get("investor").get("id").in(investorSubquery);
      Predicate accessRightsInvestorVehiculePredicate = root.get("investorVehicle").get("id").in(investorSubquery);
      predicateList.add(accessRightsInvestorPredicate);
      predicateList.add(accessRightsInvestorVehiculePredicate);
    }

    if (predicateList.isEmpty()) {
      return builder.and();
    } else {
      return builder.or(predicateList.toArray(new Predicate[0]));
    }
  }

}
