package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.GroupIndustry;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface GroupIndustryRepository extends CrudRepository<GroupIndustry, Long>,
    RevisionRepository<GroupIndustry, Long, Integer> {

  @Modifying
  @Query("update GroupIndustry p set p.active=false where p.id in ?1")
  void deleteGroupIndustries(List<Long> ids);

}
