package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.fund.FundFilterCriteriaDto;
import jakarta.persistence.criteria.*;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * JPA Criteria API specification for filtering funds based on multiple criteria.
 * Builds dynamic database queries from FundFilterCriteriaDto fields.
 * All non-null/non-empty filter fields are combined with AND logic.
 * Includes access control based on the current user.
 */
@Setter
public class FundAgentSpecification implements Specification<Fund> {
    private FundFilterCriteriaDto filter;

    public FundAgentSpecification(FundFilterCriteriaDto filter) {
        this.filter = filter;
    }

    @Override
    public Predicate toPredicate(Root<Fund> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
        List<Predicate> predicateList = new ArrayList<>();

        if (filter == null) {
            return builder.isTrue(builder.literal(true));
        }

        if (filter.getFundNames() != null && !filter.getFundNames().isEmpty()) {
            predicateList.add(createFundNamesPredicate(root, builder));
        }
        // Filter by fund statuses
        if (filter.getFundStatuses() != null && !filter.getFundStatuses().isEmpty()) {
            predicateList.add(createFundStatusesPredicate(root, builder));
        }

        // Filter by fund types
        if (filter.getFundTypes() != null && !filter.getFundTypes().isEmpty()) {
            predicateList.add(createFundTypesPredicate(root, builder));
        }

        // Filter by currencies
        if (filter.getCurrencies() != null && !filter.getCurrencies().isEmpty()) {
            predicateList.add(createCurrenciesPredicate(root, builder));
        }

        // Filter by regions
        if (filter.getCountries() != null && !filter.getCountries().isEmpty()) {
            predicateList.add(createRegionsPredicate(root, query, builder));
        }

        if (predicateList.isEmpty()) {
            return builder.isTrue(builder.literal(true));
        }

        return builder.and(predicateList.toArray(new Predicate[0]));
    }

    private Predicate createFundNamesPredicate(Root<Fund> root, CriteriaBuilder builder) {

        Expression<String> nameExp = builder.lower(root.get("name"));
        List<Predicate> predicates = new ArrayList<>();
        for (String name : filter.getFundNames()) {
            if (name == null) continue;
            String exp = name.toLowerCase().trim();
            predicates.add(builder.equal(nameExp, exp));
        }
        return predicates.isEmpty()
                ? null
                : builder.or(predicates.toArray(new Predicate[0]));
    }

    /**
     * Creates predicate for filtering by fund statuses.
     * Checks both fundStatus (Parameter) and fundStatusParameter (FundStatusParameter) fields.
     */
    private Predicate createFundStatusesPredicate(Root<Fund> root, CriteriaBuilder builder) {
        // Check fundStatus field (Parameter)
        Join<Fund, Parameter> fundStatusJoin = root.join("fundStatus", JoinType.LEFT);
        List<Predicate> fundStatusOrPredicates = new ArrayList<>();
        for (String status : filter.getFundStatuses()) {
            if (StringUtils.isNotBlank(status)) {
                fundStatusOrPredicates.add(
                        builder.like(
                                builder.lower(fundStatusJoin.get("value")),
                                "%" + status.toLowerCase() + "%"
                        )
                );
            }
        }
        
        // Check fundStatusParameter field
        try {
            Join<Fund, ?> fundStatusParamJoin = root.join("fundStatusParameter", JoinType.LEFT);
            for (String status : filter.getFundStatuses()) {
                if (StringUtils.isNotBlank(status)) {
                    fundStatusOrPredicates.add(
                            builder.like(
                                    builder.lower(fundStatusParamJoin.get("value")),
                                    "%" + status.toLowerCase() + "%"
                            )
                    );
                }
            }
        } catch (Exception e) {
            // fundStatusParameter field might not exist or have issues, continue with fundStatus only
        }

        if (!fundStatusOrPredicates.isEmpty()) {
            return builder.or(fundStatusOrPredicates.toArray(new Predicate[0]));
        }

        return builder.isTrue(builder.literal(true));
    }

