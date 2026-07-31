package com.africinvest.erp.repository.financialInstrument;

import com.africinvest.erp.domain.financialInstrument.BondInstrument;
import java.util.Optional;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface BondInstrumentRepository extends CrudRepository<BondInstrument, Long>,
    RevisionRepository<BondInstrument, Long, Integer> {

  @NativeQuery("SELECT * FROM bond_instrument WHERE id = :id")
  Optional<BondInstrument> findById(@Param("id") Long id);
}
