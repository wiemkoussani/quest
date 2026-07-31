package com.africinvest.erp.repository.financialInstrument;

import com.africinvest.erp.domain.financialInstrument.OffBalanceSheetInstrument;
import java.util.Optional;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface OffBalanceSheetInstrumentRepository extends CrudRepository<OffBalanceSheetInstrument, Long>,
    RevisionRepository<OffBalanceSheetInstrument, Long, Integer> {

  @NativeQuery("SELECT * FROM off_balance_sheet_instrument WHERE id = :id")
  Optional<OffBalanceSheetInstrument> findById(@Param("id") Long id);
}
