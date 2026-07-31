package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.impactData.AccidentIndicator;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface AccidentIndicatorRepository extends CrudRepository<AccidentIndicator, Long>,
    RevisionRepository<AccidentIndicator, Long, Integer> {

  // public List<AccidentIndicator> findByDefaultTypeTrue();

  public List<AccidentIndicator> findByDefaultTypeTrueOrderBySortRankAsc();

  @Modifying
  @Query("update AccidentIndicator p set p.defaultType=false where p.id in ?1")
  void deleteAccidentIndicators(List<Long> ids);

}
