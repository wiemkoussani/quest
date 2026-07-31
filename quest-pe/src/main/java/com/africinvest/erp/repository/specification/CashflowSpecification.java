package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import java.util.Date;
import java.util.List;

public class CashflowSpecification {

    public static Specification<FundCashflow> hasDeal(Long dealId) {
        return (root, query, cb) ->
                cb.equal(root.get("deal").get("id"), dealId);
    }
    public static Specification<FundCashflow> dateBefore(Date date) {
        return (root, criteriaQuery, criteriaBuilder)
                -> criteriaBuilder.lessThanOrEqualTo(root.get("date"), date);
    }

    public static Specification<FundCashflow> hasInstrumentIn(List<Long> ids) {
        return (root, criteriaQuery, criteriaBuilder)
                -> {
            Join<FundCashflow, InstrumentInfo> join = root.join("instrument");

           return join.get("id").in(ids) ;
        };

        }

    public static Specification<FundCashflow> hasInstrumentTypeIn(List<InstrumentTypeEnum> instrumentTypes) {
        return (root, criteriaQuery, criteriaBuilder)
                -> {
            Join<FundCashflow, InstrumentInfo> join = root.join("instrument");

            return join.get("instrumentType").in(instrumentTypes) ;
        };

    }

}
