package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.crm.OtherCompanyRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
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
public class FundRaisingRepositoryImpl implements FundRaisingRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private FundRaisingRepository fundRaisingRepository;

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

  @Override
  public ResultListWrapper<FundRaising> findFundRaisingCustomFilter(List<String> names,
      List<String> nextActions,
      List<String> investors, List<String> probabilityOfClosing, List<String> status,
      List<String> sources,
      Pageable pageable) {

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<FundRaising> query = criteriaBuilder.createQuery(FundRaising.class);
    query.distinct(true);
    Root<FundRaising> root = query.from(FundRaising.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    if (!probabilityOfClosing.isEmpty()) {
      Join<FundRaising, Parameter> type = root.join("probabilityOfClosing");
      criteria.add(type.get("value").in(probabilityOfClosing));
    }
    if (!status.isEmpty()) {
      Join<FundRaising, Parameter> type = root.join("fundRaisingStatus");
      criteria.add(type.get("value").in(status));
    }

    if (!names.isEmpty()) {
      Join<FundRaising, Fund> fund = root.join("fundName");
      criteria.add(fund.get("name").in(names));
    }
    if (!nextActions.isEmpty()) {
      criteria.add(root.get("nextAction").in(nextActions));
    }
    if (!investors.isEmpty()) {
      Join<FundRaising, Investor> investor = root.join("investor");
      criteria.add(investor.get("institutionName").in(investors));
    }
    if (!sources.isEmpty()) {
      for (String entity : sources) {
        List<Long> relatedEntity = contactRepo.findParticipants(entity);
        relatedEntity.addAll(companyRepo.findCompanies(entity));
        relatedEntity.addAll(otherCompanyRepo.findOtherCompanies(entity));
        relatedEntity.addAll(fundRepo.findFunds(entity));
        relatedEntity.addAll(investorRepo.findInvestors(entity));
        if (!relatedEntity.isEmpty()) {
          Join<FundRaising, AfricinvestEntity> related = root.join("source");
          criteria.add(related.get("id").in(relatedEntity));
        }
      }
    }

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<FundRaising> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    typedQuery.setMaxResults(pageable.getPageSize());
    typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    return new ResultListWrapper<FundRaising>(count, typedQuery.getResultList());
  }

  @Override
  public ResultListWrapper<FundRaising> findFundRaisingCustom(List<Long> funds,
      List<Parameter> status,
      List<Long> investors, List<Parameter> temperature, Pageable pageable, boolean isPageable) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<FundRaising> query = criteriaBuilder.createQuery(FundRaising.class);
    query.distinct(true);
    Root<FundRaising> root = query.from(FundRaising.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    if (!funds.isEmpty()) {
      Join<FundRaising, Fund> fundName = root.join("fundName");
      criteria.add(fundName.get("id").in(funds));
    }
    if (!status.isEmpty()) {
      Join<FundRaising, Parameter> type = root.join("fundRaisingStatus");
      criteria.add(type.in(status));
    }
    if (!temperature.isEmpty()) {
      Join<FundRaising, Parameter> type = root.join("temperature");
      criteria.add(type.in(temperature));
    }
    if (!investors.isEmpty()) {
      Join<FundRaising, Investor> investor = root.join("investor");
      criteria.add(investor.get("id").in(investors));
    }
    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<FundRaising> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    if (isPageable) {
      typedQuery.setMaxResults(pageable.getPageSize());
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    }
    return new ResultListWrapper<FundRaising>(count, typedQuery.getResultList());
  }

  @Override
  public Page getRemovedFundRaisings(int page, int itemPerPage) {
    List<Revision<Integer, FundRaising>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(FundRaising.class, false, true).addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      FundRaising fundRaising = (FundRaising) obj[0];
      revisions.add(fundRaisingRepository.findRevision(fundRaising.getId(), ri.getId()).get());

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

  public List findInvestorFundRaisingPageAtSpecificRevision(Long investorId,
      Integer revisionId, PageRequest page) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FundRaising.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("investor_id").eq(investorId))
        .setFirstResult((int) page.getOffset()).
        setMaxResults(page.getPageSize())
        .getResultList();
  }

  public List findInvestorVehicleFundRaisingPageAtSpecificRevision(Long investorVehicleId,
      Integer revisionId, PageRequest page) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FundRaising.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("investorVehicle_id").eq(investorVehicleId))
        .setFirstResult((int) page.getOffset()).
        setMaxResults(page.getPageSize())
        .getResultList();
  }

  public Long countInvestorFundRaisingAtSpecificRevision(
      Long parentEntityId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery().forRevisionsOfEntity(FundRaising.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("investor_id").eq(parentEntityId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  public List findFundRaisingPageAtSpecificRevision(Long investorId,
      Integer revisionId, PageRequest page) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FundRaising.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("fundName_id").eq(investorId))
        .setFirstResult((int) page.getOffset()).
        setMaxResults(page.getPageSize())
        .getResultList();
  }

  public Long countFundRaisingAtSpecificRevision(
      Long parentEntityId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery().forRevisionsOfEntity(FundRaising.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fundName_id").eq(parentEntityId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }


}
