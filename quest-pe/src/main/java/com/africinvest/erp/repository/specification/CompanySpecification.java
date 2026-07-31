package com.africinvest.erp.repository.specification;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQuery;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.DynamicFundTeam;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.EnumUtils;

public class CompanySpecification implements FilterSpecification<Company> {

  private AIUser currentUser;
  private String companyCategory;
  private boolean hasGrant;
  private List<Long> countries;
  private List<Long> offices;
  private List<Long> linkedTo;
  private List<Parameter> typeList;
  private String type;
  private List<CompanyDynamicStatusEnum> companyDynamicStatusEnums;


  public CompanySpecification(AIUser currentUser, String companyCategory, List<Long> countries, List<Long> offices, List<Long> linkedTo,
      List<Parameter> typeList, String type) {
    this.currentUser = currentUser;
    this.companyCategory = companyCategory;
    this.countries = countries;
    this.offices = offices;
    this.linkedTo = linkedTo;
    this.typeList = typeList;
    this.type = type;
  }

  public CompanySpecification(AIUser currentUser, String category, List<CompanyDynamicStatusEnum> companyDynamicStatusEnums) {
    this.currentUser = currentUser;
    this.companyCategory = category;
    this.companyDynamicStatusEnums = companyDynamicStatusEnums;
  }

  public CompanySpecification(AIUser currentUser, boolean hasGrant) {
    this.currentUser = currentUser;
    this.hasGrant = hasGrant;
  }

  @Override
  public Predicate toFilterPredicate(Root<Company> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> filterPredicateList = new ArrayList<Predicate>();
    if (currentUser != null) {
      Join<AIUser, Company> companyOwner = root.join("companyOwners", JoinType.LEFT);
      Predicate ownerPredicate = builder.equal(companyOwner.get("id"), currentUser.getId());
      if (companyCategory != null) {
        Predicate dealCategoryPredicate = builder.equal(root.<AfricinvestEntityCategoryEnum>get("category"),
            AfricinvestEntityCategoryEnum.DEAL);
        Predicate investorCategoryPredicate = builder.equal(root.<AfricinvestEntityCategoryEnum>get("category"),
            AfricinvestEntityCategoryEnum.INVESTOR);
        Predicate otherCategoryPredicate = builder.equal(root.<AfricinvestEntityCategoryEnum>get("category"),
            AfricinvestEntityCategoryEnum.OTHER);
        if (companyCategory.equals("deal")) {
          filterPredicateList.add(dealCategoryPredicate);
        } else if (companyCategory.equals("investor")) {
          filterPredicateList.add(investorCategoryPredicate);
        } else {
          filterPredicateList.add(otherCategoryPredicate);
        }

      } else if (hasGrant) {
        Predicate hasGrantCompanyPredicate = builder.equal(root.<Boolean>get("hasGrant"), hasGrant);
        filterPredicateList.add(hasGrantCompanyPredicate);
      }
      filterPredicateList.add(createAccessRightPredicate(root, query, builder, ownerPredicate));

      if (countries != null && !countries.isEmpty()) {
        Join<Company, Address> addressJoin = root.join("fullAddress");
        Join<Address, Location> location = addressJoin.join("country");
        filterPredicateList.add(location.get("id").in(countries));
      }
      if (typeList != null && !typeList.isEmpty()) {
        List<Predicate> predicateList = createCategoryAndStatusPredicate(root, builder);
        filterPredicateList.add(builder.or(predicateList.toArray(new Predicate[0])));
      }

      if (offices != null && !offices.isEmpty()) {
        Join<Company, Office> office = root.join("office");
        filterPredicateList.add(office.get("id").in(offices));
      }

      if (type != null && !type.isEmpty()) {
        Predicate typePredicate = builder.equal(root.get("type").get("value"), type);
        filterPredicateList.add(typePredicate);
      }

      if (linkedTo != null && !linkedTo.isEmpty()) {

        Predicate linkedToPredicate = createLinkedToPredicate(root, query, builder);
        filterPredicateList.add(linkedToPredicate);
      }

    }
    if (companyDynamicStatusEnums != null) {
      List<Predicate> dynamicStatusPredicates = new ArrayList<>();
      for (CompanyDynamicStatusEnum dynamicStatusEnum : companyDynamicStatusEnums) {
        Predicate dynamicStatusPredicate = builder.equal(root.get("dynamicCompanyStatus"), dynamicStatusEnum);
        dynamicStatusPredicates.add(dynamicStatusPredicate);
      }
      Predicate dynamicStatusOrPredicate = builder.or(dynamicStatusPredicates.toArray(new Predicate[0]));
      filterPredicateList.add(dynamicStatusOrPredicate);
    }

    Predicate filterPredicate = builder.and(filterPredicateList.toArray(new Predicate[0]));
    return filterPredicate;
  }

