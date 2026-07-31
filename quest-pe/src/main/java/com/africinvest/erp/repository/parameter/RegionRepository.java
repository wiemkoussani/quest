package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.Region;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface RegionRepository extends CrudRepository<Region, Long>,
    RevisionRepository<Region, Long, Integer> {

  @Modifying
  @Query("update Region p set p.active=false where p.id in ?1")
  void deleteRegions(List<Long> ids);

  // public List<Region> findByActiveTrue();

  public List<Region> findByActiveTrueOrderBySortRankAsc();

  @Query("select distinct region from Region as region where region.name LIKE %?1% AND region.active=true")
  public List<Region> findByWordSearch(String word);

  @Query("select distinct region.name from Region as region where region.active=true")
  public List<String> findAllNames();
}
