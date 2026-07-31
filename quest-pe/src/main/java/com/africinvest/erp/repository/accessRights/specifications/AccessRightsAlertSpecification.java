package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.company.Alert;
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
public class AccessRightsAlertSpecification implements Specification<Alert> {

  DealSpecification dealSpecification;
  InPortfolioDealSpecification inPortfolioDealSpecification;
  AccessRightsDealSpecification accessRightsDealSpecification;
  AccessRightsFundSpecification accessRightsFundSpecification;
  AccessRightsCompanySpecification accessRightsCompanySpecification;
  AccessRightsInvestorSpecification accessRightsInvestorSpecification;
  AccessRightsContactSpecification accessRightsContactSpecification;

  @Override
  public Predicate toPredicate(Root<Alert> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
    return toCustomPredicate(root, query, criteriaBuilder);
  }

  private Predicate toCustomPredicate(Root<Alert> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    if (accessRightsFundSpecification != null) {
      Subquery<Long> fundSubquery = query.subquery(Long.class);
      Root<Fund> fundRoot = fundSubquery.from(Fund.class);
      Predicate fundPredicate = accessRightsFundSpecification.toCustomPredicate(fundRoot, fundSubquery, builder);
      fundSubquery.select(fundRoot.get("id")).where(fundPredicate);
      predicateList.add(root.join("relatedTo", JoinType.LEFT).get("id").in(fundSubquery));
    }

    if (accessRightsCompanySpecification != null) {
      Subquery<Long> companySubquery = query.subquery(Long.class);
      Root<Company> Companyroot = companySubquery.from(Company.class);
      Predicate fundPredicate = accessRightsCompanySpecification.toCustomPredicate(Companyroot, companySubquery, builder);
      companySubquery.select(Companyroot.get("id")).where(fundPredicate);
      predicateList.add(root.join("relatedTo", JoinType.LEFT).get("id").in(companySubquery));
    }
    if (accessRightsInvestorSpecification != null) {
      Subquery<Long> investorSubquery = query.subquery(Long.class);
      Root<Investor> investorRoot = investorSubquery.from(Investor.class);
      Predicate investorPredicate = accessRightsInvestorSpecification.toCustomPredicate(investorRoot, investorSubquery, builder);
      investorSubquery.select(investorRoot.get("id")).where(investorPredicate);
      predicateList.add(root.join("relatedTo", JoinType.LEFT).get("id").in(investorSubquery));
    }

    if (accessRightsContactSpecification != null) {
      Subquery<Long> contactSubquery = query.subquery(Long.class);
      Root<Contact> contactRoot = contactSubquery.from(Contact.class);
      Predicate contactPredicate = accessRightsContactSpecification.toCustomPredicate(contactRoot, contactSubquery, builder);
      contactSubquery.select(contactRoot.get("id")).where(contactPredicate);
      predicateList.add(root.join("relatedTo", JoinType.LEFT).get("id").in(contactSubquery));
    }

    if (dealSpecification != null) {
      Subquery<Long> dealSubquery = query.subquery(Long.class);
      Root<Deal> dealRoot = dealSubquery.from(Deal.class);
      Predicate dealPredicate = dealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      Predicate inPortfolioDealPredicate = inPortfolioDealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      Predicate accessRightsDealPredicate = accessRightsDealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      dealSubquery.select(dealRoot.get("company").get("id"))
          .where(builder.and(builder.or(dealPredicate, inPortfolioDealPredicate), accessRightsDealPredicate));
      predicateList.add(root.join("relatedTo", JoinType.LEFT).get("id").in(dealSubquery));
    }
    if (predicateList.isEmpty()) {
      return builder.and();
    }
    return builder.or(predicateList.toArray(new Predicate[0]));
  }
}
