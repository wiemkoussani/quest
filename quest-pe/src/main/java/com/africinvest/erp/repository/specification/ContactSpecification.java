package com.africinvest.erp.repository.specification;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQuery;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.DynamicFundTeam;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.general.StaticCategory;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.dto.dynmicLink.DynamicCategoryDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Setter;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;

@Setter
public class ContactSpecification implements FilterSpecification<Contact> {

  private List<Long> employedByList;

  private String firstName;

  private String otherJobTitle;

  private String lastName;

  private List<Long> locationsList;

  private List<Long> relatedToList;

  private List<Long> tagsList;
  private List<Long> relatedCompanyAndInvestorList;

  private List<Parameter> typesList;

  private List<Office> officesInCharges;

  private List<AfricinvestEntity> linkedTo;

  private List<Parameter> jobTitles;

  private AIUser currentUser;

  private List<Long> categories;

  private Boolean selectedCategory;

  private List<Long> mainContactsByCompanies;

  private boolean investorContacts;


  private List<DynamicCategoryDto> dynamicCategories;


  public ContactSpecification(
      String firstName,
      String otherJobTitle,
      String lastName,
      List<Parameter> types,
      List<Office> officesInCharges,
      List<AfricinvestEntity> linkedTo,
      List<Parameter> jobTitles,
      List<Long> employedBy,
      List<Long> relatedTo,
      List<Long> tags,
      List<Long> locations,
      List<Long> relatedCompanyAndInvestorList,
      AIUser currentUser,
      List<Long> categories,
      Boolean selectedCategory,
      List<Long> mainContactsByCompanies) {

    this.employedByList = employedBy;
    this.firstName = firstName;
    this.otherJobTitle = otherJobTitle;
    this.lastName = lastName;
    this.locationsList = locations;
    this.relatedToList = relatedTo;
    this.tagsList = tags;
    this.categories = categories;
    this.typesList = types;
    this.relatedCompanyAndInvestorList = relatedCompanyAndInvestorList;
    this.currentUser = currentUser;
    this.selectedCategory = selectedCategory;
    this.officesInCharges = officesInCharges;
    this.linkedTo = linkedTo;
    this.jobTitles = jobTitles;
    this.mainContactsByCompanies = mainContactsByCompanies;
  }

  public static Predicate hasCategory(Root<Contact> root, CriteriaQuery<?> query, CriteriaBuilder builder, String staticLinks) {

    Join<Contact, StaticCategory> join = root.join("categories", JoinType.LEFT);
    Predicate staticPredicate = builder.equal(join.get("value"), staticLinks);

    Subquery<Long> subQuery = query.subquery(Long.class);
    Root<DynamicLink> dynamicLinkRoot = subQuery.from(DynamicLink.class);
    subQuery.select(dynamicLinkRoot.get("entitySummary").get("id"));

    subQuery.where(builder.equal(dynamicLinkRoot.get("linkType"), staticLinks));
    Predicate dynamicPredicate = root.get("id").in(subQuery);

    return builder.or(dynamicPredicate, staticPredicate);
  }

  public static Predicate hasSubCategoryInCategory(Root<Contact> root, CriteriaQuery<?> query, CriteriaBuilder builder,
      String categoryValue, Set<String> subCategories) {
    Join<Contact, StaticCategory> categoryJoin = root.join("categories", JoinType.LEFT);
    Predicate staticPredicate = categoryJoin.join("subCategories", JoinType.LEFT).in(subCategories);

    Subquery<Long> subQuery = query.subquery(Long.class);
    Root<DynamicLink> dynamicLinkRoot = subQuery.from(DynamicLink.class);
    subQuery.select(dynamicLinkRoot.get("entitySummary").get("id"));

    subQuery.where(dynamicLinkRoot.get("linkSubType").in(subCategories));
    Predicate dynamicPredicate = root.get("id").in(subQuery);

    return builder.or(dynamicPredicate, staticPredicate);
  }

  public void setInvestorContact(boolean investorContact) {
    investorContacts = investorContact;
  }

