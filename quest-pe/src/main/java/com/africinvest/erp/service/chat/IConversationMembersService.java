package com.africinvest.erp.service.chat;

import com.africinvest.erp.domain.chat.Conversation;
import com.africinvest.erp.domain.chat.ConversationMember;
import com.africinvest.erp.domain.chat.Member;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.chat.ConversationDto;
import com.africinvest.erp.dto.chat.MemberDto;
import com.africinvest.erp.dto.chat.MessageDto;
import com.africinvest.erp.dto.chat.MessageSeenDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.MemberNotFoundException;
import com.africinvest.erp.exception.OperationNotAuthorizedException;
import org.springframework.data.domain.PageRequest;

import jakarta.transaction.Transactional;
import java.security.Principal;
import java.util.List;
import java.util.Set;

public interface IConversationMembersService {

  ConversationDto deleteMembersFromGroupConversation(Long conversationId,
                                                     List<Long> membersIds, Long currentMemberId, Principal principal)
      throws OperationNotAuthorizedException;

  MemberDto getMemberByLogin(Principal principal, QuestAppTypeEnum questAppTypeEnum) throws MemberNotFoundException;

  Set<MemberDto> getConversationMembers(Long conversationId, Long currentMemberId,
                                        Principal principal) throws OperationNotAuthorizedException;

  ResultListWrapper<MemberDto> getFilteredMembers(PageRequest pageRequest,
                                                  String searchTerm,
                                                  Long conversationId);

  ResultListWrapper<ConversationDto> getGroupsAsMembers(PageRequest pageRequest,
                                                        String searchTerm,
                                                        Long conversationId);

  ConversationDto addMember(Long conversationId, List<Long> addedMembersIds,
                            Long currentMemberId,
                            Principal principal) throws OperationNotAuthorizedException;

  List<MemberDto> getSearchedMembers(String word);

  Conversation findConversationById(Long conversationId);

  boolean checkAuthorization(Member member, Principal principal);

  Set<ConversationMember> createConversationMembers(Long conversationId,
                                                    Set<Member> members, Long... currentMemberId);

  Set<MemberDto> getMembersByConversationId(Long conversationId);

  Set<MemberDto> getLeftMembersByConversationId(Long conversationId);

  List<Member> getDeletedMembers(MessageDto dto);

  List<Member> getAddedMembers(MessageDto dto);

  List<Member> getOldMembers(List<Member> conversationMembers, List<Member> addedMembers);

  void muteConversation(Long conversationId, Long memberId, boolean mute, float muteDelay, Principal principal) throws OperationNotAuthorizedException;

  @Transactional
  void unmuteConversation(Long conversationId, Long memberId);

  @Transactional
  void setConversationSeen(Long conversationId, MessageSeenDto seenDto, Principal principal) throws OperationNotAuthorizedException;

  ResultListWrapper<MemberDto> getMembersPage(PageRequest pageRequest, String searchTerm, Long memberId, Principal principal) throws OperationNotAuthorizedException;

  void addNewUserToExistingInvestorConversations(AIUser aiUser);

  void addNewConversationToNewInvestor(Investor investor, InvestorDto investorDto);

  void addNewConversationToNewInvestorVehicle(InvestorVehicle investorVehicle);

  void deleteUserMember(AIUser user);

  void deleteInvestorMember(Investor investor);

  void deleteInvestorVehicleMember(Long investorVehicleId);

  void updateConversationForInvestorVehicle(InvestorVehicle savedInvestorVehicle);
}
