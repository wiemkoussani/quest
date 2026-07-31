package com.africinvest.erp.repository.financialInstrument;

import com.africinvest.erp.domain.financialInstrument.ActionInstrument;
import java.util.Optional;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface ActionInstrumentRepository extends CrudRepository<ActionInstrument, Long>,
    RevisionRepository<ActionInstrument, Long, Integer> {

  @NativeQuery("SELECT * FROM action_instrument WHERE id = :id")
  Optional<ActionInstrument> findById(@Param("id") Long id);
}
