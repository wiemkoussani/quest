package com.africinvest.erp.repository.financialInstrument;

import com.africinvest.erp.domain.financialInstrument.ObligationInstrument;
import java.util.Optional;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface ObligationInstrumentRepository extends CrudRepository<ObligationInstrument, Long>,
    RevisionRepository<ObligationInstrument, Long, Integer> {

  @NativeQuery("SELECT * FROM obligation_instrument WHERE id = :id")
  Optional<ObligationInstrument> findById(@Param("id") Long id);
}
