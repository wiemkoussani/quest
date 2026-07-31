package com.africinvest.migration.partitions.bloc66;

import com.africinvest.erp.domain.chat.Conversation;
import com.africinvest.erp.domain.chat.ConversationMember;
import com.africinvest.erp.domain.chat.ConversationMemberId;
import com.africinvest.erp.domain.chat.Member;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.repository.chat.ConversationMemberRepository;
import com.africinvest.erp.repository.chat.ConversationRepository;
import com.africinvest.erp.repository.chat.IMemberRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class V1_329_0__AddNewCoversationForExistingInvetorVehicles extends BaseJavaMigration {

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
    List<Member> investorVehiclesMembers = memberRepository.findByType("VEHICLE");
    List<Long> memberIdsWithConversations = conversationMemberRepository.findMemberIdsWithConversationsByType("VEHICLE");
    investorVehiclesMembers = investorVehiclesMembers.stream()
        .filter(investorVehiclesMember -> !memberIdsWithConversations.contains(investorVehiclesMember.getId()))
        .collect(Collectors.toList());
    List<Conversation> conversationsToBeSaved = new ArrayList<>();
    List<ConversationMember> conversationMembersToBeSaved = new ArrayList<>();

    investorVehiclesMembers.forEach(investorVehicleMember -> {
      Conversation conversation = new Conversation();
      conversation.setGroup(true);
      conversation.setName(((InvestorVehicle) investorVehicleMember.getMember()).getName());

      conversationsToBeSaved.add(conversation);

    });
    List<Conversation> savedConversations = conversationRepository.saveAll(conversationsToBeSaved);
    for (int i = 0; i < savedConversations.size(); i++) {
      ConversationMember investorVehicleConversationMember = new ConversationMember(new ConversationMemberId(savedConversations.get(i).getId(), investorVehiclesMembers.get(i).getId()));
      investorVehicleConversationMember.setAdmin(false);
      investorVehicleConversationMember.setConversation(savedConversations.get(i));
      investorVehicleConversationMember.setMember(investorVehiclesMembers.get(i));
      investorVehicleConversationMember.setConversationMuted(false);
      conversationMembersToBeSaved.add(investorVehicleConversationMember);
      addUsersMembers(usersMembers, conversationMembersToBeSaved, savedConversations.get(i));

    }

    conversationMemberRepository.saveAll(conversationMembersToBeSaved);
  }

  private void addUsersMembers(List<Member> usersMembers, List<ConversationMember> conversationMembersToBeSaved, Conversation conversation) {
    usersMembers.forEach(usersMember -> {
      ConversationMember userConversationMember = new ConversationMember(new ConversationMemberId(conversation.getId(), usersMember.getId()));
      userConversationMember.setAdmin(false);
      userConversationMember.setConversation(conversation);
      userConversationMember.setMember(usersMember);
      userConversationMember.setConversationMuted(false);
      conversationMembersToBeSaved.add(userConversationMember);
    });
  }


}
