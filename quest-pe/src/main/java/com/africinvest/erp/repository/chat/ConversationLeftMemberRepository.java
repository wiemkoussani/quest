package com.africinvest.erp.repository.chat;

import com.africinvest.erp.domain.chat.ConversationLeftMember;
import com.africinvest.erp.domain.chat.ConversationMemberId;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;

public interface ConversationLeftMemberRepository extends JpaRepository<ConversationLeftMember, ConversationMemberId> {

  ConversationLeftMember findByIdConversationAndMember_Id(Long conversationId, Long memberId);

  Set<ConversationLeftMember> findByIdConversation(Long conversationId);


  @NativeQuery("select CLM.* from conversation_left_member CLM  where new_member_id=?1")
  List<ConversationLeftMember> findCurrentMemberLeftConversationMembers(Long currentMemberId);

  @Modifying
  @NativeQuery("UPDATE conversation_left_member  SET new_member_id = ?1 WHERE new_member_id = ?2")
  void updateLeftMembers(Long newMemberId, Long oldMemberId);

  @Modifying
  @Transactional
  void deleteByMemberIdIn(List<Long> membersIds);
}
