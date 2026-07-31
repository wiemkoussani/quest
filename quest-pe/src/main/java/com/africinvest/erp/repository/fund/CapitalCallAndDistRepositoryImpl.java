package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.InvestorCashflowType;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.CapitalCallAndDistFilter;
import com.africinvest.erp.enumerations.InvestorCashflowTypeEnum;
import com.africinvest.utils.constants.RegexConstants;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.Arrays;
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
public class CapitalCallAndDistRepositoryImpl implements CapitalCallAndDistRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;
  @Autowired
  private CapitalCallAndDistRepository capitalCallAndDistRepository;

  @SuppressWarnings("unchecked")
  @Override
  public ResultListWrapper<CapitalCallAndDist> findCapitalCallAndDistCustom(
      CapitalCallAndDistFilter capitalCallAndDistFilter, List<Long> investors, List<Long> funds,
      List<Long> typesCashflow, String searchTerm, Pageable pageable, boolean isPageable) {
    CriteriaQuery<CapitalCallAndDist> query = getCapitalCallAndDistCustomQuery(
        capitalCallAndDistFilter, investors, funds, typesCashflow, searchTerm);
    TypedQuery<CapitalCallAndDist> typedQuery = entityManager.createQuery(query);
    List<Long> ids = new ArrayList<Long>();
    List<CapitalCallAndDist> capitalCallAndDists = new ArrayList<CapitalCallAndDist>();
    for (CapitalCallAndDist capitalCallAndDist : typedQuery.getResultList()) {
      if (!ids.contains(capitalCallAndDist.getId())) {
        ids.add(capitalCallAndDist.getId());
        capitalCallAndDists.add(capitalCallAndDist);
      }
    }

    Long count = Long.valueOf(capitalCallAndDists.size());
    if (isPageable) {
      typedQuery.setMaxResults(pageable.getPageSize());
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
      ids = new ArrayList<Long>();
      capitalCallAndDists = new ArrayList<CapitalCallAndDist>();
      for (CapitalCallAndDist capitalCallAndDist : typedQuery.getResultList()) {
        if (!ids.contains(capitalCallAndDist.getId())) {
          ids.add(capitalCallAndDist.getId());
          capitalCallAndDists.add(capitalCallAndDist);
        }
      }
    }
    return new ResultListWrapper<CapitalCallAndDist>(count, capitalCallAndDists);
  }

  public CriteriaQuery<CapitalCallAndDist> getCapitalCallAndDistCustomQuery(CapitalCallAndDistFilter capitalCallAndDistFilter,
      List<Long> investors, List<Long> funds, List<Long> typesCashflow, String searchTerm) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<CapitalCallAndDist> query = criteriaBuilder.createQuery(CapitalCallAndDist.class);
    query.distinct(true);
    Root<CapitalCallAndDist> root = query.from(CapitalCallAndDist.class);

    /*
     * subquery to select all the id of investor cashflowType that have a valuation
     * type
     */
    Subquery<Long> subqueryType = selectInvestorCashflowTypeResidualValue(query, criteriaBuilder);

    /* subquery to select all the last update of the residual value */
    Subquery<Date> subqueryDate = getMaxCapitalCallAndDistDateByTypeCashflow(query, criteriaBuilder, root, subqueryType);
    List<Predicate> criteria = new ArrayList<Predicate>();
    if (capitalCallAndDistFilter.getEndDate() != null) {
      criteria.add(criteriaBuilder.lessThanOrEqualTo(root.get("date"),
          (Comparable) capitalCallAndDistFilter.getEndDate()));
    }
    if (capitalCallAndDistFilter.getStartDate() != null) {
      criteria.add(criteriaBuilder.greaterThanOrEqualTo(root.get("date"),
          (Comparable) capitalCallAndDistFilter.getStartDate()));
    }
    if (!investors.isEmpty()) {
      criteria.add(root.get("investor").in(investors));
    }
    if (!funds.isEmpty()) {
      criteria.add(root.get("fund").in(funds));
    }
    if (!typesCashflow.isEmpty()) {
      criteria.add(root.get("typeCashflow").in(typesCashflow));
    }

    Predicate searchPredicateList = getSearchTermPredicate(searchTerm, criteriaBuilder, root);

    criteria.add(searchPredicateList);
    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    if (capitalCallAndDistFilter.getLastResidualValue()) {
      Predicate entityNotHavingResudualType = criteriaBuilder
          .not(criteriaBuilder.in(root.get("typeCashflow").get("id")).value(subqueryType));
      Predicate entitywithResudualType = criteriaBuilder.in(root.get("typeCashflow").get("id"))
          .value(subqueryType);
      Predicate entityUpToDate = criteriaBuilder.in(root.<Date>get("date")).value(subqueryDate);
      Predicate entityHavingResudualTypeUpToDate = criteriaBuilder.and(entityUpToDate,
          entitywithResudualType);
      Predicate resultResudualFilter = criteriaBuilder.or(entityHavingResudualTypeUpToDate,
          entityNotHavingResudualType);
      predicates.add(resultResudualFilter);
    }

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("date")));
    return query;
  }

  public Predicate getSearchTermPredicate(String searchTerm, CriteriaBuilder criteriaBuilder, Root<CapitalCallAndDist> root) {
    searchTerm = "%" + searchTerm + "%";
    String finalSearchTerm = searchTerm;
    Predicate searchPredicateList = criteriaBuilder.or(
        criteriaBuilder.like(root.get("typeCashflow").get("type").as(String.class),
            finalSearchTerm),
        criteriaBuilder.like(root.get("investor").get("shortName").as(String.class),
            finalSearchTerm),
        criteriaBuilder.like(root.get("description").as(String.class), finalSearchTerm));
    return searchPredicateList;
  }

  public Subquery<Date> getMaxCapitalCallAndDistDateByTypeCashflow(CriteriaQuery<CapitalCallAndDist> query, CriteriaBuilder criteriaBuilder,
      Root<CapitalCallAndDist> root, Subquery<Long> typeCashflowIds) {
    Subquery<Date> subqueryDate = query.subquery(Date.class);
    Root<CapitalCallAndDist> rootSubquery = subqueryDate.from(CapitalCallAndDist.class);
    Expression<Date> max = criteriaBuilder.greatest(rootSubquery.<Date>get("date"));
    subqueryDate.select(max);
    subqueryDate.groupBy(rootSubquery.get("fund"), rootSubquery.get("investor"));
    subqueryDate.where(
        criteriaBuilder.and(criteriaBuilder.equal(rootSubquery.get("fund"), root.get("fund")),
            criteriaBuilder.equal(rootSubquery.get("investor"), root.get("investor"))),
        criteriaBuilder.in(rootSubquery.get("typeCashflow").get("id")).value(typeCashflowIds));
    return subqueryDate;
  }

  public Subquery<Long> selectInvestorCashflowTypeResidualValue(CriteriaQuery<CapitalCallAndDist> query, CriteriaBuilder criteriaBuilder) {
    Subquery<Long> subqueryType = query.subquery(Long.class);
    Root<InvestorCashflowType> investorCashflowTypeRoot = subqueryType.from(
        InvestorCashflowType.class);
    subqueryType.select(investorCashflowTypeRoot.<Long>get("id"));
    subqueryType.where(
        criteriaBuilder.equal(investorCashflowTypeRoot.<InvestorCashflowTypeEnum>get("type"),
            InvestorCashflowTypeEnum.RESIDUAL_VALUE));
    return subqueryType;
  }

  @Override
  public ResultListWrapper<CapitalCallAndDist> findLastResidualValueCapitalCallAndDist(
      List<Long> investors,
      List<Long> funds, Date endDate) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<CapitalCallAndDist> query = criteriaBuilder.createQuery(CapitalCallAndDist.class);
    Root<CapitalCallAndDist> root = query.from(CapitalCallAndDist.class);
    List<Predicate> criteria = new ArrayList<Predicate>();
    List<Predicate> RVPredicates = new ArrayList<Predicate>();

    Subquery<Date> subqueryDate = query.subquery(Date.class);
    Root<CapitalCallAndDist> rootSubquery = subqueryDate.from(CapitalCallAndDist.class);
    Expression<Date> max = criteriaBuilder.greatest(rootSubquery.<Date>get("date"));
    subqueryDate.select(max);

    Join<CapitalCallAndDist, InvestorCashflowType> transaction = root.join("typeCashflow");
    criteria.add(criteriaBuilder.equal(transaction.get("type"),
        criteriaBuilder.literal(InvestorCashflowTypeEnum.RESIDUAL_VALUE)));

    if (!funds.isEmpty()) {
      Join<CapitalCallAndDist, Fund> fund = root.join("fund");
      criteria.add(fund.get("id").in(funds));
      RVPredicates.add(rootSubquery.get("fund").get("id").in(funds));
    }
    if (!investors.isEmpty()) {
      Join<CapitalCallAndDist, Investor> investor = root.join("investor");
      criteria.add(investor.get("id").in(investors));
      RVPredicates.add(rootSubquery.get("investor").get("id").in(investors));
    }
    if (endDate != null) {
      RVPredicates.add(criteriaBuilder.lessThanOrEqualTo(rootSubquery.<Date>get("date"), endDate));
    }

    subqueryDate.where(
        criteriaBuilder.and(RVPredicates.toArray(new Predicate[RVPredicates.size()])),
        criteriaBuilder.equal(rootSubquery.get("typeCashflow").get("type"),
            criteriaBuilder.literal(InvestorCashflowTypeEnum.RESIDUAL_VALUE)));
    Predicate valuationPredicate = criteriaBuilder.in(root.<Date>get("date")).value(subqueryDate);

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);
    predicates.add(valuationPredicate);
    query.where(predicates.toArray(new Predicate[predicates.size()]));
    query.orderBy(criteriaBuilder.desc(root.get("date")));
    TypedQuery<CapitalCallAndDist> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    return new ResultListWrapper<CapitalCallAndDist>(count, typedQuery.getResultList());
  }

  private Path<CapitalCallAndDist> getPath(Root<CapitalCallAndDist> root, String field) {
    Path<CapitalCallAndDist> path = root;
    List<String> parts = new ArrayList<>(Arrays.asList(field.split(RegexConstants.DOT_SPLIT)));
    if (field.contains(".")) {
      int size = parts.size();
      Join<?, CapitalCallAndDist> finalJoin = root.join(parts.get(0), JoinType.LEFT);
      for (int i = 1; i < size - 1; i++) {
        finalJoin = finalJoin.join(parts.get(i), JoinType.LEFT);
      }
      path = finalJoin.get(parts.get(size - 1));
    } else {
      for (String part : parts) {
        path = path.get(part);
      }
    }
    return path;
  }

  @Override
  public Page getRemovedCapitalCalls(int page, int itemPerPage) {
    List<Revision<Integer, CapitalCallAndDist>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(CapitalCallAndDist.class, false, true).addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      CapitalCallAndDist capitalCallAndDist = (CapitalCallAndDist) obj[0];
      revisions.add(
          capitalCallAndDistRepository.findRevision(capitalCallAndDist.getId(), ri.getId()).get());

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

  public List getCapitalCallPageFromRepository(Long fundId, PageRequest pageRequest,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(CapitalCallAndDist.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("fund_id").eq(fundId))
        .setFirstResult((int) pageRequest.getOffset()).
        setMaxResults(pageRequest.getPageSize())
        .getResultList();
  }

  public Long countCapitalCallAtSpecificRevision(
      Long parentEntityId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(CapitalCallAndDist.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(parentEntityId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }


}
