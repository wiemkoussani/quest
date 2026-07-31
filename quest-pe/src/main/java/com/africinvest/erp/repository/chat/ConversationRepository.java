package com.africinvest.erp.repository.chat;

import com.africinvest.erp.domain.chat.Conversation;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {


  @NativeQuery("select distinct conversation.* from conversation, conversation_left_member conversationLeftMember" +
      "   where conversation.id = conversationLeftMember.conversationId and conversationLeftMember.new_member_id = ?1 " +
      "and conversation.isGroup=true")
  List<Long> findLeftConversationsIdsByMemberIn(Long id);

  @Query(value = "select conversation from Conversation as conversation where conversation.id in ?1 and conversation.isGroup = false")
  List<Conversation> findByIdAndIsGroupIsFalse(List<Long> ids);

  @NativeQuery("SELECT * FROM conversation WHERE id IN (SELECT conversation_id FROM message WHERE id IN (:messagesIds))")
  List<Conversation> findConversationsByMessagesIn(@Param("messagesIds") Set<Long> messagesIds);

  @NativeQuery("select distinct conversation.* from conversation, conversation_member conversationMember" +
      "   where conversation.id = conversationMember.conversation_id and conversationMember.new_member_id = ?2  and " +
      "conversation.name  LIKE %?1% and conversation.isGroup=true")
  List<Conversation> findPartialByWordSearch(String word, Long memberId, Pageable pageable);

  @NativeQuery("select count(distinct conversation.id) from conversation , conversation_member conversationMember" +
      "   where conversation.id = conversationMember.conversation_id and conversationMember.new_member_id = ?2  and " +
      "conversation.name  LIKE %?1% and conversation.isGroup=true")
  Long countGroupConversations(String word, Long memberId);

  @NativeQuery("select distinct conversation.* from conversation, conversation_member conversationMember, member" +
      " where conversation.id = conversationMember.conversation_id and conversationMember.new_member_id = member.id " +
      "and (member.member_type = 'INVESTOR' or member.member_type = 'VEHICLE')")
  List<Conversation> findInvestorConversations();

  @NativeQuery("select C.* " +
      "from conversation C " +
      "join conversation_member CM on C.id = CM.conversation_id " +
      "join member M on M.id = CM.new_member_id " +
      "where M.member_id = ?1 and M.member_type = ?2 LIMIT 1")
  Conversation findByInvestorId(Long investorId, String memberType);


  List<Conversation> findAllByIdIn(List<Long> ids);

  @NativeQuery("""
       SELECT DISTINCT cm1.conversation_id
               FROM conversation_member cm1
                        JOIN member m ON m.id = cm1.new_member_id
                        JOIN chat_bot_member cbm ON m.member_id = cbm.id
               WHERE m.member_type = 'CHATBOT_MEMBER'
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
      """)
  Long findChatBotConversationByMemberId(Long memberId);
}