  @Override
  public Predicate toFilterPredicate(
      Root<Contact> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (!typesList.isEmpty()) {
      List<Predicate> typesPredicateList = createCategoryAndStatusPredicate(root, builder);
      predicateList.add(builder.or(typesPredicateList.toArray(new Predicate[0])));
    }

    if (!jobTitles.isEmpty()) {
      predicateList.add(root.get("job").in(jobTitles));
    }

    if (linkedTo != null && !linkedTo.isEmpty()) {
      Predicate linkedToPredicate = createLinkedToPredicate(root, query, builder);
      predicateList.add(linkedToPredicate);
    }
    if (!officesInCharges.isEmpty()) {
      predicateList.add(root.get("office").in(officesInCharges));
    }
    if (StringUtils.isNotEmpty(otherJobTitle)) {
      Expression<String> otherJobTitleExp = builder.literal((String) "%" + otherJobTitle + "%");
      predicateList.add(builder.like(root.<String>get("jobTitle"), otherJobTitleExp));
    }

    if (!relatedToList.isEmpty()) {
      Join<Contact, Activity> activities = root.join("activities");
      Join<Activity, AfricinvestEntity> relatedToRoot = activities.join("relatedTo");
      predicateList.add(relatedToRoot.get("id").in(relatedToList));
    }
    if (!tagsList.isEmpty()) {
      Join<Contact, AfricinvestEntitySummary> tagsRoot = root.join("tags");
      predicateList.add(tagsRoot.get("id").in(tagsList));
    }

    Predicate employedByAndMainContactPredicate = createEmployedByAndMainContactPredicate(root, query, builder);
    if (employedByAndMainContactPredicate != null) {
      predicateList.add(employedByAndMainContactPredicate);
    }
    Predicate canAccessContactEmployerOfTypeInvestor = createCanAccessContactEmployerOfTypeInvestor(root, query, builder);
    predicateList.add(canAccessContactEmployerOfTypeInvestor);

    if (!locationsList.isEmpty()) {
      Join<Contact, Address> addresses = root.join("addresses");
      predicateList.add(addresses.get("country").get("id").in(locationsList));
    }
    if (StringUtils.isNotEmpty(firstName)) {
      Expression<String> firstNameExp = builder.literal((String) "%" + firstName + "%");
      predicateList.add(builder.like(root.<String>get("firstName"), firstNameExp));
    }
    if (StringUtils.isNotEmpty(lastName)) {
      Expression<String> lastNameExp = builder.literal((String) "%" + lastName + "%");
      predicateList.add(builder.like(root.<String>get("lastName"), lastNameExp));
    }

    List<Predicate> categoriesPredicates = new ArrayList<>();
    if (dynamicCategories != null && !dynamicCategories.isEmpty()) {
      for (DynamicCategoryDto dynamicCategoryDto : dynamicCategories) {
        if (dynamicCategoryDto.getCategory() != null && dynamicCategoryDto.getSubCategory() != null && !dynamicCategoryDto.getSubCategory()
            .isEmpty()) {
          categoriesPredicates.add(
              hasSubCategoryInCategory(root, query, builder, dynamicCategoryDto.getCategory(), dynamicCategoryDto.getSubCategory()));
        } else if (dynamicCategoryDto.getCategory() != null) {
          categoriesPredicates.add(hasCategory(root, query, builder, dynamicCategoryDto.getCategory()));
        }
      }
    }

    if (!categoriesPredicates.isEmpty()) {
      Predicate categeoriesPredicate = builder.or(categoriesPredicates.toArray(new Predicate[0]));
      predicateList.add(categeoriesPredicate);
    }

    predicateList.add(builder.equal(root.get("disabled"), false));
    query.distinct(false);
    return builder.and(predicateList.toArray(new Predicate[0]));
  }

