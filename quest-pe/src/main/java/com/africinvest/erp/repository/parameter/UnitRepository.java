package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.Unit;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface UnitRepository extends CrudRepository<Unit, Long> {

  @Modifying
  @Query("update Unit p set p.active = false where p.id in ?1")
  public void deleteUnits(List<Long> ids);

  public List<Unit> findByActiveTrueOrderBySortRank();

  public List<Unit> findAllByOrderBySortRankAsc();
}
