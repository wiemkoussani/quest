package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.DealLifeCycle;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DealLifeCycleRepository extends CrudRepository<DealLifeCycle, Long>,
    RevisionRepository<DealLifeCycle, Long, Integer> {

  @Modifying
  @NativeQuery("delete from deal_life_cycle__history where name >0 and deal_life_cycle_id = ?1")
  void deleteHistoryExceptFirstStatus(Long id);

  @Modifying
  @NativeQuery("delete from deal_life_cycle__history where deal_life_cycle_id = ?1")
  void deleteHistories(Long id);

}
