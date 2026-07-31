package com.africinvest.erp.repository.crm;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQueryWithBlackList;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.hibernate.envers.query.criteria.AuditDisjunction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.history.Revision;

@SuppressWarnings("unused")
@AllArgsConstructor
public class ContactRepositoryImpl implements ContactRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Lazy
  @Autowired
  private ContactRepository contactRepository;

  @Autowired
  private SessionBean sessionBean;

  @Override
  public ResultListWrapper<Contact> findContactCustom(String firstName, String lastName,
      List<Parameter> types,
      List<AfricinvestEntity> employedBy, List<Long> relatedTo, List<Long> locations,
      Pageable pageable,
      boolean isPageable) {

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Contact> query = criteriaBuilder.createQuery(Contact.class);
    query.distinct(true);
    Root<Contact> root = query.from(Contact.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    if (!types.isEmpty()) {
      criteria.add(
          root.get("employee").get("entitySubType").in(Parameter.getParametersAsString(types)));
    }
    if (!employedBy.isEmpty()) {
      criteria.add(root.get("employee").in(employedBy));
    }
    if (!relatedTo.isEmpty()) {
      Join<Contact, Activity> activities = root.join("activities");
      Join<Activity, AfricinvestEntity> relatedToRoot = activities.join("relatedTo");
      criteria.add(relatedToRoot.get("id").in(relatedTo));

    }
    if (!locations.isEmpty()) {
      Join<Contact, Location> countries = root.join("countries");
      criteria.add(countries.get("id").in(locations));
    }
    if (StringUtils.isNotEmpty(firstName)) {
      // criteria.add(root.get("firstName").in(firstName));
      Expression<String> firstNameExp = criteriaBuilder.literal((String) "%" + firstName + "%");
      criteria.add(criteriaBuilder.like(root.<String>get("firstName"), firstNameExp));
    }
    if (StringUtils.isNotEmpty(lastName)) {
      Expression<String> lastNameExp = criteriaBuilder.literal((String) "%" + lastName + "%");
      criteria.add(criteriaBuilder.like(root.<String>get("lastName"), lastNameExp));
      // criteria.add(root.get("lastName").in(lastName));
    }
    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<Contact> typedQuery = entityManager.createQuery(query);
    List<Contact> contacts;
    List<Contact> allResults = typedQuery.getResultList();
    Long count = (long) allResults.size();
    if (isPageable) {
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
      typedQuery.setMaxResults(pageable.getPageSize());
      contacts = typedQuery.getResultList();
    } else {
      contacts = allResults;
    }
    return new ResultListWrapper<>(count, contacts);
  }

  @Override
  public ResultListWrapper<Contact> findGlobalSearchContactByName(String word, AIUser currentUser) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Contact> query = criteriaBuilder.createQuery(Contact.class);
    Root<Contact> root = query.from(Contact.class);
    query.distinct(true);
    List<Predicate> criteria = new ArrayList<Predicate>();

    Predicate hasNoEmployer = criteriaBuilder.or(root.get("employee").isNull(),
        root.get("employerShortcut").isNull());

    Join<AfricinvestEntitySummary, Contact> employerShortcut = root.join("employerShortcut",
        JoinType.LEFT);
    Predicate employerIsInvestor = criteriaBuilder.equal(
        employerShortcut.<AfricinvestEntityEnumType>get("type"),
        AfricinvestEntityEnumType.INVESTOR);
    Predicate employerIsNotInvestor = criteriaBuilder
        .notEqual(employerShortcut.<AfricinvestEntityEnumType>get("type"),
            AfricinvestEntityEnumType.INVESTOR);

    Subquery<Long> investorSubquery = query.subquery(Long.class);
    Root<Investor> investorRoot = investorSubquery.from(Investor.class);
    investorSubquery.select(investorRoot.get("id"));
    Join<AIUser, Investor> investorOwner = investorRoot.join("investorOwners", JoinType.LEFT);
    Predicate ownerPredicate = criteriaBuilder.equal(investorOwner.get("id"), currentUser.getId());

    Subquery<RoleBasedAccessConfiguration> subqueryConfig = query.subquery(
        RoleBasedAccessConfiguration.class);
    Root<RoleBasedAccessConfiguration> configurationRoot = subqueryConfig.from(
        RoleBasedAccessConfiguration.class);

    Predicate configIsViewContactPredicate = criteriaBuilder
        .equal(configurationRoot.<OperationTypeEnum>get("operation"),
            OperationTypeEnum.VIEW_CONTACTS);
    Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> dynamicConfig = configurationRoot
        .join("relatedConfiguration", JoinType.LEFT);
    Join<Investor, DynamicRoleBasedAccessConfiguration> investorConfig = dynamicConfig.join(
        "relatedTo");
    Subquery<Long> userSubQuery = generateAuthorizedUsersSubQuery(query, criteriaBuilder,
        configurationRoot, currentUser);
    subqueryConfig.where(
        criteriaBuilder.and(configIsViewContactPredicate, criteriaBuilder.exists(userSubQuery)));
    subqueryConfig.select(investorConfig.get("id"));

    Subquery<RoleBasedAccessConfiguration> emptySubqueryConfig = getEmptyConfigs(
        query, criteriaBuilder);

    Predicate isSuperAdmin = createIsSuperAdminPredicate(currentUser, query, criteriaBuilder);

    investorSubquery.where(
        criteriaBuilder.or(isSuperAdmin, ownerPredicate,
            criteriaBuilder.in(investorRoot.get("id")).value(emptySubqueryConfig),
            criteriaBuilder.in(investorRoot.get("id")).value(subqueryConfig)));

    criteria.add(criteriaBuilder.or(hasNoEmployer,
        criteriaBuilder.and(criteriaBuilder.not(hasNoEmployer),
            criteriaBuilder.or(employerIsNotInvestor, criteriaBuilder.and(employerIsInvestor,
                criteriaBuilder.in(employerShortcut.get("id")).value(investorSubquery))))));

    if (StringUtils.isNotEmpty(word)) {
      Predicate firstNamePredicate = criteriaBuilder.like(root.<String>get("firstName"),
          "%" + word + "%");
      Predicate lastNamePredicate = criteriaBuilder.like(root.<String>get("lastName"),
          "%" + word + "%");
      criteria.add(criteriaBuilder.or(firstNamePredicate, lastNamePredicate));
    }
    criteria.add(criteriaBuilder.equal(root.get("disabled"), false));

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    TypedQuery<Contact> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    return new ResultListWrapper<Contact>(count, typedQuery.getResultList());
  }

  private Predicate createIsSuperAdminPredicate(AIUser currentUser, CriteriaQuery<Contact> query, CriteriaBuilder criteriaBuilder) {
    Subquery<Long> superAdminSubQuery = query.subquery(Long.class);
    Root<AIUser> superAdmin = superAdminSubQuery.from(AIUser.class);
    superAdminSubQuery.select(superAdmin.get("id"));
    Predicate idPredicate = criteriaBuilder.equal(superAdmin.get("id"), currentUser.getId());
    Predicate superAdminPredicate = criteriaBuilder.equal(superAdmin.get("superAdmin"),
        criteriaBuilder.literal(true));
    superAdminSubQuery.where(criteriaBuilder.and(idPredicate, superAdminPredicate));
    Predicate isSuperAdmin = criteriaBuilder.exists(superAdminSubQuery);
    return isSuperAdmin;
  }

  private Subquery<RoleBasedAccessConfiguration> getEmptyConfigs(CriteriaQuery<Contact> query,
      CriteriaBuilder criteriaBuilder) {
    Subquery<RoleBasedAccessConfiguration> emptySubqueryConfig = query.subquery(
        RoleBasedAccessConfiguration.class);
    Root<RoleBasedAccessConfiguration> emptyConfigurationRoot = emptySubqueryConfig
        .from(RoleBasedAccessConfiguration.class);

    Predicate emptyConfigIsViewContactPredicate = criteriaBuilder
        .equal(emptyConfigurationRoot.<OperationTypeEnum>get("operation"),
            OperationTypeEnum.VIEW_CONTACTS);
    Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> emptyDynamicConfig = emptyConfigurationRoot
        .join("relatedConfiguration", JoinType.LEFT);
    Join<Investor, DynamicRoleBasedAccessConfiguration> emptyInvestorConfig = emptyDynamicConfig.join(
        "relatedTo");
    Subquery<Long> emptyUserSubQuery = generateEmptyRolesAuthorizedUsersSubQueryWithBlackList(query,
        criteriaBuilder,
        emptyConfigurationRoot, sessionBean.getUser());
    emptySubqueryConfig.where(
        criteriaBuilder.and(emptyConfigIsViewContactPredicate,
            criteriaBuilder.exists(emptyUserSubQuery)));
    emptySubqueryConfig.select(emptyInvestorConfig.get("id"));
    return emptySubqueryConfig;
  }

  @Override
  public Page getRemovedContacts(int page, int itemPerPage) {
    List<Revision<Integer, Contact>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(Contact.class, false, true).addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      Contact contact = (Contact) obj[0];
      revisions.add(contactRepository.findRevision(contact.getId(), ri.getId()).get());
    }

    final Page result;
    if (revisions == null || revisions.isEmpty()) {
      result = new PageImpl<>(new ArrayList<Revision>(), PageRequest.of(page, itemPerPage),
          queryResultList.size());
    } else {
      List<?> userSubList = revisions.subList(itemPerPage * (page),
          itemPerPage * (page + 1) > (revisions.size()) ? revisions.size()
              : itemPerPage * (page + 1));
      result = new PageImpl<>(userSubList, PageRequest.of(page, itemPerPage), revisions.size());
    }
    return result;
  }

  public Contact findContactAtSpecificRevision(Long contactId, Integer revisionNumber) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Contact) auditReader.createQuery().forRevisionsOfEntity(Contact.class, true, false)
        .add(AuditEntity.id().eq(contactId))
        .add(AuditEntity.revisionNumber().le(revisionNumber))
        .addOrder(AuditEntity.revisionNumber().desc())
        .setMaxResults(1)
        .getSingleResult();
  }

  @Override
  public List findEntityContactsAtSpecificRevision(Long entityId,
      Integer revisionNumber) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(Contact.class, true, false)
        .add(AuditEntity.property("employee_id").eq(entityId))
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionNumber))
            .computeAggregationInInstanceContext())
        .getResultList();
  }

  private AuditQuery createQueryEntityKeyContactsAtSpecificRevision(Long entityId, Long companyId,
      Integer revisionNumber) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    // Retrieve the latest revisions of the Company entity with the specified companyId up to revisionNumber
    List<Company> keyContactCompanies = auditReader.createQuery()
        .forRevisionsOfEntity(Company.class, true, false)
        .add(AuditEntity.id().eq(companyId))
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionNumber))
            .computeAggregationInInstanceContext())
        .getResultList();

    // Collect IDs of contacts associated with the retrieved companies
    List<Long> contactIds = new ArrayList<>();
    for (Company company : keyContactCompanies) {
      Set<AfricinvestEntity> contacts = company.getContacts();
      for (AfricinvestEntity entity : contacts) {
        contactIds.add(entity.getId());
      }
    }
    // Create an AuditQuery for the Contact entity
    AuditQuery query = auditReader.createQuery().forRevisionsOfEntity(Contact.class, true, false);
    AuditDisjunction disjunction = AuditEntity.disjunction();
    // Add condition to query contacts with the collected IDs
    if (!contactIds.isEmpty()) {
      disjunction.add(AuditEntity.id().in(contactIds));
    }
    // Add condition to query contacts with the specified employee_id
    disjunction.add(AuditEntity.property("employee_id").eq(entityId));
    // Add the disjunction and get the latest revisions up to revisionNumber
    query.add(disjunction).add(AuditEntity.revisionNumber().maximize()
        .add(AuditEntity.revisionNumber().le(revisionNumber))
        .computeAggregationInInstanceContext());
    return query;
  }

  @Override
  public List findEntityKeyContactsAtSpecificRevision(Long entityId, Long companyId,
      Integer revisionNumber) {
    AuditQuery query = this.createQueryEntityKeyContactsAtSpecificRevision(entityId, companyId, revisionNumber);

    return query.getResultList();
  }


  public Long countKeyContactsAtSpecificRevision(Long entityId, Long companyId, Integer revisionId) {
    AuditQuery query = this.createQueryEntityKeyContactsAtSpecificRevision(entityId, companyId, revisionId);

    return (Long) query.addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  public Long countContactsAtSpecificRevision(
      Long parentEntityId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(Contact.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("employee_id").eq(parentEntityId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  private List<Contact> findContactsAtSpecificRevision(Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(Contact.class, true, false);
    q.add(
        AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext());
    return q.getResultList();
  }

  public List<Contact> findContactsByContactOwnerIdAtSpecificRevision(Long contactOwnerId, Integer revisionId) {
    List<Contact> contacts = findContactsAtSpecificRevision(revisionId).stream()
        .filter(contact -> contact.getContactOwnerShortcut().stream()
            .anyMatch(africinvestEntitySummary -> africinvestEntitySummary.getId().equals(contactOwnerId))
        ).collect(Collectors.toList());
    return contacts;
  }

  public List<Contact> findContactsByIntroducerIdAtSpecificRevision(Long introducerId, Integer revisionId) {
    List<Contact> contacts = findContactsAtSpecificRevision(revisionId).stream()
        .filter(contact -> contact.getIntroducers().stream()
            .anyMatch(africinvestEntitySummary -> africinvestEntitySummary.getId().equals(introducerId))
        ).collect(Collectors.toList());
    return contacts;
  }
}
