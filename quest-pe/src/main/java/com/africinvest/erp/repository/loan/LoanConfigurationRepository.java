package com.africinvest.erp.repository.loan;

import com.africinvest.erp.domain.loan.LoanConfiguration;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface LoanConfigurationRepository extends CrudRepository<LoanConfiguration, Long>,
    RevisionRepository<LoanConfiguration, Long, Integer> {

  @Query("SELECT lc " +
      " FROM LoanConfiguration lc " +
      " WHERE lc.loanCategory IN ?1 AND lc.id IN ( " +
      "     SELECT MAX(lc2.id) " +
      "     FROM LoanConfiguration lc2 " +
      "     WHERE lc2.loanCategory IN ?1 " +
      "     GROUP BY lc2.loanCategory " +
      " ) " +
      " ORDER BY lc.id DESC")
  List<LoanConfiguration> findTopByLoanCategoriesOrderByIdDesc(List<LoanCategoryEnum> loanCategories);

  LoanConfiguration findTopByLoanCategoryOrderByIdDesc(LoanCategoryEnum loanCategory);

  @Modifying
  @Query("update LoanConfiguration  set loanCategory = ?1 where loanCategory is null")
  void updateCategory(LoanCategoryEnum category);

}
