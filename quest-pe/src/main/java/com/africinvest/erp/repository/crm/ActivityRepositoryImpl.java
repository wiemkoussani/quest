package com.africinvest.erp.repository.crm;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.Email;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.history.Revision;

@SuppressWarnings("unused")
public class ActivityRepositoryImpl implements ActivityRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private ContactRepository contactRepo;

  @Autowired
  private FundRepository fundRepo;

  @Autowired
  private InvestorRepository investorRepo;

  @Autowired
  private CompanyRepository companyRepo;

  @Autowired
  private OtherCompanyRepository otherCompanyRepo;

  @Autowired
  private ActivityRepository activityRepository;

  @Override
  public ResultListWrapper<Activity> findActivityCustomFilter(List<String> externalParticipant,
      List<String> relatedTo, List<String> types, List<String> subjects, List<String> notes,
      Date startDate,
      Date endDate, Pageable pageable) {

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Activity> query = criteriaBuilder.createQuery(Activity.class);
    query.distinct(true);
    Root<Activity> root = query.from(Activity.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    if (!types.isEmpty()) {
      Join<Activity, Parameter> type = root.join("type");
      criteria.add(type.get("value").in(types));
    }

    if (!subjects.isEmpty()) {
      criteria.add(root.get("subject").in(subjects));
    }
    if (!notes.isEmpty()) {
      criteria.add(root.get("notes").in(notes));
    }
    if (startDate != null) {
      criteria.add(
          criteriaBuilder.greaterThanOrEqualTo(root.<Date>get("introducedDate"), startDate));
    }
    if (endDate != null) {
      criteria.add(criteriaBuilder.lessThanOrEqualTo(root.<Date>get("introducedDate"), endDate));
    }
    if (!externalParticipant.isEmpty()) {
      for (String contact : externalParticipant) {
        List<Long> contacts = contactRepo.findParticipants(contact);
        if (!contacts.isEmpty()) {
          Join<Activity, Email> email = root.join("participants");
          Join<Email, Contact> mailOwner = email.join("mailOwner");
          criteria.add(mailOwner.get("id").in(contacts));
        }
      }
    }
    if (!relatedTo.isEmpty()) {
      for (String entity : relatedTo) {
        List<Long> relatedEntity = contactRepo.findParticipants(entity);
        relatedEntity.addAll(companyRepo.findCompanies(entity));
        relatedEntity.addAll(otherCompanyRepo.findOtherCompanies(entity));
        relatedEntity.addAll(fundRepo.findFunds(entity));
        relatedEntity.addAll(investorRepo.findInvestors(entity));
        if (!relatedEntity.isEmpty()) {
          Join<Activity, AfricinvestEntity> related = root.join("relatedTo");
          criteria.add(related.get("id").in(relatedEntity));
        }
      }
    }

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<Activity> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    typedQuery.setMaxResults(pageable.getPageSize());
    typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    return new ResultListWrapper<Activity>(count, typedQuery.getResultList());
  }

  @Override
  public ResultListWrapper<Activity> findFundRaisingActivityFilter(List<Long> investors,
      List<Long> funds, Date date,
      Pageable pageable) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Activity> query = criteriaBuilder.createQuery(Activity.class);
    query.distinct(true);
    Root<Activity> root = query.from(Activity.class);
    List<Predicate> criteria = new ArrayList<Predicate>();
    List<Date> dates = new ArrayList<Date>();
    if (!investors.isEmpty()) {
      Join<Activity, AfricinvestEntity> investor = root.join("relatedTo");
      criteria.add(investor.get("id").in(investors));
    }
    if (!funds.isEmpty()) {
      Join<Activity, AfricinvestEntity> fund = root.join("relatedTo");
      criteria.add(fund.get("id").in(funds));
    }
    if (date != null) {
      criteria.add(criteriaBuilder.equal(root.get("introducedDate").as(java.sql.Date.class), date));

    }

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);
    predicates.add(criteriaBuilder.isTrue(root.get("fundRaising").as(Boolean.class)));

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<Activity> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    typedQuery.setMaxResults(pageable.getPageSize());
    typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    return new ResultListWrapper<Activity>(count, typedQuery.getResultList());
  }

  @Override
  public Page getRemovedActivities(int page, int itemPerPage) {
    List<Revision<Integer, Activity>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(Activity.class, false, true).addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      Activity activity = (Activity) obj[0];
      revisions.add(activityRepository.findRevision(activity.getId(), ri.getId()).get());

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
}
