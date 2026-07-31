package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@SuppressWarnings("unused")
public class FundShareholdingRepositoryImpl implements FundShareholdingRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public ResultListWrapper<FundShareholding> findFundShareholdingCustom(List<Long> funds,
      List<Long> investors,
      Pageable pageable, boolean isPageable) {

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<FundShareholding> query = criteriaBuilder.createQuery(FundShareholding.class);
    query.distinct(true);
    Root<FundShareholding> root = query.from(FundShareholding.class);

    List<Predicate> criteria = new ArrayList<Predicate>();

    if (!funds.isEmpty()) {
      Join<FundShareholding, Fund> fund = root.join("fund");
      criteria.add(fund.get("id").in(funds));
    }

    if (!investors.isEmpty()) {
      Join<FundShareholding, Investor> investor = root.join("investor");
      criteria.add(investor.get("id").in(investors));
    }
    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<FundShareholding> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    if (isPageable) {
      typedQuery.setMaxResults(pageable.getPageSize());
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    }
    return new ResultListWrapper<FundShareholding>(count, typedQuery.getResultList());
  }

  public List findFundFundShareholdingAtSpecificRevisionPage(Long fundId,
      Integer revisionId, int page, int itemPerPage) {
    Pageable pageable = PageRequest.of(page - 1, itemPerPage);
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FundShareholding.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("fund_id").eq(fundId))
        .setFirstResult((int) pageable.getOffset()).
        setMaxResults(pageable.getPageSize())
        .getResultList();
  }

  public List findFundFundShareholdingAtSpecificRevision(Long fundId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FundShareholding.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("fund_id").eq(fundId))
        .getResultList();
  }


  public List findFundFundShareholdingAtSpecificRevisionPage(Long fundId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FundShareholding.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("fund_id").eq(fundId))
        .getResultList();
  }


}