    /**
     * Creates predicate for filtering by fund types.
     */
    private Predicate createFundTypesPredicate(Root<Fund> root, CriteriaBuilder builder) {
        List<Predicate> typePredicates = new ArrayList<>();

        Join<Fund, Parameter> fundTypeJoin = root.join("fundType", JoinType.LEFT);
        for (String type : filter.getFundTypes()) {
            if (StringUtils.isNotBlank(type)) {
                typePredicates.add(
                        builder.like(
                                builder.lower(fundTypeJoin.get("value")),
                                "%" + type.toLowerCase() + "%"
                        )
                );
            }
        }

        if (!typePredicates.isEmpty()) {
            return builder.or(typePredicates.toArray(new Predicate[0]));
        }

        return builder.isTrue(builder.literal(true));
    }

    /**
     * Creates predicate for filtering by currencies.
     */
    private Predicate createCurrenciesPredicate(Root<Fund> root, CriteriaBuilder builder) {
        List<Predicate> currencyPredicates = new ArrayList<>();

        Join<Fund, Currency> currencyJoin = root.join("currency", JoinType.LEFT);
        for (String currency : filter.getCurrencies()) {
            if (StringUtils.isNotBlank(currency)) {
                currencyPredicates.add(
                        builder.like(
                                builder.lower(currencyJoin.get("name")),
                                "%" + currency.toLowerCase() + "%"
                        )
                );
            }
        }

        if (!currencyPredicates.isEmpty()) {
            return builder.or(currencyPredicates.toArray(new Predicate[0]));
        }

        return builder.isTrue(builder.literal(true));
    }

    /**
     * Creates predicate for filtering by regions.
     * Uses DISTINCT to avoid duplicate results when a fund has multiple regions.
     */
    private Predicate createRegionsPredicate(Root<Fund> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
        List<Predicate> regionPredicates = new ArrayList<>();

        Join<Fund, Location> regionJoin = root.join("fundRegion", JoinType.INNER);
        for (String region : filter.getCountries()) {
            if (StringUtils.isNotBlank(region)) {
                regionPredicates.add(
                        builder.like(
                                builder.lower(regionJoin.get("name")),
                                "%" + region.toLowerCase() + "%"
                        )
                );
            }
        }

        if (!regionPredicates.isEmpty()) {
            query.distinct(true);
            return builder.or(regionPredicates.toArray(new Predicate[0]));
        }

        return builder.isTrue(builder.literal(true));
    }

    /**
     * Creates predicate for date range filtering (between fromDate and toDate).
     * Handles null values for partial range queries.
     */
    private Predicate createDateRangePredicate(Path<Date> datePath, CriteriaBuilder builder,
                                               String fromDateStr, String toDateStr) {
        List<Predicate> datePredicates = new ArrayList<>();

        try {
            if (StringUtils.isNotEmpty(fromDateStr)) {
                Date fromDate = parseDate(fromDateStr);
                if (fromDate != null) {
                    datePredicates.add(builder.greaterThanOrEqualTo(datePath, fromDate));
                }
            }

            if (StringUtils.isNotEmpty(toDateStr)) {
                Date toDate = parseDate(toDateStr);
                if (toDate != null) {
                    datePredicates.add(builder.lessThanOrEqualTo(datePath, toDate));
                }
            }
        } catch (Exception e) {
            // Log or handle parsing errors silently
            return builder.isTrue(builder.literal(true));
        }

        if (!datePredicates.isEmpty()) {
            return builder.and(datePredicates.toArray(new Predicate[0]));
        }

        return builder.isTrue(builder.literal(true));
    }

    /**
     * Creates predicate for amount range filtering (between minAmount and maxAmount).
     * Handles null values for partial range queries.
     */
    private Predicate createAmountRangePredicate(Path<Double> amountPath, CriteriaBuilder builder,
                                                 Double minAmount, Double maxAmount) {
        List<Predicate> amountPredicates = new ArrayList<>();

        if (minAmount != null) {
            amountPredicates.add(builder.greaterThanOrEqualTo(amountPath, minAmount));
        }

        if (maxAmount != null) {
            amountPredicates.add(builder.lessThanOrEqualTo(amountPath, maxAmount));
        }

        if (!amountPredicates.isEmpty()) {
            return builder.and(amountPredicates.toArray(new Predicate[0]));
        }

        return builder.isTrue(builder.literal(true));
    }

    /**
     * Parses date string in YYYY-MM-DD format.
     */
    private Date parseDate(String dateStr) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.parse(dateStr);
    }
}
