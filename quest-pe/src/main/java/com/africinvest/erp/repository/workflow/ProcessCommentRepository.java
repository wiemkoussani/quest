package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ProcessComment;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ProcessCommentRepository extends CrudRepository<ProcessComment, Long>,
    RevisionRepository<ProcessComment, Long, Integer> {

  @Modifying
  @Query("update ProcessComment set user= null where user= ?1")
  public void updateProcessCommentOnUserDelete(AIUser user);
}
