package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.TaskOpportunityNotification;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskOpportunityNotificationRepository extends JpaRepository<TaskOpportunityNotification, Long> {

  @Query("select t from TaskOpportunityNotification t where t.user = ?1")
  List<TaskOpportunityNotification> findByUser(CompanyPortalUser user);


  @Modifying
  @Query("update TaskOpportunityNotification t set t.opened = true, t.seen = true where t.id = ?1")
  void updateStatus(Long id);

  Long countAllBySeenFalseAndUser(CompanyPortalUser user);
}
