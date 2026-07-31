package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.TeamGroup;
import java.util.Collection;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.transaction.annotation.Transactional;

public interface TeamGroupRepository extends CrudRepository<TeamGroup, Long>,
    RevisionRepository<TeamGroup, Long, Integer> {

  @Transactional
  @Modifying
  @Query("delete from TeamGroup t where t.id in ?1")
  void deleteByIdIn(Collection<Long> ids);

}
