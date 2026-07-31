package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class LoanSpecification implements FilterSpecification<Loan> {

  List<Long> beneficiaries;

  List<Long> lenders;


  LoanCategoryEnum loanCategory;

  public LoanSpecification(List<Long> beneficiaries, List<Long> lenders, LoanCategoryEnum loanCategory) {
    this.beneficiaries = beneficiaries;
    this.lenders = lenders;
    this.loanCategory = loanCategory;
  }

  @Override
  public Predicate toFilterPredicate(Root<Loan> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();
    if (loanCategory != null && loanCategory.equals(LoanCategoryEnum.PORTFOLIO)) {
      if (!beneficiaries.isEmpty()) {
        Join<Loan, Company> company = root.join("beneficiary");
        predicateList.add(company.get("id").in(beneficiaries));
      }

      if (!lenders.isEmpty()) {
        Join<Loan, Fund> fund = root.join("lender");
        predicateList.add(fund.get("id").in(lenders));
      }
      if (loanCategory != null) {
        predicateList.add(builder.equal(root.get("category"), loanCategory));
      }

    } else if (loanCategory != null && loanCategory.equals(LoanCategoryEnum.INVESTORS)) {
      if (!beneficiaries.isEmpty()) {
        Join<Loan, Fund> fundLenders = root.join("lender");
        Predicate fundLendersPredicate = fundLenders.get("id").in(beneficiaries);
        Join<Loan, Fund> fundBeneficiaries = root.join("beneficiary");
        Predicate fundBeneficiariesPredicate = fundBeneficiaries.get("id").in(beneficiaries);
        Predicate fundLendersOrBeneficiariesPredicate = builder.or(fundLendersPredicate, fundBeneficiariesPredicate);
        predicateList.add(fundLendersOrBeneficiariesPredicate);
      }
    }
    if (loanCategory != null && beneficiaries.isEmpty() && lenders.isEmpty()) {
      predicateList.add(builder.equal(root.get("category"), loanCategory));
    }

    return builder.and(predicateList.toArray(new Predicate[0]));
  }

}
