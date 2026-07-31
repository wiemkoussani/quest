package com.africinvest.erp.repository.specification;

import com.africinvest.erp.agentic.model.contact.ContactNameModelDTO;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.general.StaticCategory;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.ContactAgentFilterDTO;
import com.africinvest.erp.agentic.model.contact.ParameterNameValueModelDTO;
import com.africinvest.erp.dto.dynmicLink.DynamicCategoryDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.function.TriFunction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQuery;

@Setter
public class ContactAgentSpecification implements FilterSpecification<Contact> {
    private ContactAgentFilterDTO filter;
    private AIUser currentUser;

    public ContactAgentSpecification(ContactAgentFilterDTO filter, AIUser currentUser) {
        this.filter = filter;
        this.currentUser = currentUser;
    }
    @Override
    public Predicate toFilterPredicate(Root<Contact> root, CriteriaQuery<?> query, CriteriaBuilder builder) {

        List<Predicate> predicateList = new ArrayList<Predicate>();

        if (filter.getFullNames() != null && !filter.getFullNames().isEmpty()){
            predicateList.add(createFullnamesPredicate(root, builder));
            query.distinct(true);
        }
        

        if(StringUtils.isNotEmpty(filter.getMainMail())){
            String mainMailExp ="%" + filter.getMainMail() + "%";
            predicateList.add(builder.like(builder.lower(root.<String>get("mainMail")), mainMailExp));
        }

        if(StringUtils.isNotEmpty(filter.getMainPhone())){
            String mainPhoneExp ="%" + filter.getMainPhone() + "%";
            predicateList.add(builder.like(builder.lower(root.<String>get("mainPhone")), mainPhoneExp));
        }

        if (filter.getTags() != null && !filter.getTags().isEmpty()) {
            predicateList.add(createTagsPredicate(root, builder));
            query.distinct(true);
        }

        if (filter.getJobTitles()!= null && !filter.getJobTitles().isEmpty()) {
            predicateList.add(createJobTitlePredicate(root, builder));
        }

        if (filter.getOfficesInCharge()!= null && !filter.getOfficesInCharge().isEmpty()) {
            predicateList.add(createOfficesInChargePredicate(root, builder));

        }

        if (filter.getCountries()!= null && !filter.getCountries().isEmpty()) {
            predicateList.add(createCountriesPredicate(root, builder));
            query.distinct(true);
        }

        if (filter.getCategories()!= null && !filter.getCategories().isEmpty()) {
            predicateList.add(createCategoryAndStatusPredicate(root,query, builder));
        }


        if (filter.getEmployerShortcuts()!= null && !filter.getEmployerShortcuts().isEmpty()) {
            predicateList.add(createEmployerShortCutsPredicate(root, builder));
        }

        if (filter.getContactOwnerShortcuts()!= null && !filter.getContactOwnerShortcuts().isEmpty()) {
            predicateList.add(createContactOwnerShortcutsPredicate(root, builder));
            query.distinct(true);
        }


        if (filter.getTypes()!= null && !filter.getTypes().isEmpty()) {
            predicateList.add(createTypesPredicate(root, builder));
        }
        
        Predicate canAccessContactEmployerOfTypeInvestor = createCanAccessContactEmployerOfTypeInvestor(root, query, builder);
        predicateList.add(canAccessContactEmployerOfTypeInvestor);
        
        predicateList.add(builder.equal(root.get("disabled"), false));
        query.distinct(false);
        return builder.and(predicateList.toArray(new Predicate[0]));
    }

    private Predicate createFullnamesPredicate(Root<Contact> root, CriteriaBuilder builder) {

        Expression<String> fullNameExpr = builder.lower(
                builder.concat(
                        builder.concat(root.get("firstName"), " "),
                        root.get("lastName")
                )
        );
        List<Predicate> predicates = new ArrayList<>();
        for (ContactNameModelDTO fullName : filter.getFullNames()) {
            if (fullName == null) continue;
            String exp =
                    (fullName.getFirstName() + " " + fullName.getLastName())
                            .toLowerCase()
                            .trim();


            predicates.add(builder.equal(fullNameExpr, exp));
        }
        return predicates.isEmpty()
                ? null
                : builder.or(predicates.toArray(new Predicate[0]));
    }

