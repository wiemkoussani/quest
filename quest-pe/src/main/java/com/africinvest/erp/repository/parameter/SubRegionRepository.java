package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.SubRegion;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface SubRegionRepository extends CrudRepository<SubRegion, Long>,
    RevisionRepository<SubRegion, Long, Integer> {

  @Modifying
  @Query("update SubRegion p set p.active=false where p.id in ?1")
  void deleteSubRegions(List<Long> ids);

  @Query("select distinct subRegion from SubRegion as subRegion where subRegion.name LIKE %?1% And subRegion.active=true")
  public List<SubRegion> findByWordSearch(String word);

  @Query("select distinct subRegion.name from SubRegion as subRegion where subRegion.active=true")
  public List<String> findAllNames();

}
