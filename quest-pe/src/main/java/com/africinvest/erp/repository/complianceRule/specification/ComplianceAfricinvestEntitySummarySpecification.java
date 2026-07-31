package com.africinvest.erp.repository.complianceRule.specification;

import static com.africinvest.erp.service.impl.ComplianceRule.ComplianceRuleService.addEntityFilters;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.dto.complianceRule.ComplianceEntityFieldFilterDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class ComplianceAfricinvestEntitySummarySpecification implements Specification<AfricinvestEntitySummary> {

  private final List<AfricinvestEntityEnumType> entityTypes;
  private final String searchTerm;
  private final List<ComplianceEntityFieldFilterDto> filters;

  @Override
  public Predicate toPredicate(Root<AfricinvestEntitySummary> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
    List<Predicate> predicates = new ArrayList<>();
    Predicate investorVeh = criteriaBuilder.or();
    if (entityTypes.contains(AfricinvestEntityEnumType.INVESTOR_VEHICLE)) {
      investorVeh = criteriaBuilder.and(criteriaBuilder.equal(root.get("type"), AfricinvestEntityEnumType.INVESTOR),
          criteriaBuilder.equal(root.get("subType"), "VEHICLE"));
    }
    predicates.add(criteriaBuilder.or(root.get("type").in(entityTypes), investorVeh));
    predicates.add(criteriaBuilder.like(root.get("name"), '%' + searchTerm + '%'));
    predicates.add(criteriaBuilder.equal(root.get("active"), true));
    predicates.add(addEntityFilters(filters, query, criteriaBuilder, root));
    return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
  }
}