    private Predicate createTagsPredicate(Root<Contact> root, CriteriaBuilder builder) {

        Join<Contact, AfricinvestEntitySummary> tagsRoot = root.joinSet("tags");
        // Normalize filter: add # if missing, lowercase
        List<String> normalizedFilterTags = filter.getTags().stream()
                .map(tag -> tag.startsWith("#") ? tag.toLowerCase() : "#" + tag.toLowerCase())
                .collect(Collectors.toList());

        Expression<String> dbTagNormalized = builder.lower(tagsRoot.get("name"));

        return dbTagNormalized.in(normalizedFilterTags);
    }


    private Predicate createJobTitlePredicate(Root<Contact> root, CriteriaBuilder builder) {
        // Convert job value to lowercase for case-insensitive matching
        Join<Contact, Parameter> jobJoin = root.join("job");

        // Build predicates for each job title (case-insensitive, partial match)
        List<Predicate> jobPredicates = new ArrayList<>();
        for (String job : filter.getJobTitles()) {
            if (StringUtils.isNotBlank(job)) {
                jobPredicates.add(
                        builder.equal(
                                builder.lower(jobJoin.get("value")),
                                job.toLowerCase()
                        )
                );
            }
        }

        // Combine all job predicates with OR if any, otherwise return null
        if (!jobPredicates.isEmpty()) {
            return builder.or(jobPredicates.toArray(new Predicate[0]));
        }
        return null;
    }

    private Predicate createOfficesInChargePredicate(Root<Contact> root, CriteriaBuilder builder) {
        Join<Contact, Office> officeJoin = root.join("office");

        // Build predicates for each office name (case-insensitive, partial match)
        List<Predicate> officePredicates = new ArrayList<>();
        for (String office : filter.getOfficesInCharge()) {
            if (StringUtils.isNotBlank(office)) {
                officePredicates.add(
                        builder.equal(
                                builder.lower(officeJoin.get("officeName")),
                                 office.toLowerCase()
                        )
                );
            }
        }

        if (!officePredicates.isEmpty()) {
            // Combine all office predicates with OR
            return builder.or(officePredicates.toArray(new Predicate[0]));
        }
        return null;
    }


    private Predicate createCountriesPredicate(Root<Contact> root, CriteriaBuilder builder) {
        Join<Contact, Address> addressesJoin = root.join("addresses", JoinType.INNER);
        Join<Address, Country> countryJoin = builder.treat(addressesJoin.join("country"), Country.class);


        // Build predicates for each employer name (case-insensitive, partial match)
        List<Predicate> addressPredicates = new ArrayList<>();
        for (String address : filter.getCountries()) {
            if (StringUtils.isNotBlank(address)) {
                addressPredicates.add(
                        builder.like(
                                builder.lower(countryJoin.get("name")),
                                "%" + address.toLowerCase() + "%"
                        )
                );
            }
        }

        if (!addressPredicates.isEmpty()) {
            // Combine all country predicates with OR
            return builder.or(addressPredicates.toArray(new Predicate[0]));
        }
        return null;
    }

    private Predicate createEmployerShortCutsPredicate(Root<Contact> root, CriteriaBuilder builder) {

        Join<Contact, AfricinvestEntitySummary> employerShortcuts =root.join("employerShortcut", JoinType.LEFT);
        // Build predicates for each employer name (case-insensitive, partial match)
        List<Predicate> employerShortcutPredicates = new ArrayList<>();
        for (String employerShortcut : filter.getEmployerShortcuts()) {
            if (StringUtils.isNotBlank(employerShortcut)) {
                employerShortcutPredicates.add(
                        builder.like(
                                builder.lower(employerShortcuts.get("name")),
                                "%" + employerShortcut.toLowerCase() + "%"
                        )
                );
            }
        }

        if (!employerShortcutPredicates.isEmpty()) {
            // Combine all country predicates with OR
            return builder.or(employerShortcutPredicates.toArray(new Predicate[0]));
        }
        return null;
    }

