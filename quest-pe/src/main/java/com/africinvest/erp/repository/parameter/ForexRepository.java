package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.Forex;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.Date;
import java.util.List;

public interface ForexRepository extends CrudRepository<Forex, Long>,
    RevisionRepository<Forex, Long, Integer> {

  @Modifying
  @Query("update Forex p set p.active=false where p.id in ?1")
  void deleteForex(List<Long> ids);

  // public List<Forex> findByActiveTrue();

  public List<Forex> findByActiveTrueOrderBySortRankAsc();

  public List<Forex> findByActiveTrueOrderByDateDesc();

  public Forex findFirstByActiveTrueAndDateLessThanEqualOrderByDateDesc(Date calculationDate);


}