  private Predicate createEmployedByAndMainContactPredicate(Root<Contact> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    if (!employedByList.isEmpty()
        && mainContactsByCompanies != null
        && !mainContactsByCompanies.isEmpty()) {
      Join<Contact, AfricinvestEntitySummary> employedByJoin =
          root.join("employerShortcut", JoinType.LEFT);
      Predicate employedByPredicate = employedByJoin.get("id").in(employedByList);

      Predicate mainContactsByCompanyPredicate =
          root.get("id")
              .in(this.generateMainContactsByCompanySubQuery(query, mainContactsByCompanies));

      return builder.or(employedByPredicate, mainContactsByCompanyPredicate);

    } else if (!employedByList.isEmpty()) {
      Join<Contact, AfricinvestEntitySummary> employedByJoin =
          root.join("employerShortcut", JoinType.LEFT);
      return employedByJoin.get("id").in(employedByList);

    } else if (mainContactsByCompanies != null && !mainContactsByCompanies.isEmpty()) {
      Predicate mainContactsByCompanyPredicate =
          root.get("id")
              .in(this.generateMainContactsByCompanySubQuery(query, mainContactsByCompanies));

      return mainContactsByCompanyPredicate;
    }
    return null;
  }

  private Predicate createLinkedToPredicate(Root<Contact> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    Set<Long> linkedToIds = linkedTo.stream().map(link -> link.getId()).collect(Collectors.toSet());
    Subquery<Long> fundSubquery = query.subquery(Long.class);
    Root<Fund> fundRoot = fundSubquery.from(Fund.class);
    fundSubquery.select(fundRoot.get("id")).where(fundRoot.get("id").in(linkedToIds));

    Subquery<Long> dynamicFundTeamSubquery = query.subquery(Long.class);
    Root<DynamicFundTeam> dynamicFundTeamRoot = dynamicFundTeamSubquery.from(DynamicFundTeam.class);
    dynamicFundTeamSubquery.select(dynamicFundTeamRoot.get("id")).where(dynamicFundTeamRoot.get("fund").get("id").in(fundSubquery));

    Subquery<Long> teamMemberInstanceSubquery = query.subquery(Long.class);
    Root<TeamMemberInstance> teamMemberInstanceRoot = teamMemberInstanceSubquery.from(TeamMemberInstance.class);
    teamMemberInstanceSubquery.select(teamMemberInstanceRoot.get("concreteUser").get("id")).where(
        builder.and(teamMemberInstanceRoot.get("dynamicFundTeam").get("id").in(dynamicFundTeamSubquery),
            builder.equal(teamMemberInstanceRoot.get("active"), true)));

    Predicate linkedToPredicate = root.join("contactOwner", JoinType.LEFT).get("id").in(teamMemberInstanceSubquery);
    return linkedToPredicate;
  }

  private Predicate createCanAccessContactEmployerOfTypeInvestor(Root<Contact> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    Predicate hasNoEmployer =
        builder.or(root.get("employee").isNull(), root.get("employerShortcut").isNull());

    Join<AfricinvestEntitySummary, Contact> employerShortcut =
        root.join("employerShortcut", JoinType.LEFT);
    Join<AfricinvestEntitySummary, Investor> investor =
        employerShortcut.join("africinvestEntity", JoinType.LEFT);
    Predicate employerIsInvestor =
        builder.equal(
            employerShortcut.<AfricinvestEntityEnumType>get("type"),
            AfricinvestEntityEnumType.INVESTOR);
    Predicate employerIsNotInvestor =
        builder.notEqual(
            employerShortcut.<AfricinvestEntityEnumType>get("type"),
            AfricinvestEntityEnumType.INVESTOR);

    Predicate canAccessInvestor = createCanAccessInvestor(query, builder, investor, employerShortcut);

    Predicate canAccessContactEmployerOfTypeInvestor = builder.or(
        hasNoEmployer,
        builder.and(
            builder.not(hasNoEmployer),
            builder.or(
                employerIsNotInvestor,
                builder.and(
                    employerIsInvestor,
                    canAccessInvestor
                ))));
    return canAccessContactEmployerOfTypeInvestor;
  }