    private Predicate createContactOwnerShortcutsPredicate(Root<Contact> root, CriteriaBuilder builder) {
        Join<Contact, AfricinvestEntitySummary> employerShortcuts =root.join("contactOwnerShortcut", JoinType.INNER);
        // Build predicates for each contact owner shortcut (case-insensitive, partial match)
        List<Predicate> contactOwnerShortcutPredicates = new ArrayList<>();
        for (String contactOwnerShortcut : filter.getContactOwnerShortcuts()) {
            if (StringUtils.isNotBlank(contactOwnerShortcut)) {
                contactOwnerShortcutPredicates.add(
                        builder.like(
                                builder.lower(employerShortcuts.get("name")),
                                "%" + contactOwnerShortcut.toLowerCase() + "%"
                        )
                );
            }
        }

        if (!contactOwnerShortcutPredicates.isEmpty()) {
            // Combine all country predicates with OR
            return builder.or(contactOwnerShortcutPredicates.toArray(new Predicate[0]));
        }
        return null;
    }


    private Predicate createCategoryAndStatusPredicate(Root<Contact> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
        List<Predicate> categoriesPredicates = new ArrayList<>();
        if (filter.getCategories() != null && !filter.getCategories().isEmpty()) {
            for (DynamicCategoryDto dynamicCategoryDto : filter.getCategories()) {
                if (dynamicCategoryDto.getCategory() != null && dynamicCategoryDto.getSubCategory() != null && !dynamicCategoryDto.getSubCategory()
                        .isEmpty()) {
                    categoriesPredicates.add(
                            hasSubCategoryInCategory(root, query, builder, dynamicCategoryDto.getSubCategory()));
                } else if (dynamicCategoryDto.getCategory() != null) {
                    categoriesPredicates.add(hasCategory(root, query, builder, dynamicCategoryDto.getCategory()));
                }
            }
        }
        if (!categoriesPredicates.isEmpty()) {
            Predicate categeoriesPredicate = builder.or(categoriesPredicates.toArray(new Predicate[0]));
            return categeoriesPredicate;
        }
        return null;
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
                                                     Set<String> subCategories) {
        Join<Contact, StaticCategory> categoryJoin = root.join("categories", JoinType.LEFT);
        Predicate staticPredicate = categoryJoin.join("subCategories", JoinType.LEFT).in(subCategories);

        Subquery<Long> subQuery = query.subquery(Long.class);
        Root<DynamicLink> dynamicLinkRoot = subQuery.from(DynamicLink.class);
        subQuery.select(dynamicLinkRoot.get("entitySummary").get("id"));

        subQuery.where(dynamicLinkRoot.get("linkSubType").in(subCategories));
        Predicate dynamicPredicate = root.get("id").in(subQuery);

        return builder.or(dynamicPredicate, staticPredicate);
    }

    private Predicate createTypesPredicate(Root<Contact> root, CriteriaBuilder builder) {

        List<String> statusList = new ArrayList<>();
        List<String> categoryInvestorTypeList = new ArrayList<>();
        List<String> categoryOtherTypeList = new ArrayList<>();

        // Precompute enum names for fast lookup
        Set<String> dealStatuses = Arrays.stream(CompanyDynamicStatusEnum.values())
                .map(Enum::name)
                .collect(Collectors.toSet());

        // Single iteration over filter types
        for (ParameterNameValueModelDTO type : filter.getTypes()) {

            String typeName = type.getSubType();

            if ("DEAL".equalsIgnoreCase(type.getType())) {
                statusList.add(typeName);
            }

            if ("INVESTOR".equalsIgnoreCase(type.getType())) {
                categoryInvestorTypeList.add(typeName);
            }

            if ("OTHER".equalsIgnoreCase(type.getType())) {
                categoryOtherTypeList.add(typeName);
            }
        }

        List<Predicate> predicateList = new ArrayList<>();

        if (!statusList.isEmpty()) {
            predicateList.add(
                    builder.and(
                            builder.equal(root.get("employerShortcut").get("category"), AfricinvestEntityCategoryEnum.DEAL),
                            root.get("employerShortcut").get("subType").in(statusList)
                    )
            );
        }

        if (!categoryInvestorTypeList.isEmpty()) {
            predicateList.add(
                    builder.and(
                            builder.equal(root.get("employerShortcut").get("category"), AfricinvestEntityCategoryEnum.INVESTOR),
                            root.get("employerShortcut").get("subType").in(categoryInvestorTypeList)
                    )
            );
        }

        if (!categoryOtherTypeList.isEmpty()) {
            predicateList.add(
                    builder.and(
                            builder.equal(root.get("employerShortcut").get("category"), AfricinvestEntityCategoryEnum.OTHER),
                            root.get("employerShortcut").get("subType").in(categoryOtherTypeList)
                    )
            );
        }

        return predicateList.isEmpty()
                ? null
                : builder.or(predicateList.toArray(new Predicate[0]));
    }

//

