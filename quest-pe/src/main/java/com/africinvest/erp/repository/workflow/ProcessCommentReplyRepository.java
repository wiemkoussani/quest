package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ProcessCommentReply;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ProcessCommentReplyRepository extends CrudRepository<ProcessCommentReply, Long>,
    RevisionRepository<ProcessCommentReply, Long, Integer> {

  @Modifying
  @Query("update ProcessCommentReply set user= null where user= ?1")
  public void updateProcessCommentReplyUserOnUserDelete(AIUser user);

  @Modifying
  @Query("update ProcessCommentReply set repliedTo= null where repliedTo= ?1")
  public void updateProcessCommentRepliedToOnUserDelete(AIUser user);
}
