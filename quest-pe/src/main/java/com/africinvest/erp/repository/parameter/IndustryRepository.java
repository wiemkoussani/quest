package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.Industry;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface IndustryRepository extends CrudRepository<Industry, Long>,
    RevisionRepository<Industry, Long, Integer> {

  @Modifying
  @Query("update Industry p set p.active=false where p.id in ?1")
  void deleteIndustries(List<Long> ids);

}
