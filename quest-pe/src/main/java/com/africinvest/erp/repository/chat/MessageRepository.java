package com.africinvest.erp.repository.chat;

import com.africinvest.erp.domain.chat.Message;
import java.util.Date;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;


public interface MessageRepository extends JpaRepository<Message, Long> {

  @NativeQuery("select * from message where conversation_id = ?1")
  List<Message> findByConversation_Id(Long conversationId);

  @NativeQuery("select * from message where conversation_id = ?1 and sendingTime <= ?2")
  List<Message> findByConversation_IdAndBeforeMemberLeftGroup(Long conversationId,
      Date dateOnWhichMemberLeftGroup);

  Page<Message> findByConversation_IdOrderBySendingTimeDesc(Long conversationId,
      Pageable pageable);

  List<Message> findAllByConversation_IdOrderBySendingTimeDesc(Long conversationId);

  @NativeQuery("SELECT DISTINCT m.* FROM message m INNER JOIN message__documents md ON m.id = md.message_id WHERE m.conversation_id = ?1 and isDeleted = false")
  List<Message> findByConversation_IdAndDocumentsNotNullAndDeletedIsFalse(Long conversationId);

  @NativeQuery("SELECT DISTINCT m.*  FROM message m INNER JOIN message__documents md ON m.id = md.message_id WHERE m.conversation_id = ?1 and isDeleted = false and sendingTime >= ?2")
  List<Message> findByConversation_IdAndDocumentsNotNullAndDeletedIsFalseAndAfterDateOnWhichMemberDeleteConversation(Long conversationId,
      Date dateOnWhichMemberDeleteConversation);

  @NativeQuery("SELECT DISTINCT m.*  FROM message m INNER JOIN message__documents md ON m.id = md.message_id WHERE m.conversation_id = ?1 and sendingTime <= ?2 and isDeleted = false")
  List<Message> findByConversation_IdAndDocumentsNotNullBeforeMemberLeftGroupAndDeletedIsFalse(
      Long conversationId,
      Date dateOnWhichMemberLeftGroup);

  @NativeQuery("SELECT DISTINCT m.*  FROM message m INNER JOIN message__documents md ON m.id = md.message_id WHERE m.conversation_id = ?1 and sendingTime <= ?2 and isDeleted = false and sendingTime >= ?3")
  List<Message> findByConversation_IdAndDocumentsNotNullBeforeMemberLeftGroupAndDeletedIsFalseAndAfterDateOnWhichMemberDeleteConversation(
      Long conversationId,
      Date dateOnWhichMemberLeftGroup,
      Date dateOnWhichMemberDeleteConversation);

  @NativeQuery("select * from message where conversation_id = ?1 and sendingTime <= ?2 and sendingTime >= ?3")
  List<Message> findByConversation_IdAndBeforeMemberLeftGroupAndAfterDateOnWhichMemberHasDeletedConversation(Long conversationId,
      Date dateOnWhichMemberLeftGroup, Date dateOnWhichMemberHasDeletedConversation);


  @NativeQuery("select * from message where conversation_id = ?1 and sendingTime >= ?2")
  List<Message> findByConversation_IdAndAfterDateOnWhichMemberHasDeletedConversation(Long conversationId,
      Date dateOnWhichMemberHasDeletedConversation);

  @NativeQuery("""
      SELECT COUNT(msg.id), msg.conversation_id, cm.new_member_id
      FROM message AS msg
               JOIN conversation_member AS cm ON msg.conversation_id = cm.conversation_id
      WHERE msg.sendingTime > (
          SELECT date_on_which_member_delete_conversation
          FROM conversation_member
          WHERE conversation_member.conversation_id = msg.conversation_id
            AND conversation_member.new_member_id = cm.new_member_id
      )
      GROUP BY msg.conversation_id, cm.new_member_id
      UNION
      SELECT COUNT(msg.id), msg.conversation_id, cm.new_member_id
      FROM message AS msg
               JOIN conversation_member AS cm ON msg.conversation_id = cm.conversation_id
      WHERE  date_on_which_member_delete_conversation IS NULL
      GROUP BY msg.conversation_id, cm.new_member_id;\
      """)
  List<Object[]> countMessagesAfterDateOnWhichMemberHasDeletedConversation();

  Page<Message> findByConversation_IdAndSendingTimeBeforeOrderBySendingTimeDesc(Long conversationId, Date dateOnWhichMemberLeftGroup,
      Pageable page);

  Page<Message> findByConversation_IdAndSendingTimeBeforeAndSendingTimeAfterOrderBySendingTimeDesc(Long conversationId,
      Date dateOnWhichMemberLeftGroup, Date dateOnWhichMemberDeleteConversation, Pageable page);

  Page<Message> findByConversation_IdAndSendingTimeAfterOrderBySendingTimeDesc(Long conversationId,
      Date dateOnWhichMemberDeleteConversation, Pageable page);

  @Modifying
  @NativeQuery("update message m set m.new_member_id =?1 where m.new_member_id = ?2")
  void updateMembers(Long newMemberId, Long oldMemberId);

  @Modifying
  @NativeQuery("update message__reactions m set m.member_id =?1 where m.member_id = ?2")
  void updateMessageReactionsMembers(Long newMemberId, Long oldMemberId);

  @Modifying
  @NativeQuery("update Message_UpdatedMembers set USER_ID = ?1 where USER_ID = ?2")
  void updateMessage_UpdatedMembers(Long newMemberId, Long oldMemberId);

  @Modifying
  @NativeQuery("update Message_MentionedMembers set USER_ID = ?1 where USER_ID = ?2")
  void updateMessage_MentionedMembers(Long newMemberId, Long oldMemberId);

  void deleteByConversationIdIn(List<Long> conversationIds);
}
