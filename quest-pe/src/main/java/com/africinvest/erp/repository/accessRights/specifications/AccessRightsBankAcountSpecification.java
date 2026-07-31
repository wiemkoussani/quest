package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsBankAcountSpecification implements Specification<BankAccount> {

  private AccessRightsInvestorSpecification accessRightsInvestorSpecification;
  private AccessRightsInvestorVehicleSpecification accessRightsInvestorVehicleSpecification;

  @Override
  public Predicate toPredicate(Root<BankAccount> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    return toCustomPredicate(root, query, builder);
  }

  private Predicate toCustomPredicate(Root<BankAccount> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    if (accessRightsInvestorSpecification != null) {
      Subquery<Long> investorSubquery = query.subquery(Long.class);
      Root<Investor> investorRoot = investorSubquery.from(Investor.class);
      Predicate investorPredicate = accessRightsInvestorSpecification.toCustomPredicate(investorRoot, investorSubquery, builder);
      investorSubquery.select(investorRoot.get("id")).where(investorPredicate);
      Predicate accessRightsPredicate = root.join("investor").get("id").in(investorSubquery);
      predicateList.add(accessRightsPredicate);
    }
    if (accessRightsInvestorVehicleSpecification != null) {
      Subquery<Long> investorVehicleSubquery = query.subquery(Long.class);
      Root<InvestorVehicle> investorVehicleRoot = investorVehicleSubquery.from(InvestorVehicle.class);
      Predicate investorVehiculePredicate = accessRightsInvestorVehicleSpecification.toCustomPredicate(investorVehicleRoot,
          investorVehicleSubquery, builder);
      investorVehicleSubquery.select(investorVehicleRoot.get("id")).where(investorVehiculePredicate);
      Predicate accessRightsPredicate = root.join("investor").get("id").in(investorVehicleSubquery);
      predicateList.add(accessRightsPredicate);
    }
    if (predicateList.isEmpty()) {
      return builder.and();
    }
    return builder.or(predicateList.toArray(new Predicate[0]));
  }
}
