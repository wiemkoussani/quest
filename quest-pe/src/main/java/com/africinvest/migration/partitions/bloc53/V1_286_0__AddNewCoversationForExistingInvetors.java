package com.africinvest.migration.partitions.bloc53;

import com.africinvest.erp.domain.chat.Conversation;
import com.africinvest.erp.domain.chat.ConversationMember;
import com.africinvest.erp.domain.chat.ConversationMemberId;
import com.africinvest.erp.domain.chat.Member;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.repository.chat.ConversationMemberRepository;
import com.africinvest.erp.repository.chat.ConversationRepository;
import com.africinvest.erp.repository.chat.IMemberRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import jakarta.transaction.Transactional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_286_0__AddNewCoversationForExistingInvetors extends BaseJavaMigration {

  private final IMemberRepository memberRepository = SpringUtility.getBean(
      IMemberRepository.class);
  private final ConversationRepository conversationRepository = SpringUtility.getBean(
      ConversationRepository.class);

  private final ConversationMemberRepository conversationMemberRepository = SpringUtility.getBean(
      ConversationMemberRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    List<Member> usersMembers = memberRepository.findByType("AI_USER");
    List<Member> investorsMembers = memberRepository.findByType("INVESTOR");
    List<Conversation> conversationsToBeSaved = new ArrayList<>();
    List<ConversationMember> conversationMembersToBeSaved = new ArrayList<>();

    investorsMembers.forEach(investorMember -> {
      Conversation conversation = new Conversation();
      conversation.setGroup(true);
      conversation.setName(((Investor) investorMember.getMember()).getInvestorEntity().getName());

      conversationsToBeSaved.add(conversation);

    });
    List<Conversation> savedConversations = conversationRepository.saveAll(conversationsToBeSaved);
    for (int i = 0; i < savedConversations.size(); i++) {
      ConversationMember investorConversationMember = new ConversationMember(
          new ConversationMemberId(savedConversations.get(i).getId(), investorsMembers.get(i).getId()));
      investorConversationMember.setAdmin(false);
      investorConversationMember.setConversation(savedConversations.get(i));
      investorConversationMember.setMember(investorsMembers.get(i));
      investorConversationMember.setConversationMuted(false);
      conversationMembersToBeSaved.add(investorConversationMember);
      addUsersMembers(usersMembers, conversationMembersToBeSaved, savedConversations.get(i));

    }

    conversationMemberRepository.saveAll(conversationMembersToBeSaved);
  }

  private void addUsersMembers(List<Member> usersMembers, List<ConversationMember> conversationMembersToBeSaved,
      Conversation conversation) {
    usersMembers.forEach(usersMember -> {
      ConversationMember userConversationMember = new ConversationMember(
          new ConversationMemberId(conversation.getId(), usersMember.getId()));
      userConversationMember.setAdmin(false);
      userConversationMember.setConversation(conversation);
      userConversationMember.setMember(usersMember);
      userConversationMember.setConversationMuted(false);
      conversationMembersToBeSaved.add(userConversationMember);
    });
  }


}
