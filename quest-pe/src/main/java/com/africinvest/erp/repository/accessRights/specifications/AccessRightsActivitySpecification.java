package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsActivitySpecification implements Specification<Activity> {

  public static final String FIELD_RELATED_TO = "relatedTo";

  public static final String FIELD_EXT_PARTICIPANTS = "extParticipants";

  Set<Long> internalPermittedOwnerIds;

  Set<Long> internalEntityIds;

  boolean getNoExternalNoRelatedToActivities;

  AccessRightsCompanySpecification accessRightsCompanySpecification;

  AccessRightsContactSpecification accessRightsContactSpecification;

  AccessRightsInvestorSpecification accessRightsInvestorSpecification;

  AccessRightsInvestorVehicleSpecification accessRightsInvestorVehicleSpecification;

  AccessRightsFundSpecification accessRightsFundSpecification;

  public AccessRightsActivitySpecification(Set<Long> internalPermittedOwnerIds, Set<Long> internalEntityIds) {
    this.internalPermittedOwnerIds = internalPermittedOwnerIds;
    this.internalEntityIds = internalEntityIds;
  }

  @Override
  public Predicate toPredicate(Root<Activity> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
    return toCustomPredicate(root, query, criteriaBuilder);
  }

  public Predicate toCustomPredicate(Root<Activity> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();

    if (getNoExternalNoRelatedToActivities) {
      Predicate noExtParticipantsAndNoRelatedToPredicate = builder.and(builder.isEmpty(root.get(this.FIELD_RELATED_TO)),
          builder.isEmpty(root.get(this.FIELD_EXT_PARTICIPANTS)));
      predicateList.add(noExtParticipantsAndNoRelatedToPredicate);
    }
    if (accessRightsCompanySpecification != null && accessRightsContactSpecification != null && accessRightsInvestorSpecification != null) {
      predicateList.add(getCompanyOrContactOrInvestorPredicate(root, query, builder));
    }
    if (accessRightsFundSpecification != null) {
      predicateList.add(getFundPredicate(root, query, builder));
    }

    if (accessRightsInvestorVehicleSpecification != null) {
      predicateList.add(getInvestoVehiclePredicate(root, query, builder));
    }

    Predicate accessRights;
    if (!predicateList.isEmpty()) {
      accessRights = builder.or(predicateList.toArray(new Predicate[0]));
    } else {
      accessRights = builder.and();
    }

    if (internalPermittedOwnerIds != null) {
      Expression<Long> intParticipantsIdExpression = root.join("intParticipants", JoinType.LEFT).get("id");
      Predicate internalpredicate = intParticipantsIdExpression.in(internalPermittedOwnerIds);
      if (internalEntityIds != null) {
        internalpredicate = builder.or(internalpredicate, root.get("id").in(internalEntityIds));
      }
      accessRights = builder.and(accessRights, internalpredicate);
    }

    return accessRights;
  }

  private Predicate getFundPredicate(Root<Activity> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> fundSubquery = query.subquery(Long.class);
    Root<Fund> fundRoot = fundSubquery.from(Fund.class);
    Predicate fundPredicate = accessRightsFundSpecification.toCustomPredicate(fundRoot, fundSubquery, builder);
    fundSubquery.select(fundRoot.get("id")).where(fundPredicate);
    Predicate fundActivityPredicate = root.join(this.FIELD_RELATED_TO, JoinType.LEFT).get("id").in(fundSubquery);
    return fundActivityPredicate;
  }

  private Predicate getInvestoVehiclePredicate(Root<Activity> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> vehicleSubquery = query.subquery(Long.class);
    Root<InvestorVehicle> vehicleRoot = vehicleSubquery.from(InvestorVehicle.class);
    Predicate vehiclePredicate = accessRightsInvestorVehicleSpecification.toCustomPredicate(vehicleRoot, vehicleSubquery, builder);
    vehicleSubquery.select(vehicleRoot.get("id")).where(vehiclePredicate);
    Predicate fundActivityPredicate = root.join(this.FIELD_RELATED_TO, JoinType.LEFT).get("id").in(vehicleSubquery);
    return fundActivityPredicate;
  }


  private Predicate getCompanyOrContactOrInvestorPredicate(Root<Activity> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    Subquery<Long> companySubquery = query.subquery(Long.class);
    Root<Company> companyRoot = companySubquery.from(Company.class);

    Subquery<Long> contactSubquery = query.subquery(Long.class);
    Root<Contact> contactRoot = contactSubquery.from(Contact.class);

    Subquery<Long> investorSubquery = query.subquery(Long.class);
    Root<Investor> investorRoot = investorSubquery.from(Investor.class);

    Predicate companyPredicate = accessRightsCompanySpecification.toCustomPredicate(companyRoot, companySubquery, builder);
    Predicate contactPredicate = accessRightsContactSpecification.toCustomPredicate(contactRoot, contactSubquery, builder);
    Predicate investorPredicate = accessRightsInvestorSpecification.toCustomPredicate(investorRoot, investorSubquery, builder);

    companySubquery.select(companyRoot.get("id")).where(companyPredicate);
    contactSubquery.select(contactRoot.get("id")).where(contactPredicate);
    investorSubquery.select(investorRoot.get("id")).where(investorPredicate);

    Predicate companyActivityPredicate = root.join(this.FIELD_RELATED_TO, JoinType.LEFT).get("id").in(companySubquery);
    Predicate contactActivityPredicate = builder.or(root.join(this.FIELD_RELATED_TO, JoinType.LEFT).get("id").in(contactSubquery),
        root.join(this.FIELD_EXT_PARTICIPANTS, JoinType.LEFT).get("id").in(contactSubquery));
    Predicate investorActivityPredicate = root.join(this.FIELD_RELATED_TO, JoinType.LEFT).get("id").in(investorSubquery);

    predicateList.add(companyActivityPredicate);
    predicateList.add(contactActivityPredicate);
    predicateList.add(investorActivityPredicate);

    Subquery<Long> companySubqueryInvestorRelated = query.subquery(Long.class);
    Root<Company> companyInvestorRoot = companySubqueryInvestorRelated.from(Company.class);

    Subquery<Long> contactSubqueryInvestorRelated = query.subquery(Long.class);
    Root<Contact> contactInvestorRelatedRoot = contactSubqueryInvestorRelated.from(Contact.class);

    Subquery<Long> investorSubqueryCompanyContactRelated = query.subquery(Long.class);
    Root<Investor> InvestorCompanyOrContactRelatedRoot = investorSubqueryCompanyContactRelated.from(Investor.class);

    companySubqueryInvestorRelated.select(companyInvestorRoot.get("id"))
        .where(companyInvestorRoot.get("investor").get("id").in(investorSubquery));

    contactSubqueryInvestorRelated.select(contactInvestorRelatedRoot.get("id"))
        .where(contactInvestorRelatedRoot.get("investor").get("id").in(investorSubquery));

    investorSubqueryCompanyContactRelated.select(InvestorCompanyOrContactRelatedRoot.get("id")).where(
        builder.or(InvestorCompanyOrContactRelatedRoot.get("investorEntity").get("id").in(companySubquery),
            InvestorCompanyOrContactRelatedRoot.get("investorEntity").get("id").in(contactSubquery)));

    Predicate companyInvestorRelatedActivityPredicate = root.join(this.FIELD_RELATED_TO, JoinType.LEFT).get("id")
        .in(companySubqueryInvestorRelated);
    Predicate contactInvestorRelatedActivityPredicate = builder.or(
        root.join(this.FIELD_RELATED_TO, JoinType.LEFT).get("id").in(contactSubqueryInvestorRelated),
        root.join(this.FIELD_EXT_PARTICIPANTS, JoinType.LEFT).get("id").in(contactSubqueryInvestorRelated));
    Predicate investorInvestorRelatedActivityPredicate = root.join(this.FIELD_RELATED_TO, JoinType.LEFT).get("id")
        .in(investorSubqueryCompanyContactRelated);

    predicateList.add(companyInvestorRelatedActivityPredicate);
    predicateList.add(contactInvestorRelatedActivityPredicate);
    predicateList.add(investorInvestorRelatedActivityPredicate);
    Predicate accessRights = builder.or(predicateList.toArray(new Predicate[0]));
    return accessRights;
  }
}