  private Predicate createCanAccessInvestor(CriteriaQuery<?> query, CriteriaBuilder builder,
      Join<AfricinvestEntitySummary, Investor> investor,
      Join<AfricinvestEntitySummary, Contact> employerShortcut) {
    Predicate privateInvestorPredicate = createPrivateInvestorPredicate(query, builder, investor);

    Predicate publicInvestorPredicate = createPublicInvestorPredicate(query, builder, investor);

    Predicate canAccessprivateInvestorPredicate = createCanAccessprivateInvestorPredicate(query, builder, employerShortcut);

    Predicate canAccessPublicInvestorPredicate = createCanAccessPublicInvestorPredicate(query, builder, employerShortcut);

    Predicate canAccessInvestor = builder.or(
        builder.and(
            publicInvestorPredicate,
            canAccessPublicInvestorPredicate
        ),
        builder.and(
            privateInvestorPredicate,
            canAccessprivateInvestorPredicate));
    return canAccessInvestor;
  }

  private Predicate createCanAccessprivateInvestorPredicate(CriteriaQuery<?> query, CriteriaBuilder builder,
      Join<AfricinvestEntitySummary, Contact> employerShortcut) {

    Subquery<Long> investorSubquery = query.subquery(Long.class);
    Root<Investor> investorRoot = investorSubquery.from(Investor.class);
    investorSubquery.select(investorRoot.get("id"));
    Join<Investor, AIUser> investorOwner = investorRoot.join("investorOwners", JoinType.LEFT);
    Predicate ownerPredicate = builder.equal(investorOwner.get("id"), currentUser.getId());

    Subquery<Long> subqueryConfig = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> configurationRoot =
        subqueryConfig.from(RoleBasedAccessConfiguration.class);

    Predicate configIsViewContactPredicate =
        builder.equal(
            configurationRoot.<OperationTypeEnum>get("operation"), OperationTypeEnum.VIEW_CONTACTS);
    Join<RoleBasedAccessConfiguration, DynamicRoleBasedAccessConfiguration> dynamicConfig =
        configurationRoot.join("relatedConfiguration", JoinType.LEFT);
    Join<DynamicRoleBasedAccessConfiguration, Investor> investorConfig =
        dynamicConfig.join("relatedTo");

    Subquery<Long> userSubQuery =
        generateAuthorizedUsersSubQuery(query, builder, configurationRoot, currentUser);

    subqueryConfig.where(builder.and(configIsViewContactPredicate, builder.exists(userSubQuery)));
    subqueryConfig.select(investorConfig.get("id"));

    Predicate investorConfigIsEmptyPredicate = createInvestorConfigIsEmptyPredicate(query, builder, investorRoot);

    Predicate isSuperAdminPredicate = createIsSuperAdminPredicate(query, builder);

    investorSubquery.where(
        builder.or(
            isSuperAdminPredicate,
            ownerPredicate,
            investorRoot.get("id").in(subqueryConfig),
            investorConfigIsEmptyPredicate));

    Predicate canAccessprivateInvestorPredicate = employerShortcut.get("id").in(investorSubquery);
    return canAccessprivateInvestorPredicate;
  }

  private Predicate createCanAccessPublicInvestorPredicate(CriteriaQuery<?> query, CriteriaBuilder builder,
      Join<AfricinvestEntitySummary, Contact> employerShortcut) {
    Subquery<Long> publicSubQuery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> publicConfigRoot =
        publicSubQuery.from(RoleBasedAccessConfiguration.class);

    Predicate publicConfigIsViewPredicate =
        builder.equal(
            publicConfigRoot.<OperationTypeEnum>get("operation"), OperationTypeEnum.VIEW_CONTACTS);
    Join<RoleBasedAccessConfiguration, DynamicRoleBasedAccessConfiguration> publicDynamicConfig =
        publicConfigRoot.join("relatedConfiguration", JoinType.LEFT);
    Join<DynamicRoleBasedAccessConfiguration, Investor> publicConfigInvestor =
        publicDynamicConfig.join("relatedTo");
    Subquery<Long> publicInvestorSubQuery =
        generatePublicInvestorSubQuery(query, builder, publicConfigRoot);
    publicSubQuery.where(
        builder.and(builder.exists(publicInvestorSubQuery), publicConfigIsViewPredicate));
    publicSubQuery.select(publicConfigInvestor.get("id"));
    Predicate canAccessPublicInvestorPredicate = employerShortcut.get("id").in(publicSubQuery);
    return canAccessPublicInvestorPredicate;
  }

