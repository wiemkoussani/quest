package com.africinvest.erp.repository.chat;

import com.africinvest.erp.domain.chat.ChatBotMember;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatBotMemberRepository extends JpaRepository<ChatBotMember, Long> {

  List<ChatBotMember> findChatBotMembersByName(String name);
}
