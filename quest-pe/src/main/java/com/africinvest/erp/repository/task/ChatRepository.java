package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.task.ChatEntity;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatRepository extends CrudRepository<ChatEntity, Long>,
    JpaSpecificationExecutor<ChatEntity> {

  public List<ChatEntity> findByReceiversOrderByCreationDateDesc(AIUser user);

  @Modifying
  @Query("update ChatEntity set sender=null where sender= ?1")
  public void updateSenderOnUserDelete(AIUser user);

  public List<ChatEntity> findByReceiversContains(AIUser user);

  public List<ChatEntity> findByRelatedToContains(AfricinvestEntitySummary ae);
}