  private Predicate createIsSuperAdminPredicate(CriteriaQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> superAdminSubQuery = query.subquery(Long.class);
    Root<AIUser> superAdmin = superAdminSubQuery.from(AIUser.class);
    superAdminSubQuery.select(superAdmin.get("id"));
    Predicate idPredicate = builder.equal(superAdmin.get("id"), currentUser.getId());
    Predicate superAdminPredicate =
        builder.equal(superAdmin.get("superAdmin"), builder.literal(true));
    superAdminSubQuery.where(builder.and(idPredicate, superAdminPredicate));

    Predicate isSuperAdminPredicate = builder.exists(superAdminSubQuery);
    return isSuperAdminPredicate;
  }

  private Predicate createInvestorConfigIsEmptyPredicate(CriteriaQuery<?> query, CriteriaBuilder builder, Root<Investor> investorRoot) {
    Subquery<Long> emptySubqueryConfig = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> emptyConfigurationRoot =
        emptySubqueryConfig.from(RoleBasedAccessConfiguration.class);

    Predicate emptyConfigIsViewContactPredicate =
        builder.equal(
            emptyConfigurationRoot.<OperationTypeEnum>get("operation"),
            OperationTypeEnum.VIEW_CONTACTS);
    Join<RoleBasedAccessConfiguration, DynamicRoleBasedAccessConfiguration> emptyDynamicConfig =
        emptyConfigurationRoot.join("relatedConfiguration", JoinType.LEFT);
    Join<DynamicRoleBasedAccessConfiguration, Investor> emptyInvestorConfig =
        emptyDynamicConfig.join("relatedTo");

    Subquery<Long> emptyUserSubQuery =
        generateEmptyRolesAuthorizedUsersSubQuery(query, builder, emptyConfigurationRoot, currentUser);

    emptySubqueryConfig.where(
        builder.and(emptyConfigIsViewContactPredicate, builder.exists(emptyUserSubQuery)));

    emptySubqueryConfig.select(emptyInvestorConfig.get("id"));

    Predicate investorConfigIsEmptyPredicate = investorRoot.get("id").in(emptySubqueryConfig);

    return investorConfigIsEmptyPredicate;
  }

  private Predicate createPublicInvestorPredicate(CriteriaQuery<?> query, CriteriaBuilder builder,
      Join<AfricinvestEntitySummary, Investor> investor) {
    Subquery<Long> publicInvestorSubquery = query.subquery(Long.class);
    Root<Investor> publicInvestorRoot = publicInvestorSubquery.from(Investor.class);
    publicInvestorSubquery.select(publicInvestorRoot.get("id"));
    publicInvestorSubquery.where(
        builder.and(
            builder.equal(publicInvestorRoot.get("id"), investor.get("id")),
            builder.equal(publicInvestorRoot.get("confidential"), builder.literal(false))));

    Predicate publicInvestorPredicate = builder.exists(publicInvestorSubquery);
    return publicInvestorPredicate;
  }

  private Predicate createPrivateInvestorPredicate(CriteriaQuery<?> query, CriteriaBuilder builder,
      Join<AfricinvestEntitySummary, Investor> investor) {
    Subquery<Long> privateInvestorSubquery = query.subquery(Long.class);
    Root<Investor> privateInvestorRoot = privateInvestorSubquery.from(Investor.class);
    privateInvestorSubquery.select(privateInvestorRoot.get("id"));
    privateInvestorSubquery.where(
        builder.and(
            builder.equal(privateInvestorRoot.get("id"), investor.get("id")),
            builder.equal(privateInvestorRoot.get("confidential"), builder.literal(true))));

    Predicate privateInvestorPredicate = builder.exists(privateInvestorSubquery);
    return privateInvestorPredicate;
  }

