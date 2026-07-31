package com.africinvest.erp.repository.ai.chatbot;

import com.africinvest.erp.domain.ai.chatbot.message.AIMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AIMessageRepository extends JpaRepository<AIMessage, Long> {


    @Query("SELECT m FROM AIMessage m WHERE m.conversation.id = :conversationId ORDER BY m.timestamp ASC")
    List<AIMessage> findLastMessages(
            @Param("conversationId") Long conversationId,
            Pageable pageable
    );
    @Query("SELECT m FROM AIMessage m WHERE m.conversation.id = :conversationId AND m.timestamp > :time ORDER BY m.timestamp ASC")
    List<AIMessage> getAIMessageByTimestampAfter(
            @Param("conversationId") Long conversationId,
            @Param("time") LocalDateTime time
    );

    List<AIMessage> findByConversationId(Long conversationId);

    List<AIMessage> findByConversationIdOrderByTimestampAsc(Long conversationId);
}
