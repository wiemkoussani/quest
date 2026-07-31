package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class AfricinvestEntitySummarySpecification implements FilterSpecification<AfricinvestEntitySummary> {

  List<AfricinvestEntityEnumType> types;
  List<AfricinvestEntityCategoryEnum> category;
  List<String> subType;
  String searchWord;
  Boolean active;
  Boolean inSubtype;

  public AfricinvestEntitySummarySpecification(List<AfricinvestEntityEnumType> types, List<AfricinvestEntityCategoryEnum> category,
      List<String> subType, String searchWord, Boolean active) {
    this.types = types;
    this.category = category;
    this.subType = subType;
    this.searchWord = searchWord;
    this.active = active;
  }

  @Override
  public Predicate toFilterPredicate(Root<AfricinvestEntitySummary> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    if (!types.isEmpty()) {
      predicateList.add(root.get("type").in(types));
    }

    if (category != null && !category.isEmpty()) {
      predicateList.add(root.get("category").in(category));
    }

    if (subType != null && !subType.isEmpty()) {
      if (inSubtype == null || inSubtype) {
        predicateList.add(root.get("subType").in(subType));
      } else {
        predicateList.add(builder.not(root.get("subType").in(subType)));
      }
    }

    if (searchWord != null) {
      predicateList.add(builder.like(builder.lower(root.get("name")), "%" + searchWord.toLowerCase() + "%"));
    }
    if (!types.isEmpty() && types.contains(AfricinvestEntityEnumType.FUND)) {
      Subquery<Long> fundIdsSubQuery = query.subquery(Long.class);
      Root<Fund> fund = fundIdsSubQuery.from(Fund.class);
      fundIdsSubQuery.select(fund.get("id")).where(builder.isTrue(fund.get("global")));
      Predicate predicateNotGlobalFund = builder.not(root.get("id").in(fundIdsSubQuery));
      predicateList.add(predicateNotGlobalFund);
    }

    if (active != null) {
      predicateList.add(builder.equal(root.get("active"), active));
    }

    return builder.and(predicateList.toArray(new Predicate[0]));

  }
}
