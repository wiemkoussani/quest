package com.africinvest.erp.repository.financialInstrument;

import com.africinvest.erp.domain.financialInstrument.GrantInstrument;
import java.util.Optional;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface GrantInstrumentRepository extends CrudRepository<GrantInstrument, Long>,
    RevisionRepository<GrantInstrument, Long, Integer> {

  @NativeQuery("SELECT * FROM grant_instrument WHERE id = :id")
  Optional<GrantInstrument> findById(@Param("id") Long id);
}
