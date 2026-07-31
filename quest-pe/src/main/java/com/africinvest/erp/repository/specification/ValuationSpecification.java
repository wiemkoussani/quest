package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.fund.ValuationHistory;
import com.africinvest.erp.dto.fund.ValuationFilterDto;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class ValuationSpecification implements FilterSpecification<ValuationHistory> {

  ValuationFilterDto valuationFilterDto;

  @Override
  public Predicate toFilterPredicate(
      Root<ValuationHistory> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();
    if (valuationFilterDto.getFundId() != null) {
      predicateList.add(builder.equal(root.get("fund").get("id"), valuationFilterDto.getFundId()));
    }
    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
