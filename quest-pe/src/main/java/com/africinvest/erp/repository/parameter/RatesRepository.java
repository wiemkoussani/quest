package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.Rates;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface RatesRepository extends CrudRepository<Rates, Long>,
    RevisionRepository<Rates, Long, Integer> {

  @Modifying
  @Query("update Rates p set p.active=false where p.id in ?1")
  void deleteRates(List<Long> ids);

  List<Rates> findByForexId(long forexId);
}
