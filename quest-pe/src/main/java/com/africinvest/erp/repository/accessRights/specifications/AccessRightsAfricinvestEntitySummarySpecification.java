package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.specification.DealSpecification;
import com.africinvest.erp.repository.specification.InPortfolioDealSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
@NoArgsConstructor
public class AccessRightsAfricinvestEntitySummarySpecification implements Specification<AfricinvestEntitySummary> {

  private final Set<AfricinvestEntityEnumType> allTypesRelatedToAccessRights = EnumSet.of(AfricinvestEntityEnumType.COMPANY,
      AfricinvestEntityEnumType.CONTACT, AfricinvestEntityEnumType.INVESTOR, AfricinvestEntityEnumType.DEAL,
      AfricinvestEntityEnumType.FUND, AfricinvestEntityEnumType.FUNDRAISING);
  List<AfricinvestEntityEnumType> types;
  DealSpecification dealSpecification;
  InPortfolioDealSpecification inPortfolioDealSpecification;
  AccessRightsDealSpecification accessRightsDealSpecification;
  AccessRightsFundSpecification accessRightsFundSpecification;
  AccessRightsContactSpecification accessRightsContactSpecification;
  AccessRightsCompanySpecification accessRightsCompanySpecification;
  AccessRightsInvestorSpecification accessRightsInvestorSpecification;
  AccessRightsFundRaisingSpecification accessRightsFundRaisingSpecification;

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
      Predicate accessRightsFundPredicate = builder.and(root.get("id").in(fundSubquery), root.get("type").in(types));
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
      Predicate accessRightsFundPredicate = builder.and(root.get("id").in(dealSubquery), root.get("type").in(types));
      accessRightsPredicateList.add(accessRightsFundPredicate);
    }

    if (accessRightsCompanySpecification != null) {
      Subquery<Long> companySubquery = query.subquery(Long.class);
      Root<Company> companyRoot = companySubquery.from(Company.class);
      Predicate companyPredicate = accessRightsCompanySpecification.toCustomPredicate(companyRoot, companySubquery, builder);
      companySubquery.select(companyRoot.get("id")).where(companyPredicate);
      Predicate accessRightsCompanyPredicate = builder.and(root.get("id").in(companySubquery), root.get("type").in(types));
      accessRightsPredicateList.add(accessRightsCompanyPredicate);
    }

    // Contact Specification
    if (accessRightsContactSpecification != null) {
      Subquery<Long> contactSubquery = query.subquery(Long.class);
      Root<Contact> contactRoot = contactSubquery.from(Contact.class);
      Predicate contactPredicate = accessRightsContactSpecification.toCustomPredicate(contactRoot, contactSubquery, builder);
      contactSubquery.select(contactRoot.get("id")).where(contactPredicate);
      Predicate accessRightsContactPredicate = builder.and(root.get("id").in(contactSubquery), root.get("type").in(types));
      accessRightsPredicateList.add(accessRightsContactPredicate);
    }

    // Investor Specification
    if (accessRightsInvestorSpecification != null) {
      Subquery<Long> investorSubquery = query.subquery(Long.class);
      Root<Investor> investorRoot = investorSubquery.from(Investor.class);
      Predicate investorPredicate = accessRightsInvestorSpecification.toCustomPredicate(investorRoot, investorSubquery, builder);
      investorSubquery.select(investorRoot.get("id")).where(investorPredicate);
      Predicate accessRightsInvestorPredicate = builder.and(root.get("id").in(investorSubquery), root.get("type").in(types));
      accessRightsPredicateList.add(accessRightsInvestorPredicate);
    }
    if (accessRightsFundRaisingSpecification != null) {
      Subquery<Long> fundRaisingSubquery = query.subquery(Long.class);
      Root<FundRaising> fundRaisingRoot = fundRaisingSubquery.from(FundRaising.class);
      Predicate fundRaisingPredicate = accessRightsFundRaisingSpecification.toCustomPredicate(fundRaisingRoot, fundRaisingSubquery,
          builder);
      fundRaisingSubquery.select(fundRaisingRoot.get("id")).where(fundRaisingPredicate);
      Predicate accessRightsInvestorPredicate = builder.and(root.get("id").in(fundRaisingSubquery), root.get("type").in(types));
      accessRightsPredicateList.add(accessRightsInvestorPredicate);
    }

    Predicate accessRightsPredicate;
    if (accessRightsPredicateList.isEmpty()) {
      accessRightsPredicate = builder.and();
    } else {
      Predicate userPredicate = builder.and(builder.not(root.get("type").in(allTypesRelatedToAccessRights)), root.get("type").in(types));
      accessRightsPredicateList.add(userPredicate);
      accessRightsPredicate = builder.or(accessRightsPredicateList.toArray(new Predicate[0]));
    }

    return accessRightsPredicate;
  }
}
