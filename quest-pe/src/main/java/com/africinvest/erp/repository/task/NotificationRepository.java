package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.NotificationTypeEnum;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface NotificationRepository extends CrudRepository<Notification, Long> {

  public List<Notification> findByUser(AIUser user);

  public List<Notification> findByUserOrderByDateDesc(AIUser user, Pageable pageable);

  public Long countByUser(AIUser user);

  @Modifying
  @Query("update Notification p set p.opened = true, p.seen = true where p.id in ?1")
  public void updateNotification(List<Long> ids);

  public List<Notification> findNotificationByRelatedEntityIdAndType(Long id,
      NotificationTypeEnum type);

  public void deleteNotificationByRelatedEntityIdAndType(Long id, NotificationTypeEnum type);

  public Long countAllBySeenFalseAndUser(AIUser user);

  @Modifying
  @Query(value = "update Notification set seen = true where user = ?1")
  public void markSeenByUser(AIUser user);

  public List<Notification> findByUserAndSeenFalseOrderByDateDesc(AIUser user, Pageable pageable);

  @Modifying
  @NativeQuery("delete from notification where user_id = ?1")
  public void deleteOnUserDelete(Long userId);
}
