package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.Sector;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface SectorRepository extends CrudRepository<Sector, Long>,
    RevisionRepository<Sector, Long, Integer> {

  @Modifying
  @Query("update Sector p set p.active=false where p.id in ?1")
  void deleteSectors(List<Long> ids);

  // public List<Sector> findByActiveTrue();

  public List<Sector> findByActiveTrueOrderBySortRankAsc();

  public List<Sector> findByNameAndActiveTrue(String name);

  List<Sector> findAll();

  List<Sector> findByActive(boolean b);
}