  private List<Predicate> createCategoryAndStatusPredicate(Root<Company> root, CriteriaBuilder builder) {
    List<CompanyDynamicStatusEnum> companyStatusList = new ArrayList<>();
    typeList.forEach(type -> {
      for (CompanyDynamicStatusEnum status : CompanyDynamicStatusEnum.values()) {
        if (status.toString().equals(type.getValue())) {
          companyStatusList.add(status);
          break;
        }
      }
    });
    List<Parameter> categoryInvestorTypeList = typeList.stream()
        .filter(type -> ParameterTypeEnum.INVESTOR_CATEGORY.equals(type.getType())).toList();

    List<Parameter> categoryOtherTypeList = typeList.stream()
            .filter(type -> ParameterTypeEnum.OTHER_COMPANY_TYPE.equals(type.getType())).toList();

    List<Predicate> predicateList = new ArrayList<>();


    if (!companyStatusList.isEmpty()) {
      Predicate companyDynamicStatusPredicate = root.get("dynamicCompanyStatus").in(companyStatusList);
      Predicate dealCategoryPredicate = builder.equal(root.<AfricinvestEntityCategoryEnum>get("category"),
          AfricinvestEntityCategoryEnum.DEAL);
      predicateList.add(builder.and(dealCategoryPredicate, companyDynamicStatusPredicate));
    }
    if (!categoryInvestorTypeList.isEmpty()) {
      Predicate companyTypePredicate = root.get("type").in(categoryInvestorTypeList);
      Predicate investorCategoryPredicate = builder.equal(root.<AfricinvestEntityCategoryEnum>get("category"),
              AfricinvestEntityCategoryEnum.INVESTOR);
      predicateList.add(builder.and(companyTypePredicate, investorCategoryPredicate));
    }
    if (!categoryOtherTypeList.isEmpty()) {
      Predicate companyTypePredicate = root.get("type").in(categoryOtherTypeList);
      Predicate otherCategoryPredicate = builder.equal(root.<AfricinvestEntityCategoryEnum>get("category"),
              AfricinvestEntityCategoryEnum.OTHER);
      predicateList.add(builder.and(companyTypePredicate, otherCategoryPredicate));
    }
    return predicateList;
  }

  private Predicate createLinkedToPredicate(Root<Company> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> fundSubquery = query.subquery(Long.class);
    Root<Fund> fundRoot = fundSubquery.from(Fund.class);
    fundSubquery.select(fundRoot.get("id")).where(fundRoot.get("id").in(linkedTo));

    Subquery<Long> dynamicFundTeamSubquery = query.subquery(Long.class);
    Root<DynamicFundTeam> dynamicFundTeamRoot = dynamicFundTeamSubquery.from(DynamicFundTeam.class);
    dynamicFundTeamSubquery.select(dynamicFundTeamRoot.get("id")).where(dynamicFundTeamRoot.get("fund").get("id").in(fundSubquery));

    Subquery<Long> teamMemberInstanceSubquery = query.subquery(Long.class);
    Root<TeamMemberInstance> teamMemberInstanceRoot = teamMemberInstanceSubquery.from(TeamMemberInstance.class);
    teamMemberInstanceSubquery.select(teamMemberInstanceRoot.get("concreteUser").get("id")).where(
        builder.and(teamMemberInstanceRoot.get("dynamicFundTeam").get("id").in(dynamicFundTeamSubquery),
            builder.equal(teamMemberInstanceRoot.get("active"), true)));

    Predicate linkedToPredicate = root.join("companyOwners", JoinType.LEFT).get("id").in(teamMemberInstanceSubquery);
    return linkedToPredicate;
  }