  private List<Predicate> createCategoryAndStatusPredicate(Root<Contact> root, CriteriaBuilder builder) {

    List<Parameter> statusList = new ArrayList<>();
    typesList.forEach(type -> {
      for (CompanyDynamicStatusEnum status : CompanyDynamicStatusEnum.values()) {
        if (status.toString().equals(type.getValue())) {
          statusList.add(type);
          break;
        }
      }
    });
    List<Parameter> categoryInvestorTypeList = typesList.stream()
            .filter(type -> ParameterTypeEnum.INVESTOR_CATEGORY.equals(type.getType())).toList();

    List<Parameter> categoryOtherTypeList = typesList.stream()
            .filter(type -> ParameterTypeEnum.OTHER_COMPANY_TYPE.equals(type.getType())).toList();

    List<Predicate> predicateList = new ArrayList<>();


    if (!statusList.isEmpty()) {
      Predicate contactDynamicStatusPredicate = root.get("employerShortcut")
              .get("subType").in(Parameter.getParametersAsString(statusList));
      Predicate dealCategoryPredicate = builder.equal(root.<AfricinvestEntityCategoryEnum>get("employerShortcut").get("category"),
              AfricinvestEntityCategoryEnum.DEAL);
      predicateList.add(builder.and(dealCategoryPredicate, contactDynamicStatusPredicate));
    }
    if (!categoryInvestorTypeList.isEmpty()) {
      Predicate contactTypePredicate = root.get("employerShortcut")
            .get("subType").in(Parameter.getParametersAsString(categoryInvestorTypeList));
      Predicate investorCategoryPredicate = builder.equal(root.<AfricinvestEntityCategoryEnum>get("employerShortcut").get("category"),
              AfricinvestEntityCategoryEnum.INVESTOR);
      predicateList.add(builder.and(contactTypePredicate, investorCategoryPredicate));
    }
    if (!categoryOtherTypeList.isEmpty()) {
      Predicate contactTypePredicate = root.get("employerShortcut")
            .get("subType").in(Parameter.getParametersAsString(categoryOtherTypeList));
      Predicate otherCategoryPredicate = builder.equal(root.<AfricinvestEntityCategoryEnum>get("employerShortcut").get("category"),
              AfricinvestEntityCategoryEnum.OTHER);
      predicateList.add(builder.and(contactTypePredicate, otherCategoryPredicate));
    }
    return predicateList;

  }



  private Subquery<Long> generateMainContactsByCompanySubQuery(
      CriteriaQuery<?> query, List<Long> mainContactsByCompanies) {
    Subquery<Long> contactsSubquery = query.subquery(Long.class);
    Root<Company> companyRoot = contactsSubquery.from(Company.class);
    Join<Company, AfricinvestEntity> contactsJoin = companyRoot.join("contacts", JoinType.LEFT);
    contactsSubquery.select(contactsJoin.get("id"));

    contactsSubquery.where(companyRoot.get("id").in(mainContactsByCompanies));
    return contactsSubquery;
  }

  private Subquery<Long> generatePublicInvestorSubQuery(
      CriteriaQuery<?> query,
      CriteriaBuilder builder,
      Root<RoleBasedAccessConfiguration> configurationRoot) {
    Subquery<Long> userSubQuery = query.subquery(Long.class);
    Root<AIUser> userRoot = userSubQuery.from(AIUser.class);
    userSubQuery.select(userRoot.get("id"));
    Predicate idPredicate = builder.equal(userRoot.get("id"), currentUser.getId());

    Subquery<Long> blacklistSubQuery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> roleConfigRoot =
        blacklistSubQuery.from(RoleBasedAccessConfiguration.class);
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