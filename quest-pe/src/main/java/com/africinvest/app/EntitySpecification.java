package com.africinvest.app;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.repository.commons.FilterSpecification;
import com.africinvest.utils.constants.RegexConstants;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

public class EntitySpecification<T> implements Specification<T> {

  private SpecificationConfig specificationConfig;
  private FilterSpecification<T> filterSpecification;
  private String searchTerm;

  public EntitySpecification(FilterSpecification<T> filterSpecification,
      SpecificationConfig specificationConfig) {
    this.specificationConfig = specificationConfig;
    this.filterSpecification = filterSpecification;
  }

  public EntitySpecification(SpecificationConfig specificationConfig) {
    this.specificationConfig = specificationConfig;
  }

  @Override
  public Predicate toPredicate(Root<T> root, CriteriaQuery<?> cq, CriteriaBuilder builder) {
    cq.distinct(true);
    List<Predicate> searchPredicateList = new ArrayList<>();
    List<Order> orderList = new ArrayList<>();
    if (!specificationConfig.getSearchTerm().isEmpty()) {
      if (!specificationConfig.getSearchTerm().contains("%")) {
        searchTerm = "%" + specificationConfig.getSearchTerm() + "%";
      }
      String finalSearchTerm = searchTerm;
      for (String searchField : specificationConfig.getSearchFields()) {
        Predicate predicate = builder.like(getPath(root, searchField).as(String.class),
            finalSearchTerm);
        searchPredicateList.add(predicate);
      }
    } else {
      searchPredicateList.add(builder.isTrue(builder.literal(true)));
    }

    if (!specificationConfig.getGroupByField().isEmpty()
        && !specificationConfig.getGroupByField()
        .equalsIgnoreCase(specificationConfig.getSortField())) {
      orderList.add(builder.asc(getPath(root, specificationConfig.getGroupByField())));
    }

    if (specificationConfig.getOrder().equalsIgnoreCase("asc")) {
      orderList.add(builder.asc(getPath(root, specificationConfig.getSortField())));
    } else {
      orderList.add(builder.desc(getPath(root, specificationConfig.getSortField())));
    }
    cq.orderBy(orderList);

    Predicate searchPredicate = builder.or(searchPredicateList.toArray(new Predicate[0]));

    Predicate filterPredicate = filterSpecification != null
        ? filterSpecification.toFilterPredicate(root, cq, builder)
        : builder.isTrue(builder.literal(true));
    return builder.and(searchPredicate, filterPredicate);
  }

  private Path<T> getPath(Root<T> root, String field) {
    Path<T> path = root;
    List<String> parts = new ArrayList<>(Arrays.asList(field.split(RegexConstants.DOT_SPLIT)));
    if (field.contains(".")) {
      int size = parts.size();
      Join<?, T> finalJoin = root.join(parts.get(0), JoinType.LEFT);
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
}