    // ─── Entry point ──────────────────────────────────────────────────────────────

    private Predicate createCanAccessContactEmployerOfTypeInvestor(
            Root<Contact> root, CriteriaQuery<?> query, CriteriaBuilder builder) {

        Join<AfricinvestEntitySummary, Contact>    employerShortcut =
                root.join("employerShortcut", JoinType.LEFT);
        Join<AfricinvestEntitySummary, Investor>   investor =
                employerShortcut.join("africinvestEntity", JoinType.LEFT);

        Predicate hasNoEmployer = builder.or(
                root.get("employee").isNull(),
                root.get("employerShortcut").isNull());

        Predicate employerIsInvestor = builder.equal(
                employerShortcut.<AfricinvestEntityEnumType>get("type"),
                AfricinvestEntityEnumType.INVESTOR);

        // ALLOW when: no employer  OR  employer is not an investor  OR  can access the investor
        return builder.or(
                hasNoEmployer,
                builder.not(employerIsInvestor),
                builder.and(employerIsInvestor,
                        createCanAccessInvestor(query, builder, investor, employerShortcut)));
    }

// ─── Investor-level gate ──────────────────────────────────────────────────────

    private Predicate createCanAccessInvestor(
            CriteriaQuery<?> query, CriteriaBuilder builder,
            Join<AfricinvestEntitySummary, Investor> investor,
            Join<AfricinvestEntitySummary, Contact>  employerShortcut) {

        Predicate isPublic  = isInvestorPublic (query, builder, investor);
        Predicate isPrivate = isInvestorPrivate(query, builder, investor);

        return builder.or(
                builder.and(isPublic,  createCanAccessPrivateInvestorPredicate (query, builder, employerShortcut)),
                builder.and(isPrivate, createCanAccessPublicInvestorPredicate(query, builder, employerShortcut)));
    }

// ─── Public investor ─────────────────────────────────────────────────────────

    /**
     * Public investor: accessible unless the current user is blacklisted on the
     * VIEW_CONTACTS configuration that covers this investor.
     */
    private Predicate createCanAccessPublicInvestorPredicate(
            CriteriaQuery<?> query, CriteriaBuilder builder,
            Join<AfricinvestEntitySummary, Contact> employerShortcut) {

        // Sub-select: investor ids reachable via a VIEW_CONTACTS config
        //             whose blacklist does NOT contain the current user.
        Subquery<Long> accessibleInvestors = buildViewContactsConfigSubquery(
                query, builder,
                (configRoot, investorId, cb) -> {
                    // blacklist check – user must NOT appear in blackListUsers
                    Subquery<Long> blacklist = query.subquery(Long.class);
                    Root<RoleBasedAccessConfiguration> blRoot =
                            blacklist.from(RoleBasedAccessConfiguration.class);
                    Join<RoleBasedAccessConfiguration, AIUser> blJoin =
                            blRoot.join("blackListUsers");
                    blacklist.select(blJoin.get("id"));
                    blacklist.where(cb.equal(configRoot.get("id"), blRoot.get("id")));

                    return cb.not(cb.literal(currentUser.getId()).in(blacklist));
                });

        return employerShortcut.get("id").in(accessibleInvestors);
    }

// ─── Private investor ────────────────────────────────────────────────────────

