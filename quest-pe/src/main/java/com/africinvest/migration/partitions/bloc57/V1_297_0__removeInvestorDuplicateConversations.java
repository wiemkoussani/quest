package com.africinvest.migration.partitions.bloc57;

import com.africinvest.erp.domain.chat.Conversation;
import com.africinvest.erp.domain.chat.ConversationMember;
import com.africinvest.erp.domain.chat.Member;
import com.africinvest.erp.repository.chat.*;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class V1_297_0__removeInvestorDuplicateConversations extends BaseJavaMigration {

    private final IMemberRepository memberRepository = SpringUtility.getBean(
            IMemberRepository.class);

    private final ConversationRepository conversationRepository = SpringUtility.getBean(
            ConversationRepository.class);

    private final ConversationMemberRepository conversationMemberRepository = SpringUtility.getBean(
            ConversationMemberRepository.class);

    private final ConversationLeftMemberRepository conversationLeftMemberRepository = SpringUtility.getBean(
            ConversationLeftMemberRepository.class);

    private final MessageRepository messageRepository = SpringUtility.getBean(MessageRepository.class);



    @Override
    @Transactional
    public void migrate(Context context) throws Exception {
        // Fetch all duplicated investor member IDs
        List<Long> investorsIds = memberRepository.findAllDuplicatedInvestorMembersIds();

        // Collect all members to be removed
        List<Long> memberIdsToRemove = new ArrayList<>();
        List<Long> conversationIdsToRemove = new ArrayList<>();
        List<Long> conversationLeftMemberIds = new ArrayList<>();

        for (Long investorId : investorsIds) {
            List<Member> membersToBeRemoved = memberRepository.findAllMembersToBeRemoved(investorId);

            // Collect member IDs to be removed
            for (Member member : membersToBeRemoved) {
                memberIdsToRemove.add(member.getId());
            }
            // Fetch conversation members and conversations in bulk
            List<ConversationMember> conversationMembers = conversationMemberRepository.findByMemberIdIn(memberIdsToRemove);
            Map<Long, List<ConversationMember>> conversationMemberMap = conversationMembers.stream()
                    .collect(Collectors.groupingBy(cm -> cm.getConversation().getId()));
            for (Long conversationId : conversationMemberMap.keySet()) {
                conversationIdsToRemove.add(conversationId);
            }
            // Collect conversation IDs for later deletion
            List<Conversation> conversationsToRemove = conversationRepository.findAllByIdIn(conversationIdsToRemove);
            for (Conversation conversation : conversationsToRemove) {
                conversationLeftMemberIds.add(conversation.getId());
            }

            // Perform bulk delete operations
            conversationMemberRepository.deleteByMemberIdIn(memberIdsToRemove);
            messageRepository.deleteByConversationIdIn(conversationIdsToRemove);
            memberRepository.deleteByIdIn(memberIdsToRemove);
            conversationRepository.deleteAll(conversationsToRemove);
        }

        // Final cleanup of leftover conversation members
        conversationLeftMemberRepository.deleteByMemberIdIn(conversationLeftMemberIds);
    }
}