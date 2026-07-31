package com.africinvest.erp.repository.complianceRule;

import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.enumerations.MonitoringTargetingTypeEnum;
import com.africinvest.erp.repository.complianceRule.specification.ComplianceEntitySpecification;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
public class GenericRepository {

  @Autowired
  private EntityManager em;
  @Autowired
  private ComplianceEntityRepository complianceEntityRepository;


  public <T> List<T> findBySpecAndId(Specification<T> spec, Pageable pageRequest, Class<T> clazz) {
    return findBySpecAndId(spec, pageRequest, clazz, null);
  }

  public <T> List<T> findBySpecAndId(Specification<T> spec, Pageable pageRequest, Class<T> clazz, Long id) {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<T> query = cb.createQuery(clazz);
    Root<T> root = query.from(clazz);
    query.select(root);

    List<Predicate> predicates = new ArrayList<>();

    Predicate specPredicate = spec.toPredicate(root, query, cb);
    if (specPredicate != null) {
      predicates.add(specPredicate);
    }
    if (id != null) {
      predicates.add(cb.equal(root.get("id"), id));
    }

    if (!predicates.isEmpty()) {
      query.where(cb.and(predicates.toArray(new Predicate[0])));
    }

    TypedQuery<T> typedQuery = em.createQuery(query);
    if (pageRequest != null) {
      typedQuery
          .setFirstResult((int) pageRequest.getOffset())
          .setMaxResults(pageRequest.getPageSize());
    }
    return typedQuery.getResultList();
  }

  public boolean verifyRule(ComplianceRule rule, Long id) {
    Class clazz = rule.getScope().getEntityClass();
    ComplianceEntitySpecification spec =
        new ComplianceEntitySpecification<>(rule, complianceEntityRepository);

    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<Long> query = cb.createQuery(Long.class);
    Root root = query.from(clazz);
    query.select(cb.count(root));

    List<Predicate> predicates = new ArrayList<>();
    predicates.add(cb.equal(root.get("id"), id));

    Predicate specPredicate = spec.toPredicate(root, query, cb);
    if (specPredicate != null) {
      predicates.add(specPredicate);
    }

    query.where(cb.and(predicates.toArray(new Predicate[0])));
    return em.createQuery(query).getSingleResult() > 0;
  }

  public List applyRuleWithRestriction(ComplianceRule rule,
      MonitoringTargetingTypeEnum restrictionType,
      Collection<Long> ids) {

    Class clazz = rule.getScope().getEntityClass();
    ComplianceEntitySpecification spec =
        new ComplianceEntitySpecification<>(rule, complianceEntityRepository);

    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery query = cb.createQuery(clazz);
    Root root = query.from(clazz);
    query.select(root);

    if (ids.size() == 0) {
      ids.add(-1L);
    }

    Predicate restrictionPredicate = switch (restrictionType) {
      case INCLUDE -> root.get("id").in(ids);
      case EXCLUDE -> root.get("id").in(ids).not();
    };

    List<Predicate> predicates = new ArrayList<>();
    predicates.add(restrictionPredicate);

    Predicate specPredicate = spec.toPredicate(root, query, cb);
    if (specPredicate != null) {
      predicates.add(specPredicate);
    }

    query.where(cb.and(predicates.toArray(new Predicate[0])));
    return em.createQuery(query).getResultList();
  }

  public <T> List<T> findBySpecAndId(Specification<T> spec, Class<T> clazz) {
    return findBySpecAndId(spec, null, clazz);
  }

  public <T> List<T> findBySpecAndId(Specification<T> spec, Class<T> clazz, Long id) {
    return findBySpecAndId(spec, null, clazz, id);
  }

  public <T> List<Long> findIdsBySpec(Specification<T> spec, Class<T> clazz) {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<Long> query = cb.createQuery(Long.class);
    Root<T> root = query.from(clazz);
    query.select(root.get("id"));

    Predicate specPredicate = spec.toPredicate(root, query, cb);
    if (specPredicate != null) {
      query.where(specPredicate);
    }

    return em.createQuery(query).getResultList();
  }

  public <T> Long count(Specification<T> spec, Class<T> clazz) {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<Long> query = cb.createQuery(Long.class);
    Root<T> root = query.from(clazz);
    query.select(cb.countDistinct(root));

    Predicate predicate = spec.toPredicate(root, query, cb);
    if (predicate != null) {
      query.where(predicate);
    }

    return em.createQuery(query).getSingleResult();
  }
}