    /**
     * Private investor: accessible if the user is:
     *   1. super-admin, OR
     *   2. an owner of the investor, OR
     *   3. explicitly authorized via a role-based VIEW_CONTACTS config, OR
     *   4. the investor has no specific config at all (open by default).
     */
    private Predicate createCanAccessPrivateInvestorPredicate(
            CriteriaQuery<?> query, CriteriaBuilder builder,
            Join<AfricinvestEntitySummary, Contact> employerShortcut) {

        Subquery<Long> investorSubquery = query.subquery(Long.class);
        Root<Investor> investorRoot = investorSubquery.from(Investor.class);
        investorSubquery.select(investorRoot.get("id"));

        // 1. super-admin
        Predicate isSuperAdmin = createIsSuperAdminPredicate(query, builder);

        // 2. owner
        Join<Investor, AIUser> ownerJoin = investorRoot.join("investorOwners", JoinType.LEFT);
        Predicate isOwner = builder.equal(ownerJoin.get("id"), currentUser.getId());

        // 3. authorized via role config
        Subquery<Long> authorizedInvestors = buildViewContactsConfigSubquery(
                query, builder,
                (configRoot, investorId, cb) -> {
                    Subquery<Long> users =
                            generateAuthorizedUsersSubQuery(query, builder, configRoot, currentUser);
                    return cb.exists(users);
                });
        Predicate isAuthorized = investorRoot.get("id").in(authorizedInvestors);

        // 4. no config exists for this investor
        Predicate noConfig = createInvestorHasNoConfigPredicate(query, builder, investorRoot);

        investorSubquery.where(builder.or(isSuperAdmin, isOwner, isAuthorized, noConfig));

        return employerShortcut.get("id").in(investorSubquery);
    }

// ─── Helpers ─────────────────────────────────────────────────────────────────

    /** Returns a sub-select of investor ids covered by a VIEW_CONTACTS config
     *  that additionally satisfies the caller-supplied extra predicate. */
    private Subquery<Long> buildViewContactsConfigSubquery(
            CriteriaQuery<?> query, CriteriaBuilder builder,
            TriFunction<Root<RoleBasedAccessConfiguration>, Path<Long>, CriteriaBuilder, Predicate> extraPredicate) {

        Subquery<Long> sub = query.subquery(Long.class);
        Root<RoleBasedAccessConfiguration> configRoot = sub.from(RoleBasedAccessConfiguration.class);

        Predicate isViewContacts = builder.equal(
                configRoot.<OperationTypeEnum>get("operation"),
                OperationTypeEnum.VIEW_CONTACTS);

        Join<RoleBasedAccessConfiguration, DynamicRoleBasedAccessConfiguration> dynConfig =
                configRoot.join("relatedConfiguration", JoinType.LEFT);
        Join<DynamicRoleBasedAccessConfiguration, Investor> investorJoin =
                dynConfig.join("relatedTo");

        sub.select(investorJoin.get("id"));
        sub.where(builder.and(
                isViewContacts,
                extraPredicate.apply(configRoot, investorJoin.get("id"), builder)));
        return sub;
    }

    private Predicate isInvestorPublic(
            CriteriaQuery<?> query, CriteriaBuilder builder,
            Join<AfricinvestEntitySummary, Investor> investor) {

        Subquery<Long> sub = query.subquery(Long.class);
        Root<Investor> root = sub.from(Investor.class);
        sub.select(root.get("id"));
        sub.where(builder.and(
                builder.equal(root.get("id"), investor.get("id")),
                builder.isFalse(root.get("confidential"))));
        return builder.exists(sub);
    }

    private Predicate isInvestorPrivate(
            CriteriaQuery<?> query, CriteriaBuilder builder,
            Join<AfricinvestEntitySummary, Investor> investor) {

        Subquery<Long> sub = query.subquery(Long.class);
        Root<Investor> root = sub.from(Investor.class);
        sub.select(root.get("id"));
        sub.where(builder.and(
                builder.equal(root.get("id"), investor.get("id")),
                builder.isTrue(root.get("confidential"))));
        return builder.exists(sub);
    }

    private Predicate createIsSuperAdminPredicate(CriteriaQuery<?> query, CriteriaBuilder builder) {
        Subquery<Long> sub = query.subquery(Long.class);
        Root<AIUser> root = sub.from(AIUser.class);
        sub.select(root.get("id"));
        sub.where(builder.and(
                builder.equal(root.get("id"), currentUser.getId()),
                builder.isTrue(root.get("superAdmin"))));
        return builder.exists(sub);
    }

    /** True when no VIEW_CONTACTS role config references this investor at all. */
    private Predicate createInvestorHasNoConfigPredicate(
            CriteriaQuery<?> query, CriteriaBuilder builder, Root<Investor> investorRoot) {

        Subquery<Long> sub = buildViewContactsConfigSubquery(
                query, builder,
                (configRoot, investorId, cb) -> {
                    Subquery<Long> users =
                            generateEmptyRolesAuthorizedUsersSubQuery(query, builder, configRoot, currentUser);
                    return cb.exists(users);
                });

        return investorRoot.get("id").in(sub);
    }

}
