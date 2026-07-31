package com.africinvest.erp.repository.loan;

import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.loan.LoanPortion;
import com.africinvest.erp.domain.receivable.Receivable;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface LoanPortionRepository extends CrudRepository<LoanPortion, Long>,
    RevisionRepository<LoanPortion, Long, Integer> {

  @Modifying
  @Query("update LoanPortion p set p.loan=null where p.loan.id = ?1")
  void deleteByLoan(Long id);

  LoanPortion findByReceivableId(Long id);

  List<LoanPortion> findByLoan(Loan loan);

  List<LoanPortion> findByLoanInOrReceivableIn(List<Loan> loans, List<Receivable> receivables);

  List<LoanPortion> findByLoan_Id(Long loanId);
}
