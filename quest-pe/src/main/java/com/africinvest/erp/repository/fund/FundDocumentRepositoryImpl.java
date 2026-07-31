package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Pageable;

@SuppressWarnings("unused")
public class FundDocumentRepositoryImpl implements FundDocumentRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public ResultListWrapper<Document> findDocumentsCustomFilter(List<Long> funds,
      List<Long> categories,
      List<Integer> years, Pageable pageable, boolean isPageable) {

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();

    CriteriaQuery<Document> query = criteriaBuilder.createQuery(Document.class);
    query.distinct(true);
    Root<Document> root = query.from(Document.class);
    List<Predicate> criteria = new ArrayList<Predicate>();
    criteria.add(root.get("africinvestEntity").isNotNull());
    if (!funds.isEmpty()) {
      criteria.add(root.get("africinvestEntity").get("id").in(funds));
    }
    if (!categories.isEmpty()) {
      criteria.add(root.get("category").get("id").in(categories));
    }
    if (!years.isEmpty()) {
      criteria.add(root.get("year").in(years));
    }

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("year")));
    TypedQuery<Document> typedQuery = entityManager.createQuery(query);

    Long count = Long.valueOf(typedQuery.getResultList().size());
    if (isPageable) {
      typedQuery.setMaxResults(pageable.getPageSize());
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    }
    return new ResultListWrapper<Document>(count, typedQuery.getResultList());
  }

}
