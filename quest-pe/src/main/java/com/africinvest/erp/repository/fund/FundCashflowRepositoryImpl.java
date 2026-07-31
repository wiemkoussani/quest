package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.enumerations.CashflowInstrumentEnum;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.Collection;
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
public class FundCashflowRepositoryImpl implements FundCashflowRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private FundCashflowRepository fundCashflowRepository;

  @Override
  public ResultListWrapper<FundCashflow> findFundCashflowCustom(List<Long> funds,
      List<InvestementCashflowType> transactionNature, List<Long> companies, Date startDate,
      Date endDate,
      boolean lastValuation,
      Pageable pageable, boolean isPageable) {

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<FundCashflow> query = criteriaBuilder.createQuery(FundCashflow.class);
    query.distinct(true);
    Root<FundCashflow> root = query.from(FundCashflow.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    /*
     * subquery to select all the id of investor cashflowType that have a valuation
     * type
     */
    Subquery<Long> subqueryType = query.subquery(Long.class);
    Root<InvestementCashflowType> investorCashflowTypeRoot = subqueryType.from(
        InvestementCashflowType.class);
    subqueryType.select(investorCashflowTypeRoot.<Long>get("id"));
    subqueryType.where(
        criteriaBuilder.and(
            criteriaBuilder.equal(investorCashflowTypeRoot.<InvestementCashflowType>get("type"),
                CashflowTypeEnum.VALUATION)),
        criteriaBuilder.equal(investorCashflowTypeRoot.get("active"),
            criteriaBuilder.literal(true)));

    /* subquery to select all the last dates of the valuations */
    Subquery<Date> subqueryDate = query.subquery(Date.class);
    Root<FundCashflow> rootSubquery = subqueryDate.from(FundCashflow.class);
    Expression<Date> max = criteriaBuilder.greatest(rootSubquery.<Date>get("date"));
    subqueryDate.select(max);
    subqueryDate.groupBy(rootSubquery.get("fund"), rootSubquery.get("company"));
    subqueryDate.where(
        criteriaBuilder.and(criteriaBuilder.equal(rootSubquery.get("fund"), root.get("fund")),
            criteriaBuilder.equal(rootSubquery.get("company"), root.get("company"))),
        criteriaBuilder.in(rootSubquery.get("transactionNature").get("id")).value(subqueryType));

    if (!funds.isEmpty()) {
      Join<FundCashflow, Fund> fund = root.join("fund");
      criteria.add(fund.get("id").in(funds));
    }
    if (!companies.isEmpty()) {
      Join<FundCashflow, Company> company = root.join("company");
      criteria.add(company.get("id").in(companies));
    }
    if (!transactionNature.isEmpty()) {
      Join<FundCashflow, InvestementCashflowType> transaction = root.join("transactionNature");
      criteria.add(transaction.in(transactionNature));
    }

    if (startDate != null) {
      criteria.add(criteriaBuilder.greaterThanOrEqualTo(root.<Date>get("date"), startDate));
    }
    if (endDate != null) {
      criteria.add(criteriaBuilder.lessThanOrEqualTo(root.<Date>get("date"), endDate));
    }
    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    if (lastValuation) {
      Predicate entityNotHavingValuationType = criteriaBuilder
          .not(criteriaBuilder.in(root.get("transactionNature").get("id")).value(subqueryType));
      Predicate entitywithValuationType = criteriaBuilder.in(
              root.get("transactionNature").get("id"))
          .value(subqueryType);
      Predicate entityUpToDate = criteriaBuilder.in(root.<Date>get("date")).value(subqueryDate);
      Predicate entityHavingValuationTypeUpToDate = criteriaBuilder.and(entityUpToDate,
          entitywithValuationType);
      Predicate resultValuationFilter = criteriaBuilder.or(entityHavingValuationTypeUpToDate,
          entityNotHavingValuationType);
      predicates.add(resultValuationFilter);
    }

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("date")));
    TypedQuery<FundCashflow> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    if (isPageable) {
      typedQuery.setMaxResults(pageable.getPageSize());
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    }
    return new ResultListWrapper<FundCashflow>(count, typedQuery.getResultList());
  }

  @Override
  public ResultListWrapper<FundCashflow> findLastValuationCashflowsByInstrument(List<Long> funds,
      List<Long> companies, Date endDate, CashflowInstrumentEnum cashflowInstrument) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<FundCashflow> query = criteriaBuilder.createQuery(FundCashflow.class);
    Root<FundCashflow> root = query.from(FundCashflow.class);
    List<Predicate> criteria = new ArrayList<Predicate>();
    List<Predicate> lastValuationPredicates = new ArrayList<Predicate>();

    Subquery<Date> subqueryDate = query.subquery(Date.class);
    Root<FundCashflow> rootSubquery = subqueryDate.from(FundCashflow.class);
    Expression<Date> max = criteriaBuilder.greatest(rootSubquery.<Date>get("date"));
    subqueryDate.select(max);

    Join<FundCashflow, InvestementCashflowType> transaction = root.join("transactionNature");
    criteria.add(
        criteriaBuilder.equal(transaction.get("type"),
            criteriaBuilder.literal(CashflowTypeEnum.VALUATION)));
    criteria.add(criteriaBuilder.equal(transaction.get("instrument"),
        criteriaBuilder.literal(cashflowInstrument)));

    if (!funds.isEmpty()) {
      Join<FundCashflow, Fund> fund = root.join("fund");
      criteria.add(fund.get("id").in(funds));
      lastValuationPredicates.add(rootSubquery.get("fund").get("id").in(funds));
    }
    if (!companies.isEmpty()) {
      Join<FundCashflow, Company> company = root.join("company");
      criteria.add(company.get("id").in(companies));
      lastValuationPredicates.add(rootSubquery.get("company").get("id").in(companies));
    }
    if (endDate != null) {
      lastValuationPredicates.add(
          criteriaBuilder.lessThanOrEqualTo(rootSubquery.<Date>get("date"), endDate));
    }

    subqueryDate.where(
        criteriaBuilder.and(
            lastValuationPredicates.toArray(new Predicate[lastValuationPredicates.size()])),
        criteriaBuilder.equal(rootSubquery.get("transactionNature").get("type"),
            criteriaBuilder.literal(CashflowTypeEnum.VALUATION)),
        criteriaBuilder.equal(rootSubquery.get("transactionNature").get("instrument"),
            criteriaBuilder.literal(cashflowInstrument)));
    Predicate valuationPredicate = criteriaBuilder.in(root.<Date>get("date")).value(subqueryDate);

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);
    predicates.add(valuationPredicate);
    query.where(predicates.toArray(new Predicate[predicates.size()]));
    query.orderBy(criteriaBuilder.desc(root.get("date")));
    TypedQuery<FundCashflow> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    return new ResultListWrapper<FundCashflow>(count, typedQuery.getResultList());
  }

  private Page getRemovedCashflows(int page, int itemPerPage, boolean isValuation) {
    List<Revision<Integer, FundCashflow>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(FundCashflow.class, false, true).addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      FundCashflow fundCashflow = (FundCashflow) obj[0];
      if (isValuation) {
        if (fundCashflow.getTransactionNature().getType().toString().equals("VALUATION")
            && fundCashflow.getTransactionNature().isActive()) {
          revisions.add(fundCashflowRepository.findLastChangeRevision(fundCashflow.getId()).get());
        }

      } else {
        if ((!fundCashflow.getTransactionNature().getType().toString().equals("VALUATION"))
            && fundCashflow.getTransactionNature().isActive()) {
          revisions.add(fundCashflowRepository.findLastChangeRevision(fundCashflow.getId()).get());
        }
      }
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

  @Override
  public Page getRemovedValuationCashflows(int page, int itemPerPage) {
    return getRemovedCashflows(page, itemPerPage, true);
  }

  @Override
  public Page getRemovedNonValuationCashflows(int page, int itemPerPage) {
    return getRemovedCashflows(page, itemPerPage, false);
  }


  public List<FundCashflow> findValuationPageAtSpecificRevision(Long fundId, Long companyId,
      Integer revisionId,
      int page, int itemPerPage) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    Pageable pageable = PageRequest.of(page - 1, itemPerPage);
    Collection<CashflowTypeEnum> collection = List.of(
        new CashflowTypeEnum[]{CashflowTypeEnum.VALUATION});
    List<Long> ids = findCashflowTypesAtSpecificRevision(revisionId, collection);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FundCashflow.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.and(AuditEntity.property("transactionNature_id").in(ids),
                AuditEntity.and(AuditEntity.property("fund_id").eq(fundId),
                    AuditEntity.property("company_id").eq(companyId)))))
        .setFirstResult((int) pageable.getOffset()).
        setMaxResults(pageable.getPageSize())
        .getResultList();
  }

  public Long countValuationAtSpecificRevision(Long fundId, Long companyId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    Collection<CashflowTypeEnum> collection = List.of(
        new CashflowTypeEnum[]{CashflowTypeEnum.VALUATION});
    List<Long> ids = findCashflowTypesAtSpecificRevision(revisionId, collection);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(FundCashflow.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.and(AuditEntity.property("transactionNature_id").in(ids),
                AuditEntity.and(AuditEntity.property("fund_id").eq(fundId),
                    AuditEntity.property("company_id").eq(companyId)))))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  public List<FundCashflow> findDealCashflowPageAtSpecificRevision(Long fundId, Long companyId,
      Integer revisionId,
      int page, int itemPerPage) {
    Pageable pageable = PageRequest.of(page - 1, itemPerPage);
    Collection<CashflowTypeEnum> collection = List.of(
        new CashflowTypeEnum[]{CashflowTypeEnum.INVESTMENT, CashflowTypeEnum.CURRENT_PROCEEDS,
            CashflowTypeEnum.DIVESTMENT});
    List<Long> ids = findCashflowTypesAtSpecificRevision(revisionId, collection);
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FundCashflow.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.and(AuditEntity.property("transactionNature_id").in(ids),
                AuditEntity.and(AuditEntity.property("fund_id").eq(fundId),
                    AuditEntity.property("company_id").eq(companyId)))))
        .setFirstResult((int) pageable.getOffset()).
        setMaxResults(pageable.getPageSize())
        .getResultList();
  }

  public Long countDealCashflowAtSpecificRevision(Long fundId, Long companyId,
      Integer revisionId) {
    Collection<CashflowTypeEnum> collection = List.of(
        new CashflowTypeEnum[]{CashflowTypeEnum.INVESTMENT, CashflowTypeEnum.CURRENT_PROCEEDS,
            CashflowTypeEnum.DIVESTMENT});
    List<Long> ids = findCashflowTypesAtSpecificRevision(revisionId, collection);
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(FundCashflow.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.and(AuditEntity.property("transactionNature_id").in(ids),
                AuditEntity.and(AuditEntity.property("fund_id").eq(fundId),
                    AuditEntity.property("company_id").eq(companyId)))))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  public List<FundCashflow> findFundCashflowPageAtSpecificRevision(Long fundId,
      Integer revisionId,
      int page, int itemPerPage) {
    Pageable pageable = PageRequest.of(page - 1, itemPerPage);
    Collection<CashflowTypeEnum> collection = List.of(
        new CashflowTypeEnum[]{CashflowTypeEnum.INVESTMENT, CashflowTypeEnum.CURRENT_PROCEEDS,
            CashflowTypeEnum.DIVESTMENT});
    List<Long> ids = findCashflowTypesAtSpecificRevision(revisionId, collection);
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FundCashflow.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.and(AuditEntity.property("transactionNature_id").in(ids),
                AuditEntity.property("fund_id").eq(fundId))))
        .setFirstResult((int) pageable.getOffset()).
        setMaxResults(pageable.getPageSize())
        .getResultList();
  }

  public Long countFundCashflowAtSpecificRevision(Long fundId,
      Integer revisionId) {
    Collection<CashflowTypeEnum> collection = List.of(
        new CashflowTypeEnum[]{CashflowTypeEnum.INVESTMENT, CashflowTypeEnum.CURRENT_PROCEEDS,
            CashflowTypeEnum.DIVESTMENT});
    List<Long> ids = findCashflowTypesAtSpecificRevision(revisionId, collection);
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(FundCashflow.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.and(AuditEntity.property("transactionNature_id").in(ids),
                AuditEntity.property("fund_id").eq(fundId))))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  private List<Long> findCashflowTypesAtSpecificRevision(Integer revisionId,
      Collection collection) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    List types = auditReader.createQuery()
        .forRevisionsOfEntity(InvestementCashflowType.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("type").in(collection)))
        .getResultList();
    List<Long> ids = new ArrayList<>();
    for (Object investementCashflowType : types) {
      ids.add(((InvestementCashflowType) investementCashflowType).getId());
    }
    return ids;
  }

}
