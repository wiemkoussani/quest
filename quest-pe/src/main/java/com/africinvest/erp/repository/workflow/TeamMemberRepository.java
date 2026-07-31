package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.TeamMember;
import java.util.Set;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.transaction.annotation.Transactional;

public interface TeamMemberRepository extends CrudRepository<TeamMember, Long>,
    RevisionRepository<TeamMember, Long, Integer> {


  public TeamMember findFirstByLabelOrderByIdDesc(String label);

  @Transactional
  @Modifying
  @Query("delete from TeamMember t where t.id in ?1")
  void deleteByIdIn(Set<Long> teamMemberListTobeDeleted);
}
