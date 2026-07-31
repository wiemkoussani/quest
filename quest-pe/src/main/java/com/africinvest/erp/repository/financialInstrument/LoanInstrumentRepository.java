package com.africinvest.erp.repository.financialInstrument;

import com.africinvest.erp.domain.financialInstrument.LoanInstrument;
import java.util.Optional;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface LoanInstrumentRepository extends CrudRepository<LoanInstrument, Long>,
    RevisionRepository<LoanInstrument, Long, Integer> {

  @NativeQuery("SELECT * FROM loan_instrument WHERE id = :id")
  Optional<LoanInstrument> findById(@Param("id") Long id);
}
