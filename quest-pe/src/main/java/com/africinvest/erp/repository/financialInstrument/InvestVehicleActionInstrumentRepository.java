package com.africinvest.erp.repository.financialInstrument;

import com.africinvest.erp.domain.financialInstrument.InvestVehicleActionInstrument;
import java.util.Optional;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface InvestVehicleActionInstrumentRepository extends CrudRepository<InvestVehicleActionInstrument, Long>,
    RevisionRepository<InvestVehicleActionInstrument, Long, Integer> {

  @NativeQuery("SELECT * FROM invest_vehicle_action_instrument WHERE id = :id")
  Optional<InvestVehicleActionInstrument> findById(@Param("id") Long id);
}
