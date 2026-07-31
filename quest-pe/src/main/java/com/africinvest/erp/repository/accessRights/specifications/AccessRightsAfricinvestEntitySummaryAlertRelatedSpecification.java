package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.repository.specification.DealSpecification;
import com.africinvest.erp.repository.specification.InPortfolioDealSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsAfricinvestEntitySummaryAlertRelatedSpecification implements Specification<AfricinvestEntitySummary> {

  DealSpecification dealSpecification;
  InPortfolioDealSpecification inPortfolioDealSpecification;
  AccessRightsDealSpecification accessRightsDealSpecification;
  AccessRightsFundSpecification accessRightsFundSpecification;
  AccessRightsContactSpecification accessRightsContactSpecification;
  AccessRightsInvestorSpecification accessRightsInvestorSpecification;


  @Override
  public Predicate toPredicate(Root<AfricinvestEntitySummary> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    return toCustomPredicate(root, query, builder);
  }

  public Predicate toCustomPredicate(Root<AfricinvestEntitySummary> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> accessRightsPredicateList = new ArrayList<>();
    if (accessRightsFundSpecification != null) {
      Subquery<Long> fundSubquery = query.subquery(Long.class);
      Root<Fund> fundRoot = fundSubquery.from(Fund.class);
      Predicate fundPredicate = accessRightsFundSpecification.toCustomPredicate(fundRoot, fundSubquery, builder);
      fundSubquery.select(fundRoot.get("id")).where(fundPredicate);
      Predicate accessRightsFundPredicate = root.get("id").in(fundSubquery);
      accessRightsPredicateList.add(accessRightsFundPredicate);
    }
    if (accessRightsDealSpecification != null && dealSpecification != null && inPortfolioDealSpecification != null) {
      Subquery<Long> dealSubquery = query.subquery(Long.class);
      Root<Deal> dealRoot = dealSubquery.from(Deal.class);
      Predicate dealPredicate = dealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      Predicate inPortfolioDealPredicate = inPortfolioDealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      Predicate accessRightsDealPredicate = accessRightsDealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      dealSubquery.select(dealRoot.get("id"))
          .where(builder.and(builder.or(dealPredicate, inPortfolioDealPredicate), accessRightsDealPredicate));

      Subquery<Long> companySubquery = query.subquery(Long.class);
      Root<Company> companyRoot = companySubquery.from(Company.class);
      companySubquery.select(companyRoot.get("id")).where(companyRoot.join("deals", JoinType.LEFT).get("id").in(dealSubquery));

      Predicate companyPredicate = root.get("id").in(companySubquery);
      accessRightsPredicateList.add(companyPredicate);
    }

    if (accessRightsContactSpecification != null) {
      Subquery<Long> contactSubquery = query.subquery(Long.class);
      Root<Contact> contactRoot = contactSubquery.from(Contact.class);
      Predicate contactPredicate = accessRightsContactSpecification.toCustomPredicate(contactRoot, contactSubquery, builder);
      contactSubquery.select(contactRoot.get("id")).where(contactPredicate);
      Predicate accessRightsContactPredicate = root.get("id").in(contactSubquery);
      accessRightsPredicateList.add(accessRightsContactPredicate);
    }

    if (accessRightsInvestorSpecification != null) {
      Subquery<Long> investorSubquery = query.subquery(Long.class);
      Root<Investor> investorRoot = investorSubquery.from(Investor.class);
      Predicate investorPredicate = accessRightsInvestorSpecification.toCustomPredicate(investorRoot, investorSubquery, builder);
      investorSubquery.select(investorRoot.get("id")).where(investorPredicate);
      Predicate accessRightsInvestorPredicate = root.get("id").in(investorSubquery);
      accessRightsPredicateList.add(accessRightsInvestorPredicate);
    }
    Predicate accessRightsPredicate;
    if (accessRightsPredicateList.isEmpty()) {
      accessRightsPredicate = builder.and();
    } else {
      accessRightsPredicate = builder.or(accessRightsPredicateList.toArray(new Predicate[0]));
    }

    return accessRightsPredicate;
  }
}