  public Predicate createAccessRightPredicate(Root<Company> root, CriteriaQuery<?> query, CriteriaBuilder builder,
      Predicate ownerPredicate) {
    Subquery<RoleBasedAccessConfiguration> subqueryConfig = query.subquery(RoleBasedAccessConfiguration.class);
    Root<RoleBasedAccessConfiguration> configurationRoot = subqueryConfig.from(RoleBasedAccessConfiguration.class);
    subqueryConfig.select(configurationRoot.get("id"));

    Predicate configIsViewPredicate = builder.equal(configurationRoot.<OperationTypeEnum>get("operation"), OperationTypeEnum.VIEW);
    Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> dynamicConfig = configurationRoot.join("relatedConfiguration",
        JoinType.LEFT);
    Join<Company, DynamicRoleBasedAccessConfiguration> configCompany = dynamicConfig.join("relatedTo");
    Subquery<Long> userSubQuery = generateAuthorizedUsersSubQuery(query, builder, configurationRoot, currentUser);
    subqueryConfig.where(
        builder.and(configIsViewPredicate, builder.exists(userSubQuery), builder.equal(configCompany.get("id"), root.get("id"))));
    Subquery<RoleBasedAccessConfiguration> emptySubqueryConfig = query.subquery(RoleBasedAccessConfiguration.class);
    Root<RoleBasedAccessConfiguration> emptyConfigurationRoot = emptySubqueryConfig.from(RoleBasedAccessConfiguration.class);
    emptySubqueryConfig.select(emptyConfigurationRoot.get("id"));

    Predicate emptyConfigIsViewPredicate = builder.equal(emptyConfigurationRoot.<OperationTypeEnum>get("operation"),
        OperationTypeEnum.VIEW);
    Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> emptyDynamicConfig = emptyConfigurationRoot.join(
        "relatedConfiguration", JoinType.LEFT);
    Join<Company, DynamicRoleBasedAccessConfiguration> emptyConfigCompany = emptyDynamicConfig.join("relatedTo");
    Subquery<Long> emptyUserSubQuery = generateEmptyRolesAuthorizedUsersSubQuery(query, builder, emptyConfigurationRoot, currentUser);
    emptySubqueryConfig.where(
        builder.and(builder.exists(emptyUserSubQuery), emptyConfigIsViewPredicate,
            builder.equal(emptyConfigCompany.get("id"), root.get("id"))));
    Subquery<Long> superAdminSubQuery = query.subquery(Long.class);
    Root<AIUser> superAdmin = superAdminSubQuery.from(AIUser.class);
    superAdminSubQuery.select(superAdmin.get("id"));
    Predicate idPredicate = builder.equal(superAdmin.get("id"), currentUser.getId());
    Predicate superAdminPredicate = builder.equal(superAdmin.get("superAdmin"), builder.literal(true));
    superAdminSubQuery.where(builder.and(idPredicate, superAdminPredicate));

    Subquery<RoleBasedAccessConfiguration> publicSubQuery = query.subquery(RoleBasedAccessConfiguration.class);
    Root<RoleBasedAccessConfiguration> publicConfigRoot = publicSubQuery.from(RoleBasedAccessConfiguration.class);
    publicSubQuery.select(publicConfigRoot.get("id"));

    Predicate publicConfigIsViewPredicate = builder.equal(publicConfigRoot.<OperationTypeEnum>get("operation"), OperationTypeEnum.VIEW);
    Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> publicDynamicConfig = publicConfigRoot.join(
        "relatedConfiguration", JoinType.LEFT);
    Join<Deal, DynamicRoleBasedAccessConfiguration> publicConfigCompany = publicDynamicConfig.join("relatedTo");
    Subquery<Long> publicCompanySubQuery = generatePublicCompanySubQuery(query, builder, publicConfigRoot);
    publicSubQuery.where(
        builder.and(builder.exists(publicCompanySubQuery), publicConfigIsViewPredicate,
            builder.equal(publicConfigCompany.get("id"), root.get("id"))));

    Path<AIUser> confidential = root.get("confidential");
    Predicate publicCompanyPredicate = builder.equal(confidential, builder.literal(false));
    Predicate privateCompanyPredicate = builder.equal(confidential, builder.literal(true));

    return builder.or(builder.and(publicCompanyPredicate, builder.exists(publicSubQuery)),
        builder.and(privateCompanyPredicate,
            builder.or(builder.exists(superAdminSubQuery), ownerPredicate, builder.exists(subqueryConfig),
                builder.exists(emptySubqueryConfig))));
  }

  private Subquery<Long> generatePublicCompanySubQuery(CriteriaQuery<?> query, CriteriaBuilder builder,
      Root<RoleBasedAccessConfiguration> configurationRoot) {
    Subquery<Long> userSubQuery = query.subquery(Long.class);
    Root<AIUser> userRoot = userSubQuery.from(AIUser.class);
    userSubQuery.select(userRoot.get("id"));
    Predicate idPredicate = builder.equal(userRoot.get("id"), currentUser.getId());

    Subquery<Long> blacklistSubQuery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> roleConfigRoot = blacklistSubQuery.from(RoleBasedAccessConfiguration.class);
    Join<RoleBasedAccessConfiguration, AIUser> blackListJoin = roleConfigRoot.join("blackListUsers");
    blacklistSubQuery.select(blackListJoin.get("id"));
    Predicate configPredicate = builder.equal(configurationRoot.get("id"), roleConfigRoot.get("id"));
    blacklistSubQuery.where(configPredicate);

    Expression<Long> currentUserIdExpr = builder.literal(currentUser.getId());
    Predicate nonBlacklistedPredicate = builder.not(currentUserIdExpr.in(blacklistSubQuery));

    userSubQuery.where(builder.and(idPredicate, nonBlacklistedPredicate));
    return userSubQuery;
  }

}
