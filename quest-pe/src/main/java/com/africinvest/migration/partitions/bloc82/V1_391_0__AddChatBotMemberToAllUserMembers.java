package com.africinvest.migration.partitions.bloc82;

import com.africinvest.erp.domain.chat.ChatBotMember;
import com.africinvest.erp.domain.chat.Conversation;
import com.africinvest.erp.domain.chat.ConversationMember;
import com.africinvest.erp.domain.chat.ConversationMemberId;
import com.africinvest.erp.domain.chat.Member;
import com.africinvest.erp.repository.chat.ChatBotMemberRepository;
import com.africinvest.erp.repository.chat.ConversationMemberRepository;
import com.africinvest.erp.repository.chat.ConversationRepository;
import com.africinvest.erp.repository.chat.IMemberRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_391_0__AddChatBotMemberToAllUserMembers extends BaseJavaMigration {

  private final IMemberRepository memberRepository = SpringUtility.getBean(
      IMemberRepository.class);
  private final ChatBotMemberRepository chatBotMemberRepository = SpringUtility.getBean(
      ChatBotMemberRepository.class);
  private final ConversationRepository conversationRepository = SpringUtility.getBean(
      ConversationRepository.class);

  private final ConversationMemberRepository conversationMemberRepository = SpringUtility.getBean(
      ConversationMemberRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    List<ChatBotMember> chatBotMembers = chatBotMemberRepository.findChatBotMembersByName("Quest Chat Bot");
    if (chatBotMembers.isEmpty()) {
      ChatBotMember chatBotMember = chatBotMemberRepository.save(new ChatBotMember(null, "Quest Chat Bot"));
      Member member = memberRepository.save(new Member(chatBotMember));
      List<Member> usersMembers = memberRepository.findByType("AI_USER");
      List<Conversation> conversationsToBeSaved = new ArrayList<>();
      List<ConversationMember> conversationMembersToBeSaved = new ArrayList<>();
      usersMembers.forEach(userMember -> {
        Conversation conversation = new Conversation();
        conversation.setGroup(false);
        conversation.setChatBot(true);
        conversation.setName(((ChatBotMember) member.getMember()).getName());

        conversationsToBeSaved.add(conversation);
      });
      List<Conversation> savedConversations = conversationRepository.saveAll(conversationsToBeSaved);

      for (int i = 0; i < savedConversations.size(); i++) {
        ConversationMember chatBotConversationMember = new ConversationMember(
            new ConversationMemberId(savedConversations.get(i).getId(), member.getId()));
        chatBotConversationMember.setAdmin(false);
        chatBotConversationMember.setConversation(savedConversations.get(i));
        chatBotConversationMember.setMember(member);
        chatBotConversationMember.setConversationMuted(false);
        conversationMembersToBeSaved.add(chatBotConversationMember);

        ConversationMember userConversationMember = new ConversationMember(
            new ConversationMemberId(savedConversations.get(i).getId(), usersMembers.get(i).getId()));
        userConversationMember.setAdmin(false);
        userConversationMember.setConversation(savedConversations.get(i));
        userConversationMember.setMember(usersMembers.get(i));
        userConversationMember.setConversationMuted(false);
        conversationMembersToBeSaved.add(userConversationMember);

      }
      conversationMemberRepository.saveAll(conversationMembersToBeSaved);
    }
  }
}
