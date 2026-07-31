package com.africinvest.erp.repository.chat;

import com.africinvest.erp.domain.chat.ConversationMember;
import com.africinvest.erp.domain.chat.ConversationMemberId;
import jakarta.transaction.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConversationMemberRepository extends
    JpaRepository<ConversationMember, ConversationMemberId> {

  Set<ConversationMember> findByConversation_Id(Long id);

  @NativeQuery("SELECT CM1.conversation_id "
      + "FROM conversation_member CM1 "
      + "GROUP BY CM1.conversation_id "
      + "HAVING COUNT(DISTINCT CM1.new_member_id) = :#{#memberIds.size()} "
      + "AND SUM(CASE WHEN CM1.new_member_id IN :memberIds THEN 1 ELSE -1 END) = :#{#memberIds.size()}")
  List<Long> findConversationsByExactMemberIds(@Param("memberIds") Set<Long> memberIds);

  @NativeQuery("""
      WITH group_conversations_ids AS (
          SELECT DISTINCT res.conversation_id
          FROM (
                   SELECT CM2.*
                   FROM conversation_member CM1
                            JOIN conversation_member CM2 ON CM1.conversation_id = CM2.conversation_id
                   WHERE CM1.new_member_id = ?1
               ) res
                   JOIN conversation c ON res.conversation_id = c.id
          WHERE c.isGroup = true AND LOWER(c.name) LIKE LOWER(CONCAT('%', ?2, '%'))
      ),
           direct_conversations_ids AS (
               SELECT DISTINCT cm1.conversation_id
               FROM conversation_member cm1
                        JOIN member m ON m.id = cm1.new_member_id
                        JOIN ai_users ai ON m.member_id = ai.id
               WHERE m.member_type = 'AI_USER'
                 AND (LOWER(ai.firstName) LIKE LOWER(CONCAT('%', ?2, '%')) OR LOWER(ai.lastName) LIKE LOWER(CONCAT('%', ?2, '%')))
                 AND m.id != ?1
                 AND cm1.conversation_id IN (
                   SELECT DISTINCT res.conversation_id
                   FROM (
                            SELECT CM2.*
                            FROM conversation_member CM1
                                     JOIN conversation_member CM2 ON CM1.conversation_id = CM2.conversation_id
                            WHERE CM1.new_member_id = ?1
                        ) res
                            JOIN conversation c ON res.conversation_id = c.id
                   WHERE c.isGroup = false
               )
           ),
           deleted_direct_conversations_ids AS (
               SELECT DISTINCT cm1.conversation_id
               FROM conversation_member cm1
                        JOIN member m ON m.id = cm1.new_member_id
                        JOIN deleted_member dm ON m.member_id = dm.id
               WHERE m.member_type = 'DELETED_MEMBER'
                 AND LOWER(dm.name) LIKE LOWER(CONCAT('%', ?2, '%'))\s
                 AND m.id != ?1
                 AND cm1.conversation_id IN (
                   SELECT DISTINCT res.conversation_id
                   FROM (
                            SELECT CM2.*
                            FROM conversation_member CM1
                                     JOIN conversation_member CM2 ON CM1.conversation_id = CM2.conversation_id
                            WHERE CM1.new_member_id = ?1
                        ) res
                            JOIN conversation c ON res.conversation_id = c.id
                   WHERE c.isGroup = false
               )
           ),
           self_conversations_id AS (
               SELECT DISTINCT cm1.conversation_id
               FROM conversation_member cm1
                        JOIN member m ON m.id = cm1.new_member_id
                        JOIN ai_users ai ON m.member_id = ai.id
               WHERE m.member_type = 'AI_USER'
                 AND (LOWER(ai.firstName) LIKE LOWER(CONCAT('%', ?2, '%')) OR LOWER(ai.lastName) LIKE LOWER(CONCAT('%', ?2, '%')))
                 AND cm1.conversation_id IN (
                   SELECT CM1.conversation_id
                   FROM conversation_member CM1
                   WHERE CM1.conversation_id IN (
                       SELECT CM2.conversation_id
                       FROM conversation_member CM2
                                JOIN conversation c ON c.id = CM2.conversation_id
                       WHERE c.isGroup = false
                       GROUP BY CM2.conversation_id
                       HAVING COUNT(DISTINCT CM2.new_member_id) = 1
                   )
                     AND CM1.new_member_id = ?1
               )
           )
      
      SELECT DISTINCT cm.*,c.dateOfLastMessage
      FROM (
               SELECT distinct conversation_id FROM group_conversations_ids
               UNION ALL
               SELECT distinct conversation_id FROM direct_conversations_ids
               UNION ALL
               SELECT distinct conversation_id FROM self_conversations_id
               UNION ALL
               SELECT distinct conversation_id FROM deleted_direct_conversations_ids
      
           ) all_conversations, conversation_member cm, conversation c where cm.conversation_id = all_conversations.conversation_id
                                                                        and c.id = cm.conversation_id
                                                                        and cm.new_member_id = ?1  \
      and (c.dateOfLastMessage > cm.date_on_which_member_delete_conversation or cm.date_on_which_member_delete_conversation is null) \
      order by c.dateOfLastMessage desc""")
  List<ConversationMember> findCurrentMemberConversationMembers(Long currentMemberId, String searchTerm, Pageable pageable);

  Optional<ConversationMember> findByConversation_IdAndMember_Id(Long conversationId,
      Long memberId);

  @Modifying
  @Transactional
  @NativeQuery("update conversation_member cm set cm.conversationMuted=?3 where cm.conversation_id=?1 and cm.new_member_id=?2")
  void muteConversation(Long conversationId, Long memberId, boolean mute);

  @Modifying
  @NativeQuery("update conversation_member cm set cm.dateOfSight=?3 where cm.conversation_id=?1 and cm.new_member_id=?2")
  void setConversationsSeen(Long conversationId, Long memberId, Date dateOfSight);

  @Modifying
  @Query("update ConversationMember cm set cm.dateOfSight=null where cm.conversation.id=?1")
  void setSeenToNull(Long conversationId);

  @Modifying
  @NativeQuery("UPDATE conversation_member  SET new_member_id = ?1 WHERE new_member_id = ?2 ")
  void updateMembers(Long newMemberId, Long oldMemberId);

  @NativeQuery("select CM.new_member_id " +
      "from conversation_member CM " +
      "join member M on M.id = CM.new_member_id " +
      "where  M.member_type = ?1")
  List<Long> findMemberIdsWithConversationsByType(String memberType);

  @Modifying
  @Transactional
  void deleteByMemberIdIn(List<Long> membersIds);

  List<ConversationMember> findByMemberIdIn(List<Long> membersIds);

}
