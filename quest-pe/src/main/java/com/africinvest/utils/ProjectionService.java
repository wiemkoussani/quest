package com.africinvest.utils;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProjectionService {

  @PersistenceContext
  private final EntityManager entityManager;

  public <T> List<Long> getEntityIds(Class<T> entityClass, Specification<T> specification, Pageable pageable) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
    Root<T> root = criteriaQuery.from(entityClass);

    criteriaQuery.where(specification.toPredicate(root, criteriaQuery, criteriaBuilder));
    criteriaQuery.select(root.get("id")).distinct(true);

    TypedQuery<Long> query = entityManager.createQuery(criteriaQuery);
    if (pageable != null) {
      query.setFirstResult((int) pageable.getOffset());
      query.setMaxResults(pageable.getPageSize());
    }

    return query.getResultList();
  }

  public List<Long> getContactIds(Specification<Contact> specification, Pageable pageable) {
    return getEntityIds(Contact.class, specification, pageable);
  }

  public List<Long> getCompanyIds(Specification<Company> specification, Pageable pageable) {
    return getEntityIds(Company.class, specification, pageable);
  }

  public List<Long> getDealIds(Specification<Deal> specification, Pageable pageable) {
    return getEntityIds(Deal.class, specification, pageable);
  }

  public List<Long> getInvestorIds(Specification<Investor> specification, Pageable pageable) {
    return getEntityIds(Investor.class, specification, pageable);
  }

  public List<Long> getFundIds(Specification<Fund> specification, Pageable pageable) {
    return getEntityIds(Fund.class, specification, pageable);
  }
}
