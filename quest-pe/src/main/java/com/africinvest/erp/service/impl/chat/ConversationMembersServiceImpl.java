package com.africinvest.erp.service.impl.chat;

import static java.util.stream.Collectors.toSet;

import com.africinvest.app.Application;
import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.converters.mappers.ConversationMapper;
import com.africinvest.erp.converters.mappers.MemberMapper;
import com.africinvest.erp.domain.chat.*;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.dto.chat.ConversationDto;
import com.africinvest.erp.dto.chat.MemberDto;
import com.africinvest.erp.dto.chat.MessageDto;
import com.africinvest.erp.dto.chat.MessageSeenDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.MemberNotFoundException;
import com.africinvest.erp.exception.OperationNotAuthorizedException;
import com.africinvest.erp.repository.chat.*;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import com.africinvest.erp.service.chat.IConversationMembersService;
import com.africinvest.utils.constants.TimeConstants;
import java.security.Principal;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConversationMembersServiceImpl implements IConversationMembersService {

  private static final Logger log = LoggerFactory.getLogger(Application.class);
  public static final int DEFAULT_MUTE_DELAY = 100;
  private final AIUserRepository aiUserRepository;
  private final ConversationRepository conversationRepository;
  private final ConversationLeftMemberRepository conversationLeftMemberRepository;
  private final ConversationMemberRepository conversationMemberRepository;
  private final ConversationMapper conversationMapper;
  private final MemberMapper memberMapper;
  private final IMemberRepository memberRepository;
  private final SimpMessagingTemplate simpMessagingTemplate;
  private final InvestorPortalSession investorPortalSession;
  private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
  private final InvestorPortalUserRepository investorPortalUserRepository;
  private final MessageRepository messageRepository;

  private final DeletedMemberRepository deletedMemberRepository;

  public static Duration convertToDuration(double hours) {
    // Convert fractional hours to minutes
    long minutes = (long) (hours * TimeConstants.MINUTE_IN_SECONDS);
    return Duration.ofMinutes(minutes);
  }

  @Override
  public ConversationDto addMember(Long conversationId, List<Long> addedMembersIds,
      Long currentMemberId,
      Principal principal) throws OperationNotAuthorizedException {

    Conversation conversation = findConversationById(conversationId);
    Member currentMember = memberRepository.findById(currentMemberId)
        .orElseThrow(OperationNotAuthorizedException::new);

    boolean isCurrentMember = conversation.getConversationMembers()
        .stream()
        .anyMatch(member -> member.getMember().getId().equals(currentMember.getId()));
    if (!isCurrentMember || !checkAuthorization(currentMember, principal)) {
      throw new OperationNotAuthorizedException();
    }
    List<Member> addedMembers = new ArrayList<>(memberRepository.findAllById(addedMembersIds));
    Set<Member> rejoiningMembers = findRejoiningMembers(addedMembers, conversationId);
    addedMembers.removeAll(rejoiningMembers);
    Set<Member> newMembersSet = new HashSet<>(addedMembers);
    Set<ConversationMember> conversationMembersToSave = createConversationMembers(conversationId,
        newMembersSet);
    List<ConversationMember> savedConversationMembers = conversationMemberRepository.saveAll(
        conversationMembersToSave);
    conversation.getConversationMembers().addAll(savedConversationMembers);
    ConversationDto dto = conversationMapper.conversationToConversationDto(conversation);
    dto.setMembers(getMembersByConversationId(conversation.getId()));
    return dto;
  }

  @Override
  public List<MemberDto> getSearchedMembers(String word) {
    return memberMapper.memberListToMemberDtoList(memberRepository.getSearchedMembers(word));
  }

  @Override
  public ConversationDto deleteMembersFromGroupConversation(Long conversationId, List<Long> membersIds,
      Long currentMemberId, Principal principal) throws OperationNotAuthorizedException {
    Set<ConversationMember> conversationMembers = conversationMemberRepository.findByConversation_Id(
        conversationId);
    Member member = memberRepository.findById(currentMemberId).orElse(null);
    if (member != null && member.getMember() instanceof AIUser) {
      if (!checkAuthorization(member, principal)
          || !checkIfPrincipalIsMemberOfGroupConversation(conversationMembers, principal, QuestAppTypeEnum.ERP)) {
        throw new OperationNotAuthorizedException();
      }
    } else if (member != null && member.getMember() instanceof Investor) {
      if (!checkAuthorization(member, principal)
          || !checkIfPrincipalIsMemberOfGroupConversation(conversationMembers, principal, QuestAppTypeEnum.INVESTOR)) {
        throw new OperationNotAuthorizedException();
      }
    }
    addDeletedMembersToConversationLeftMembers(conversationMembers, membersIds);
    ConversationDto conversationDto = conversationMapper.conversationToConversationDto(
        findConversationById(conversationId));
    Set<MemberDto> members = getConversationMembers(conversationId, currentMemberId, principal);
    conversationDto.setMembers(members);
    conversationDto.setCurrentMemberLeftGroup(membersIds.contains(currentMemberId));
    return conversationDto;
  }

  @Override
  public MemberDto getMemberByLogin(Principal principal, QuestAppTypeEnum questAppTypeEnum) throws MemberNotFoundException {

    if (questAppTypeEnum.equals(QuestAppTypeEnum.INVESTOR)) {
      return memberMapper.memberToMemberDto(memberRepository.findByMemberIdAndMemberType(investorPortalSession.getActiveInvestor().getId(),
          Boolean.TRUE.equals(investorPortalSession.getIsActiveVehicleInvestor()) ? "VEHICLE" : "INVESTOR"));
    } else if (questAppTypeEnum.equals(QuestAppTypeEnum.ERP)) {
      AIUser user = aiUserRepository.findByLogin(principal.getName());
      if (user != null) {
        return memberMapper.memberToMemberDto(memberRepository.findByMemberIdAndMemberType(user.getId(), "AI_USER"));
      } else {
        throw new MemberNotFoundException();
      }
    } else {
      throw new MemberNotFoundException();
    }
  }


  @Override
  public Set<MemberDto> getConversationMembers(Long conversationId, Long currentMemberId,
      Principal principal) throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(currentMemberId).orElse(null);
    if (!checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }
    Set<ConversationMember> conversationMembers = conversationMemberRepository.findByConversation_Id(
        conversationId);
    Set<ConversationLeftMember> conversationLeftMembers = conversationLeftMemberRepository.findByIdConversation(
        conversationId);
    if (member != null && member.getMember() instanceof AIUser) {
      if (!checkIfPrincipalIsMemberOfGroupConversation(conversationMembers, principal, QuestAppTypeEnum.ERP)
          && !checkIfPrincipalIsLeftMemberOfGroupConversation(conversationLeftMembers, principal, QuestAppTypeEnum.ERP)) {
        throw new OperationNotAuthorizedException();
      }
    } else if (member != null && member.getMember() instanceof Investor) {
      if (!checkIfPrincipalIsMemberOfGroupConversation(conversationMembers, principal, QuestAppTypeEnum.INVESTOR)
          && !checkIfPrincipalIsLeftMemberOfGroupConversation(conversationLeftMembers, principal, QuestAppTypeEnum.INVESTOR)) {
        throw new OperationNotAuthorizedException();
      }
    }
    Set<Long> filtredMembersIds = getMembersIds(conversationMembers);

    return memberRepository.findAllById(filtredMembersIds)
        .stream().map(
            memberMapper::memberToMemberDto
        )
        .collect(Collectors.toSet());
  }

  @Override
  @Transactional
  public ResultListWrapper<MemberDto> getFilteredMembers(PageRequest pageRequest,
      String searchTerm, Long conversationId) {
    Conversation conversation = findConversationById(conversationId);
    List<Member> conversationMembers = getMembersFromConversationMembers(conversation);
    List<Member> members = memberRepository.findPartialByWordSearch(searchTerm, conversationMembers, pageRequest).stream().toList();
    List<MemberDto> result = memberMapper.memberListToMemberDtoList(members);
    Long count = memberRepository.countByWordSearch(searchTerm, conversationMembers);
    return new ResultListWrapper<>(count, result);

  }

  @Override
  @Transactional
  public ResultListWrapper<ConversationDto> getGroupsAsMembers(PageRequest pageRequest,
      String searchTerm, Long memberId) {
    List<Conversation> groupConversations = conversationRepository.findPartialByWordSearch(searchTerm, memberId, pageRequest);
    List<Long> membersConversationsIds = conversationRepository.findLeftConversationsIdsByMemberIn(memberId);
    List<ConversationDto> filteredConversations = groupConversations.stream()
        .filter(conversation -> !membersConversationsIds.contains(conversation.getId()))
        .map(conversationMapper::conversationToConversationDto)
        .toList();
    Long count = conversationRepository.countGroupConversations(searchTerm, memberId);
    return new ResultListWrapper<>(count, filteredConversations);
  }

  @Override
  public Conversation findConversationById(Long conversationId) {
    return conversationRepository.findById(conversationId).orElse(null);
  }

  private List<Member> getMembersFromConversationMembers(Conversation conversation) {
    return conversation.getConversationMembers().stream()
        .map(ConversationMember::getMember)
        .toList();
  }

  @Override
  public boolean checkAuthorization(Member member, Principal principal) {
    if (member != null) {
      if (member.getMember() instanceof AIUser aiuser) {
        AIUser authenticatedUser = aiUserRepository.findByLogin(principal.getName());
        return (Objects.equals(authenticatedUser.getId(), aiuser.getId()));
      } else {
        if (member.getMember() instanceof Investor investor) {
          InvestorPortalUser authenticatedUser = investorPortalUserRepository.findByLogin(principal.getName());
          return authenticatedUser.getInvestors().contains(investor);
        }
      }
    }
    return false;
  }

  private Set<Member> findRejoiningMembers(List<Member> addedMembers, Long conversationId) {
    return addedMembers.stream()
        .flatMap(addedMember -> {
          ConversationLeftMember leftMember = conversationLeftMemberRepository
              .findByIdConversationAndMember_Id(conversationId, addedMember.getId());
          if (leftMember != null) {
            conversationLeftMemberRepository.delete(leftMember);
            conversationMemberRepository.save(new ConversationMember(
                new ConversationMemberId(leftMember.getId().getConversationId(),
                    leftMember.getMember().getId()),
                findConversationById(leftMember.getId().getConversationId()),
                leftMember.getMember(),
                false, false,
                leftMember.getDateOnWhichMemberDeleteConversation()
                , null
            ));
            return Stream.of(leftMember.getMember());
          }
          return Stream.empty();
        })
        .collect(Collectors.toSet());
  }

  @Override
  public Set<ConversationMember> createConversationMembers(Long conversationId,
      Set<Member> members, Long... currentMemberId) {
    Conversation conversation = findConversationById(conversationId);
    HashMap<Long, Member> map = new HashMap<>();
    members.forEach(
        member -> map.put(member.getId(),
            memberRepository.findById(member.getId()).orElse(null)));
    Set<ConversationMember> conversationMembers = map.entrySet().stream().map(
        entry -> {
          ConversationMember conversationMember = new ConversationMember();
          conversationMember.setId(new ConversationMemberId(conversationId, entry.getKey()));
          conversationMember.setConversation(conversation);
          conversationMember.setMember(entry.getValue());
          if (currentMemberId.length > 0) {
            conversationMember.setAdmin(entry.getKey().equals(currentMemberId[0]));
          }
          return conversationMember;
        }).collect(toSet());
    return new HashSet<>(conversationMembers);
  }

  @Override
  public Set<MemberDto> getMembersByConversationId(Long conversationId) {
    return conversationMemberRepository.findByConversation_Id(
            conversationId).stream()
        .map(member -> memberRepository.findById(member.getMember().getId()).orElse(null))
        .filter(Objects::nonNull)
        .map(memberMapper::memberToMemberDto)
        .collect(Collectors.toSet());


  }

  @Override
  public Set<MemberDto> getLeftMembersByConversationId(Long conversationId) {
    return conversationLeftMemberRepository.findByIdConversation(
            conversationId).stream()
        .map(ConversationLeftMember::getMember)
        .filter(Objects::nonNull)
        .map(memberMapper::memberToMemberDto)
        .collect(Collectors.toSet());
  }

  private boolean checkIfPrincipalIsMemberOfGroupConversation(
      Set<ConversationMember> conversationMembers, Principal principal, QuestAppTypeEnum questAppTypeEnum) {
    Set<Member> members;
    if (questAppTypeEnum.equals(QuestAppTypeEnum.ERP)) {
      AIUser aiuser = aiUserRepository.findByLogin(principal.getName());
      if (aiuser != null) {
        Member principalMember = memberRepository.findByMemberIdAndMemberType(aiuser.getId(), "AI_USER");
        members = conversationMembers.stream().map(ConversationMember::getMember).collect(toSet());
        return members.contains(principalMember);
      }
    } else if (questAppTypeEnum.equals(QuestAppTypeEnum.INVESTOR)) {

      Member principalMember = memberRepository.findByMemberIdAndMemberType(investorPortalSession.getActiveInvestor().getId(),
          Boolean.TRUE.equals(investorPortalSession.getIsActiveVehicleInvestor()) ? "VEHICLE" : "INVESTOR");
      members = conversationMembers.stream().map(ConversationMember::getMember).collect(toSet());
      return members.contains(principalMember);

    }
    return false;

  }

  private boolean checkIfPrincipalIsLeftMemberOfGroupConversation(
      Set<ConversationLeftMember> conversationLeftMembers, Principal principal, QuestAppTypeEnum questAppTypeEnum) {
    Set<Member> members = new HashSet<>();
    Member principalMember = new Member();
    if (questAppTypeEnum.equals(QuestAppTypeEnum.ERP)) {
      AIUser aiuser = aiUserRepository.findByLogin(principal.getName());
      principalMember = memberRepository.findByMemberIdAndMemberType(aiuser.getId(), "AI_USER");
      members = conversationLeftMembers.stream()
          .map(ConversationLeftMember::getMember)
          .collect(toSet());
    } else if (questAppTypeEnum.equals(QuestAppTypeEnum.INVESTOR)) {
      InvestorPortalUser investorUser = investorPortalUserRepository.findByLogin(principal.getName());
      principalMember = memberRepository.findByMemberIdAndMemberType(investorUser.getId(),
          Boolean.TRUE.equals(investorPortalSession.getIsActiveVehicleInvestor()) ? "VEHICLE" : "INVESTOR");
      members = conversationLeftMembers.stream()
          .map(ConversationLeftMember::getMember)
          .collect(toSet());
    }

    return members.contains(principalMember);
  }

  private Set<Long> getMembersIds(Set<ConversationMember> conversationMembers) {
    return conversationMembers.stream()
        .map(conversationMember -> conversationMember.getMember().getId())
        .collect(Collectors.toSet());
  }


  private void addDeletedMembersToConversationLeftMembers(Set<ConversationMember> conversationMembers,
      List<Long> membersIds) {
    Set<ConversationMember> filteredConversationMembers = conversationMembers.stream()
        .filter(conversationMember -> membersIds.contains(conversationMember.getMember().getId()))
        .collect(Collectors.toSet());
    filteredConversationMembers.forEach(conversationMember -> {
      conversationMemberRepository.delete(conversationMember);
      ConversationLeftMember conversationLeftMember = new ConversationLeftMember(
          new ConversationMemberId(conversationMember.getConversation().getId(),
              conversationMember.getMember().getId()),
          conversationMember.getConversation().getId(),
          conversationMember.getMember(),
          new Date(),
          conversationMember.getDateOnWhichMemberDeleteConversation()
      );
      conversationLeftMemberRepository.save(conversationLeftMember);
    });
  }

  @Override
  public List<Member> getDeletedMembers(MessageDto dto) {
    return dto.getMembersUpdates().stream()
        .map(memberMapper::memberDtoToMember).toList();
  }

  @Override
  public List<Member> getAddedMembers(MessageDto dto) {
    return dto.getMembersUpdates().stream()
        .map(memberMapper::memberDtoToMember).toList();
  }

  @Override
  public List<Member> getOldMembers(List<Member> conversationMembers, List<Member> addedMembers) {
    return conversationMembers.stream()
        .filter(member -> !addedMembers.contains(member))
        .toList();
  }

  @Override
  @Transactional
  public void muteConversation(Long conversationId, Long memberId, boolean mute, float muteDelay, Principal principal)
      throws OperationNotAuthorizedException {
    Duration duration = convertToDuration(muteDelay);
    Member member = memberRepository.findById(memberId).orElse(null);
    if (!checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }

    conversationMemberRepository.muteConversation(conversationId, memberId, mute);
    log.info("muted conversation");
    if (muteDelay != DEFAULT_MUTE_DELAY) {
      scheduler.schedule(() -> {
        try {
          log.info("Unmute Task Executing");
          unmuteConversation(conversationId, memberId);
        } catch (Exception e) {
          log.error("An error occurred", e);
        }
      }, duration.toMinutes(), TimeUnit.MINUTES);

    }
  }

  @Transactional
  @Override
  public void unmuteConversation(Long conversationId, Long memberId) {
    conversationMemberRepository.muteConversation(conversationId, memberId, false);
  }

  @Override
  @Transactional
  public void setConversationSeen(Long conversationId, MessageSeenDto seenDto, Principal principal) throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(seenDto.getMemberId()).orElse(null);
    if (!checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }
    Date dateOfSight = new Date(seenDto.getDateOfSight());
    conversationMemberRepository.setConversationsSeen(conversationId, seenDto.getMemberId(), dateOfSight);
    simpMessagingTemplate.convertAndSend("/topic/messages/" + conversationId,
        seenDto);
  }

  @Override
  public ResultListWrapper<MemberDto> getMembersPage(PageRequest pageRequest, String searchTerm, Long memberId, Principal principal)
      throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(memberId).orElse(null);
    if (!checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }
    List<Member> members = memberRepository.findByPage(searchTerm, pageRequest).getContent();
    List<MemberDto> membersDto = memberMapper.memberListToMemberDtoList(members);
    Long count = memberRepository.countMembers(searchTerm);
    return new ResultListWrapper<>(count, membersDto);
  }

  @Override
  @Transactional
  public void addNewUserToExistingInvestorConversations(AIUser aiUser) {
    Member member = memberRepository.save(new Member(aiUser));
    List<Conversation> conversations = conversationRepository.findInvestorConversations();
    List<ConversationMember> conversationMembersToBeSaved = new ArrayList<>();
    conversations.forEach(conversation -> conversationMembersToBeSaved.add(createConversationMember(conversation, member, false)));

    conversationMemberRepository.saveAll(conversationMembersToBeSaved);
    createChatBotConversationForNewUser(member);
  }

  @Transactional
  public void addNewConversationToNewInvestor(Investor investor, InvestorDto investorDto) {
    Member investorMember = memberRepository.save(new Member(investor));
    List<Member> usersMembers = memberRepository.findByType("AI_USER");

    Conversation conversation = new Conversation();
    conversation.setGroup(true);
    conversation.setName(investorDto.getInvestorEntity().getName());
    Conversation savedConversation = conversationRepository.save(conversation);

    List<ConversationMember> conversationMembersToBeSaved = new ArrayList<>(usersMembers.size() + 1);

    for (Member userMember : usersMembers) {
      conversationMembersToBeSaved.add(createConversationMember(savedConversation, userMember, false));
    }

    conversationMembersToBeSaved.add(createConversationMember(savedConversation, investorMember, false));

    conversationMemberRepository.saveAll(conversationMembersToBeSaved);
  }

  @Transactional
  public void addNewConversationToNewInvestorVehicle(InvestorVehicle investorVehicle) {
    Member investorMember = memberRepository.save(new Member(investorVehicle));
    List<Member> usersMembers = memberRepository.findByType("AI_USER");

    Conversation conversation = new Conversation();
    conversation.setGroup(true);
    conversation.setName(investorVehicle.getName());
    Conversation savedConversation = conversationRepository.save(conversation);

    List<ConversationMember> conversationMembersToBeSaved = new ArrayList<>(usersMembers.size() + 1);

    for (Member userMember : usersMembers) {
      conversationMembersToBeSaved.add(createConversationMember(savedConversation, userMember, false));
    }

    conversationMembersToBeSaved.add(createConversationMember(savedConversation, investorMember, false));

    conversationMemberRepository.saveAll(conversationMembersToBeSaved);
  }

  @Override
  @Transactional
  public void deleteUserMember(AIUser user) {
    DeletedMember deletedMember = deletedMemberRepository.save(new DeletedMember(null, "Deleted Member"));

    Member newMember = memberRepository.save(new Member(deletedMember));

    Member oldMember = memberRepository.findByMemberIdAndMemberType(user.getId(), "AI_USER");
    updateOldMemberByNewMember(oldMember, newMember);
  }

  @Override
  @Transactional
  public void deleteInvestorMember(Investor investor) {
    DeletedMember deletedMember = deletedMemberRepository.save(new DeletedMember(null, "Deleted Member"));

    Member newMember = memberRepository.save(new Member(deletedMember));

    Member oldMember = memberRepository.findByMemberIdAndMemberType(investor.getId(), "INVESTOR");

    Conversation conversation = conversationRepository.findByInvestorId(investor.getId(), "INVESTOR");
    conversation.setName(deletedMember.getName());

    updateOldMemberByNewMember(oldMember, newMember);

  }

  @Override
  @Transactional
  public void deleteInvestorVehicleMember(Long investorVehicleId) {
    DeletedMember deletedMember = deletedMemberRepository.save(new DeletedMember(null, "Deleted Member"));

    Member newMember = memberRepository.save(new Member(deletedMember));

    Member oldMember = memberRepository.findByMemberIdAndMemberType(investorVehicleId, "VEHICLE");

    Conversation conversation = conversationRepository.findByInvestorId(investorVehicleId, "VEHICLE");
    conversation.setName(deletedMember.getName());

    updateOldMemberByNewMember(oldMember, newMember);

  }

  @Override
  @Transactional
  public void updateConversationForInvestorVehicle(InvestorVehicle investorVehicle) {
    Conversation conversation = conversationRepository.findByInvestorId(investorVehicle.getId(), "VEHICLE");
    conversation.setName(investorVehicle.getName());
  }

  @Transactional
  public void updateOldMemberByNewMember(Member oldMember, Member newMember) {
    if (oldMember != null && newMember.getId() != null && oldMember.getId() != null) {
      conversationMemberRepository.updateMembers(newMember.getId(), oldMember.getId());

      conversationLeftMemberRepository.updateLeftMembers(newMember.getId(), oldMember.getId());
      messageRepository.updateMessage_UpdatedMembers(newMember.getId(), oldMember.getId());
      messageRepository.updateMessage_MentionedMembers(newMember.getId(), oldMember.getId());
      messageRepository.updateMembers(newMember.getId(), oldMember.getId());
      messageRepository.updateMessageReactionsMembers(newMember.getId(), oldMember.getId());
      memberRepository.deleteById(oldMember.getId());
    }
  }


  @Transactional
  public ConversationMember createConversationMember(Conversation conversation, Member member, boolean isAdmin) {
    ConversationMember conversationMember = new ConversationMember(new ConversationMemberId(conversation.getId(), member.getId()));
    conversationMember.setAdmin(isAdmin);
    conversationMember.setConversation(conversation);
    conversationMember.setMember(member);
    conversationMember.setConversationMuted(false);
    return conversationMember;
  }

  private void createChatBotConversationForNewUser(Member userMember) {
    List<Member> chatBotMembers = memberRepository.findByType("CHATBOT_MEMBER");
    List<ConversationMember> conversationMembersToBeSaved = new ArrayList<>();
    if (!chatBotMembers.isEmpty()) {
      Member chatBotMember = chatBotMembers.get(0);
      Conversation conversationToBeSaved = new Conversation();
      conversationToBeSaved.setGroup(false);
      conversationToBeSaved.setChatBot(true);
      conversationToBeSaved.setName(((ChatBotMember) chatBotMember.getMember()).getName());
      Conversation savedConversation = conversationRepository.save(conversationToBeSaved);

      ConversationMember chatBotConversationMember = new ConversationMember(
          new ConversationMemberId(savedConversation.getId(), chatBotMember.getId()));
      chatBotConversationMember.setAdmin(false);
      chatBotConversationMember.setConversation(savedConversation);
      chatBotConversationMember.setMember(chatBotMember);
      chatBotConversationMember.setConversationMuted(false);
      conversationMembersToBeSaved.add(chatBotConversationMember);

      ConversationMember userConversationMember = new ConversationMember(
          new ConversationMemberId(savedConversation.getId(), userMember.getId()));
      userConversationMember.setAdmin(false);
      userConversationMember.setConversation(savedConversation);
      userConversationMember.setMember(userMember);
      userConversationMember.setConversationMuted(false);
      conversationMembersToBeSaved.add(userConversationMember);
      conversationMemberRepository.saveAll(conversationMembersToBeSaved);
    }
  }
}
