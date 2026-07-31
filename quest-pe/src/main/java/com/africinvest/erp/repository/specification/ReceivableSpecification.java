package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.dto.receivable.ReceivableFilterDto;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import com.africinvest.utils.DateUtils;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReceivableSpecification implements FilterSpecification<Receivable> {

  ReceivableFilterDto filter;
  List<Long> beneficiaries;
  List<Long> types;
  List<Long> lenders;
  List<Long> countries;
  String receivableType;

  public ReceivableSpecification(ReceivableFilterDto filter, List<Long> beneficiaries, List<Long> types, List<Long> lenders,
      List<Long> countries, String receivableType) {
    this.filter = filter;
    this.beneficiaries = beneficiaries;
    this.types = types;
    this.lenders = lenders;
    this.countries = countries;
    this.receivableType = receivableType;
  }

  @Override
  public Predicate toFilterPredicate(Root<Receivable> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (filter.getInvoiceDate() != null) {
      predicateList.add(
          builder.greaterThanOrEqualTo(root.get("invoiceDate"), (Comparable) DateUtils.setTimeToZero(filter.getInvoiceDate())));
      predicateList.add(
          builder.lessThanOrEqualTo(root.get("invoiceDate"), (Comparable) DateUtils.setTimeToMidnight(filter.getInvoiceDate())));
    }
    if (!types.isEmpty()) {
      root.get("type").get("id").in(types);
    }
    Predicate receivableTypePredicate = builder.equal(root.get("payable"), false);
    Predicate payableTypePredicate = builder.equal(root.get("payable"), true);

    if (filter.getLoanCategory() != null && filter.getLoanCategory().equals(LoanCategoryEnum.PORTFOLIO)) {
      if (!beneficiaries.isEmpty()) {
        Predicate receivableBeneficiary = builder.and(receivableTypePredicate, root.get("beneficiary").get("id").in(beneficiaries));
        Predicate payablePayer = builder.and(payableTypePredicate, root.get("payer").get("id").in(beneficiaries));
        Predicate receivableOrPayableCompanyPredicate = builder.or(receivableBeneficiary, payablePayer);
        predicateList.add(receivableOrPayableCompanyPredicate);
      }
      if (!lenders.isEmpty()) {
        Predicate payableBeneficiary = builder.and(payableTypePredicate, root.get("beneficiary").get("id").in(lenders));
        Predicate receivablePayer = builder.and(receivableTypePredicate, root.get("payer").get("id").in(lenders));
        Predicate receivableOrPayableFundPredicate = builder.or(payableBeneficiary, receivablePayer);
        predicateList.add(receivableOrPayableFundPredicate);
      }

      /** Investors loans **/
    } else if (filter.getLoanCategory() != null && filter.getLoanCategory().equals(LoanCategoryEnum.INVESTORS)) {
      if (!beneficiaries.isEmpty()) {

        Predicate fundPredicateBeneficiary = root.get("beneficiary").get("id").in(beneficiaries);
        Predicate fundPredicatePayer = root.get("payer").get("id").in(beneficiaries);

        predicateList.add(builder.or(fundPredicateBeneficiary, fundPredicatePayer));
      }
    } else {
      Predicate receivableBeneficiary = null;
      Predicate receivablePayer = null;
      Predicate finalCombinedPredicate = null;

      if (!beneficiaries.isEmpty()) {
        receivableBeneficiary = root.get("beneficiary").get("id").in(beneficiaries);
      }

      if (!lenders.isEmpty()) {
        receivablePayer = root.get("payer").get("id").in(lenders);
      }

      if (receivableBeneficiary != null && receivablePayer != null) {
        finalCombinedPredicate = builder.or(receivableBeneficiary, receivablePayer);
      } else if (receivableBeneficiary != null) {
        finalCombinedPredicate = receivableBeneficiary;
      } else if (receivablePayer != null) {
        finalCombinedPredicate = receivablePayer;
      }

      if (finalCombinedPredicate != null) {
        predicateList.add(finalCombinedPredicate);
      }

    }

    if (filter.getPaymentDate() != null) {
      predicateList.add(
          builder.greaterThanOrEqualTo(root.get("paymentDate"), (Comparable) DateUtils.setTimeToZero(filter.getPaymentDate())));
      predicateList.add(
          builder.lessThanOrEqualTo(root.get("paymentDate"), (Comparable) DateUtils.setTimeToMidnight(filter.getPaymentDate())));
    }
    if (receivableType.equalsIgnoreCase("previous")) {
      predicateList.add(builder.lessThanOrEqualTo(root.get("invoiceDate"), new Date()));
    }
    if (receivableType.equalsIgnoreCase("upComing")) {
      predicateList.add(builder.greaterThanOrEqualTo(root.get("invoiceDate"), new Date()));
    }

    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
