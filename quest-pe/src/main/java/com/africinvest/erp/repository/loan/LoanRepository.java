package com.africinvest.erp.repository.loan;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface LoanRepository extends CrudRepository<Loan, Long>, JpaSpecificationExecutor<Loan>,
    RevisionRepository<Loan, Long, Integer> {

  Long countByName(String name);

  List<Loan> findAllByBeneficiary(AfricinvestEntity beneficiary);

  List<Loan> findAllByBeneficiaryIdAndLenderId(Long companyId, Long fundId);

  @Modifying
  @NativeQuery("update loan set spv_id = null where spv_id = ?1")
  public void updateSpvBeforeDelete(Long id);

  @Query("select l.name from Loan l")
  List<String> findLoanNames();

  List<Loan> findAll();

  @EntityGraph(value = "Loan.detail", type = EntityGraph.EntityGraphType.LOAD)
  Page<Loan> findAll(Specification<Loan> specification, Pageable pageable);

  @EntityGraph(attributePaths = {"beneficiary", "lender", "portions.receivable.beneficiary", "portions.receivable.payer"})
  Optional<Loan> findById(Long id);


  @Modifying
  @Query("update Loan  set category = ?1 where category is null")
  void updateCategory(LoanCategoryEnum category);

  List<Loan> findByDealId(Long dealId);

}
