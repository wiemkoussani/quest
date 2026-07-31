package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.fund.SubFund;
import org.springframework.data.jpa.domain.Specification;

public class SubFundSpecification {
    public static Specification<SubFund> hasFundId(Long fundId) {
        return (root, query, cb) ->
                fundId == null
                        ? cb.conjunction()
                        : cb.equal(root.get("fund").get("id"), fundId);
    }
    public static Specification<SubFund> hasFundName(String fundName) {
        return (root, query, cb) ->
                fundName == null
                        ? cb.conjunction()
                        :cb.like(
                        cb.lower(root.get("fund").get("name")),
                        "%" + fundName.toLowerCase() + "%"
                );
    }
    public static Specification<SubFund> isActiveTrue() {
        return (root, query, cb) ->
                    cb.equal(root.get("active"), true);
    }
    public static <T> Specification<T> orderByReleaseYearDesc() {
        return (root, query, cb) -> {
            query.orderBy(cb.asc(root.get("releaseYear")));
            return cb.conjunction();
        };
    }

    public static Specification<SubFund> hasReleaseYear(Integer releaseYear) {
        return (root, query, cb) ->
                releaseYear == null
                        ? cb.conjunction()
                        : cb.equal(root.get("releaseYear"), releaseYear);
    }
}
