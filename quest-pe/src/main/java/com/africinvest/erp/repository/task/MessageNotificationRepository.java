package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.ManualTask;
import com.africinvest.erp.domain.task.MessageNotification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.NotificationTaskTypeEnum;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface MessageNotificationRepository extends CrudRepository<MessageNotification, Long> {

  public Long countAllBySeenFalseAndReceiverAndMessageNotNull(AIUser user);

  public Long countAllBySeenFalseAndReceiverAndManualTaskNotNull(AIUser user);

  public Long countAllBySeenFalseAndReceiverAndMissionTaskNotNull(AIUser user);

  public Long countAllBySeenFalseAndReceiverAndExpenseTaskNotNull(AIUser user);

  public Long countAllBySeenFalseAndReceiverAndNotificationTypeIsNot(AIUser user,
      NotificationTaskTypeEnum notificationType);

  public Long countAllBySeenFalseAndReceiverAndNotificationTypeIsNotIn(AIUser user,
      List<NotificationTaskTypeEnum> notificationTypes);

  public List<MessageNotification> findMessageNotificationsByReceiver(AIUser receiver);

  @Modifying
  @Query(value = "update MessageNotification set seen = true where receiver = ?1 and message is not null")
  public void markMessagesSeenByUser(AIUser user);

  @Modifying
  @Query(value = "update MessageNotification set seen = true where receiver = ?1 and message is null")
  public void markTaskSeenByUser(AIUser user);

  @Modifying
  @Query(value = "update MessageNotification set seen = true where manualTask = ?1")
  public void markTaskSeenByTask(ManualTask task);

  @NativeQuery("SELECT COUNT(mn.id) FROM message_notification mn " +
      "JOIN ai_users u ON mn.receiver_id = u.id " +
      "WHERE mn.seen = false AND mn.chatMessage_id IS NOT NULL " +
      "AND u.login = ?1")
  Long countUnseenChatMessagesByUserLogin(String login);

  @Modifying
  @Query(value = "update MessageNotification set seen = true where receiver = ?1 and chatMessage is not null")
  public void markChatMessagesSeenByUser(AIUser user);

  @NativeQuery("select * from message_notification where notificationType= ?1 and seen=false and receiver_id= ?2")
  public List<MessageNotification> findByNotificationTypeAndSeenFalseAndReceiver(
      String notificationTypeEnum, Long receiver);

  Long countAllBySeenFalseAndReceiverAndCommentNotNull(AIUser user);

  void deleteByManualTask_IdIn(Collection<Long> ids);
}
