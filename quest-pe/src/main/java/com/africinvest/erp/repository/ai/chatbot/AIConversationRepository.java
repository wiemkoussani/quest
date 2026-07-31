package com.africinvest.erp.repository.ai.chatbot;

import com.africinvest.erp.domain.ai.chatbot.conversation.AIConversation;
import com.africinvest.erp.domain.ai.chatbot.conversation.ConversationMode;
import com.africinvest.erp.domain.userManagement.AIUser;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AIConversationRepository extends JpaRepository<AIConversation, Long> {


  @Query("""
    SELECT c
    FROM AIConversation c
    WHERE c.user = :user
      AND c.conversationMode IN :modes
      ORDER BY c.lastSeenAt DESC
""")
  List<AIConversation> findByUserAndModesOrderByLastSeenAtDesc(
          @Param("user") AIUser user,
          @Param("modes") List<ConversationMode> modes
  );


  @EntityGraph(value = "conversation.withAll")
  @Query("SELECT c FROM AIConversation c WHERE c.id = :id")
  Optional<AIConversation> findByIdWithLazyChildrenLoaded(@Param("id") Long id);

  @Modifying
  @Transactional
  @Query("UPDATE AIConversation c SET c.modifiedAt = :modifiedAtTimestamp, c.lastSeenAt = :lastSeenAtTimestamp WHERE c.id = :id")
  void updateTimestamps(@Param("id") Long id, @Param("modifiedAtTimestamp") LocalDateTime modifiedAtTimestamp, @Param("lastSeenAtTimestamp") LocalDateTime lastSeenAtTimestamp);

}
