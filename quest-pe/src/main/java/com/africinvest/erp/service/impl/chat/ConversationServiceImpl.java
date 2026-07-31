package com.africinvest.erp.service.impl.chat;

import static java.util.stream.Collectors.toList;

import com.africinvest.erp.converters.mappers.ConversationMapper;
import com.africinvest.erp.converters.mappers.MemberMapper;
import com.africinvest.erp.domain.chat.*;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.task.MessageNotification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.chat.ConversationDto;
import com.africinvest.erp.dto.chat.MemberDto;
import com.africinvest.erp.dto.chat.MessageDto;
import com.africinvest.erp.dto.chat.MessageSeenDto;
import com.africinvest.erp.dto.userManagement.AIUserMemberSummaryDto;
import com.africinvest.erp.enumerations.ChatMessageTypeEnum;
import com.africinvest.erp.enumerations.NotificationTaskTypeEnum;
import com.africinvest.erp.exception.MemberNotFoundException;
import com.africinvest.erp.exception.OperationNotAuthorizedException;
import com.africinvest.erp.repository.chat.*;
import com.africinvest.erp.repository.task.MessageNotificationRepository;
import com.africinvest.erp.service.chat.IConversationMembersService;
import com.africinvest.erp.service.chat.IConversationMessagesService;
import com.africinvest.erp.service.chat.IConversationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.security.Principal;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements IConversationService {


  public static final int MIN_GROUP_SIZE = 2;
  public static final int THREE_MEMBER_THRESHOLD = 3;
  public static final int MEMBER_ID_POSITION = 2;
  public static final int CONVERSATION_MEMBER_CAP = 2;

  private final MessageRepository messageRepository;

  private final ConversationRepository conversationRepository;


  private final MessageNotificationRepository messageNotificationRepository;

  private final IMemberRepository memberRepository;


  private final ConversationMemberRepository conversationMemberRepository;


  private final ConversationLeftMemberRepository conversationLeftMemberRepository;

  private final ConversationMapper conversationMapper;

  private final IConversationMembersService conversationMembersService;

  private final IConversationMessagesService conversationMessagesService;

  private final MemberMapper memberMapper;


  @Override
  public Set<ConversationDto> getCurrentMemberConversations(Long currentMemberId, Principal principal, int page,
      int itemsPerPage, String searchTerm)
      throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(currentMemberId).orElse(null);
    if (!conversationMembersService.checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }

    List<ConversationMember> conversationMemberList = conversationMemberRepository.findCurrentMemberConversationMembers(
        currentMemberId, searchTerm, PageRequest.of(page - 1, itemsPerPage));
    List<ConversationLeftMember> conversationLeftMemberList = conversationLeftMemberRepository.findCurrentMemberLeftConversationMembers(
        currentMemberId);
    HashMap<ConversationDto, HashMap<String, Boolean>> conversationHashMap = createConversationHashMap(
        conversationMemberList, currentMemberId);
    Set<ConversationDto> conversationDtos = createConversationDtoSet(conversationHashMap);
    return setMembersForConversationDtos(sortConversationByLastMessageDate(conversationDtos), conversationMemberList,
        conversationLeftMemberList, currentMemberId);
  }

  private Set<ConversationDto> sortConversationByLastMessageDate(Set<ConversationDto> conversationDtos) {
    List<ConversationDto> conversationList = new ArrayList<>(conversationDtos);
    conversationList.sort(Comparator.comparing(ConversationDto::getDateOfLastMessage, Comparator.nullsLast(Comparator.reverseOrder())));
    return new LinkedHashSet<>(conversationList);
  }

  private void setConverastionName(Set<ConversationDto> conversationDtosSet, Long currentMemberId) {

    conversationDtosSet.stream().filter(conversationDto -> conversationDto.getMembers().size() > 1 && !conversationDto.isGroup())
        .forEach(conversationDto -> {
          Optional<MemberDto> memberDto = conversationDto.getMembers().stream()
              .filter(member -> !member.getMember().getId().equals(currentMemberId))
              .findFirst();
          memberDto.ifPresent(
              member -> conversationDto.setName(member.getName()));
        });
  }

  private void setConversationMuted(Set<ConversationDto> conversationDtosSet, Long currentMemberId) {
    conversationDtosSet.forEach(conversationDto -> {
      Optional<ConversationMember> conversationMember = conversationMemberRepository.findByConversation_IdAndMember_Id(
          conversationDto.getId(), currentMemberId);
      conversationMember.ifPresent(member -> conversationDto.setConversationMuted(member.isConversationMuted()));
    });
  }

  private void setImageName(Set<ConversationDto> conversationDtosSet, Long currentMemberId) {
    conversationDtosSet.forEach(conversationDto -> {
      if (conversationDto.getMembers().size() > 1 && !conversationDto.isGroup()) {
        Optional<MemberDto> memberDto = conversationDto.getMembers().stream()
            .filter(member -> !member.getMember().getId().equals(currentMemberId))
            .findFirst();
        memberDto.ifPresent(
            member -> {
              if (member.getMember() instanceof AIUserMemberSummaryDto aiUser) {
                conversationDto.setImage(aiUser.getImage());
              }
            });
      } else if (conversationDto.getMembers().size() == 1 && !conversationDto.isGroup()) {
        if (conversationDto.getMembers().stream().findFirst().get().getMember() instanceof AIUserMemberSummaryDto user) {
          conversationDto.setImage(user.getImage());
        }
      }
    });

  }

  @Override
  public ConversationDto createAndOrGetConversation(ConversationDto conversationDto,
      Long currentMemberId, Principal principal)
      throws OperationNotAuthorizedException, MemberNotFoundException, SQLException, JsonProcessingException {

    List<Member> addedConversationMembers;
    boolean isPrincipalMember = false;
    List<Long> membersIds = new ArrayList<>();
    conversationDto.getMembers().forEach(memberDto -> membersIds.add(memberDto.getId()));
    conversationDto.setMembers(new HashSet<>(memberMapper.memberListToMemberDtoList(memberRepository.findByIdIn(membersIds))));
    Optional<Conversation> existingConversation = checkConversationExistence(
        conversationDto.getMembers().stream().toList());
    Set<Member> convertedDtoMembers = (new HashSet<>(
        memberMapper.memberDtoListToMemberList(conversationDto.getMembers().stream().toList())));
    if (existingConversation.isPresent() && conversationDto.getMembers().size() <= CONVERSATION_MEMBER_CAP) {
      Conversation conversation = existingConversation.get();
      Set<MemberDto> members = conversationMembersService.getMembersByConversationId(conversation.getId());
      for (MemberDto member : members) {
        if (conversationMembersService.checkAuthorization(memberMapper.memberDtoToMember(member), principal)) {
          isPrincipalMember = true;
          break;
        }
      }
      if (!isPrincipalMember) {
        throw new OperationNotAuthorizedException();
      }
      ConversationDto dto = conversationMapper.conversationToConversationDto(conversation);
      dto.setMembers(members);
      return dto;
    } else {
      Member memberCheck = memberRepository.findById(currentMemberId).orElse(null);
      if (!conversationMembersService.checkAuthorization(memberCheck, principal)) {
        throw new OperationNotAuthorizedException();
      }
      Conversation conversation = conversationMapper.conversationDtoToConversation(conversationDto);
      Conversation savedConversation = conversationRepository.save(conversation);
      Set<ConversationMember> conversationMembers = conversationMembersService.createConversationMembers(
          savedConversation.getId(),
          convertedDtoMembers, currentMemberId);
      List<ConversationMember> savedConversationMembers = conversationMemberRepository.saveAll(
          conversationMembers);
      savedConversation.setConversationMembers(new HashSet<>(savedConversationMembers));
      conversationRepository.save(savedConversation);
      if (savedConversation.isGroup()) {
        addedConversationMembers = savedConversationMembers.stream()
            .map(ConversationMember::getMember)
            .filter(member -> !member.getId().equals((currentMemberId)))
            .toList();
        MessageDto messageDto = new MessageDto();
        messageDto.setType(ChatMessageTypeEnum.ADD_MEMBER);
        MemberDto currentMember = memberMapper.memberToMemberDto(memberRepository.findById(currentMemberId).orElse(null));

        if (currentMember.getMember() != null) {
          messageDto.setSender(currentMember);
        }
        messageDto.setMembersUpdates(new HashSet<>(memberMapper.memberListToMemberDtoList(addedConversationMembers)));
        messageDto.setConversation(conversation.getId());
        conversationMessagesService.sendMessage(conversation.getId(), messageDto, principal);
      }
      ConversationDto dto = conversationMapper.conversationToConversationDto(savedConversation);
      dto.setMembers(conversationMembersService.getMembersByConversationId(savedConversation.getId()));
      return dto;
    }
  }


  public List<ConversationDto> getUnReadConversations(Long currentMemberId, Principal principal)
      throws OperationNotAuthorizedException {
    Member currentMember = memberRepository.findById(currentMemberId).orElse(null);
    if (!conversationMembersService.checkAuthorization(currentMember, principal)) {
      throw new OperationNotAuthorizedException();
    }
    //TODO : modify aiuuser attribute in MessageNotification
    Long currentUserId = null;
    if (currentMember != null) {
      if (currentMember.getMember() instanceof AIUser aiUser) {
        currentUserId = aiUser.getId();
      } else if (currentMember.getMember() instanceof Investor investor) {
        currentUserId = investor.getId();
      }
    }
    List<MessageNotification> messageNotifications = messageNotificationRepository.findByNotificationTypeAndSeenFalseAndReceiver(
        NotificationTaskTypeEnum.CHAT_MESSAGE_NOTIFICATION.toString(), currentUserId);
    Set<Message> relatedMessages = messageNotifications.stream().map(MessageNotification::getChatMessage).filter(Objects::nonNull)
        .collect(Collectors.toSet());
    Set<Long> relatedMessagesIds = relatedMessages.stream().map(Message::getId)
        .collect(Collectors.toSet());
    List<Conversation> relatedConversations = conversationRepository.findConversationsByMessagesIn(relatedMessagesIds);
    return relatedConversations
        .stream()
        .map(conversation -> {
          ConversationDto dto = conversationMapper.conversationToConversationDto(conversation);
          conversation.getConversationMembers()
              .forEach(conversationMember ->
                  dto.getMembers()
                      .add(memberMapper.memberToMemberDto(conversationMember.getMember()))
              );
          return dto;
        }).collect(toList());
  }

  @Override
  public Integer getCountUnReadConversations(Long currentMemberId, Principal principal)
      throws OperationNotAuthorizedException {
    return getUnReadConversations(currentMemberId, principal).size();
  }


  @Override
  public ConversationDto leaveGroupConversation(Long conversationId,
      Long memberId, Principal principal) throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(memberId).orElse(null);
    if (!conversationMembersService.checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }
    ConversationMember conversationMember = conversationMemberRepository.findByConversation_IdAndMember_Id(
        conversationId, memberId).orElse(null);
    if (conversationMember != null) {
      if (conversationMember.isAdmin()) {
        setOtherMembersAsAdmin(conversationId, memberId);
      }
      conversationMemberRepository.delete(conversationMember);
      ConversationLeftMember conversationLeftMember = new ConversationLeftMember(
          new ConversationMemberId(conversationMember.getId().getConversationId(),
              conversationMember.getMember().getId()), conversationMember.getConversation().getId(),
          conversationMember.getMember(), new Date(),
          conversationMember.getDateOnWhichMemberDeleteConversation());
      conversationLeftMemberRepository.save(conversationLeftMember);
    }
    ConversationDto conversationDto = conversationMapper.conversationToConversationDto(
        conversationMembersService.findConversationById(conversationId));
    conversationDto.setMembers(conversationMembersService.getConversationMembers(conversationId, memberId, principal));
    return conversationDto;
  }

  @Override
  public ConversationDto getConversationById(Long conversationId, Long currentMemberId,
      Principal principal) {
    ConversationDto dto;
    Conversation conversation = conversationMembersService.findConversationById(conversationId);
    if (conversation != null) {
      dto = conversationMapper.conversationToConversationDto(conversation);
      dto.setMembers(conversationMembersService.getMembersByConversationId(conversationId));
      dto.setLeftMembers(conversationMembersService.getLeftMembersByConversationId(conversationId));
      Optional<ConversationMember> conversationMember = findConversationMemberByConversationAndMemberId(
          conversation, currentMemberId);
      conversationMember.ifPresent(member -> {
        dto.setCurrentMemberAdmin(member.isAdmin());
        dto.setConversationMuted(member.isConversationMuted());
      });
      setConversationSeen(dto);
      boolean currentMemberLeftGroup =
          conversationMemberRepository.findByConversation_IdAndMember_Id(conversationId,
              currentMemberId).isEmpty()
              && conversationLeftMemberRepository.findByIdConversationAndMember_Id(conversationId,
              currentMemberId) != null;
      dto.setCurrentMemberLeftGroup(currentMemberLeftGroup);
      return dto;
    }
    return null;
  }

  @Override
  public ConversationDto getConversationByInvestorId(Long investorId, String investorType) {
    ConversationDto dto;
    Conversation conversation = conversationRepository.findByInvestorId(investorId, investorType);
    if (conversation != null) {
      dto = conversationMapper.conversationToConversationDto(conversation);
      dto.setMembers(conversationMembersService.getMembersByConversationId(dto.getId()));
      dto.setLeftMembers(conversationMembersService.getLeftMembersByConversationId(dto.getId()));
      dto.setCurrentMemberAdmin(true);
      setConversationSeen(dto);
      return dto;
    }
    return null;
  }

  @Override
  public ConversationDto deleteConversation(Long conversationId, Long currentMemberId,
      Principal principal) throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(currentMemberId).orElse(null);
    if (!conversationMembersService.checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }
    Conversation conversation = conversationMembersService.findConversationById(conversationId);
    if (conversation != null) {
      Optional<ConversationMember> conversationMember = findConversationMemberByConversationAndMemberId(
          conversation, currentMemberId);
      Boolean isMemberLeftGroup = updateDateOnWhichMemberDeleteConversation(conversationMember,
          conversation.getId(), currentMemberId);
      ConversationDto conversationDto = conversationMapper.conversationToConversationDto(
          conversation);
      conversationDto.setCurrentMemberLeftGroup(isMemberLeftGroup);
      return conversationDto;
    }
    return null;
  }

  @Override
  public ConversationDto updateConversation(Long currentMemberId, ConversationDto conversationDto,
      Principal principal) throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(currentMemberId).orElse(null);
    if (!conversationMembersService.checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }
    conversationRepository.save(
        conversationMapper.conversationDtoToConversation(conversationDto));
    return conversationDto;
  }

  @Override
  public ConversationDto getChatBotConversation(Long currentMemberId, Principal principal) throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(currentMemberId).orElse(null);
    if (!conversationMembersService.checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }

    assert member != null;
    Long chatBotConversationId = conversationRepository.findChatBotConversationByMemberId(member.getId());
    Conversation chatBotConversation = conversationRepository.getReferenceById(chatBotConversationId);
    ConversationDto chatBotConversationDto = conversationMapper.conversationToConversationDto(
        chatBotConversation);
    chatBotConversationDto.setCurrentMemberAdmin(true);
    chatBotConversationDto.setCurrentMemberLeftGroup(false);

    return chatBotConversationDto;
  }

  private Optional<Conversation> checkConversationExistence(List<MemberDto> receivers) {
    Set<Long> membersIds = receivers.stream().map(MemberDto::getId).collect(Collectors.toSet());
    List<Long> conversationsIds = conversationMemberRepository.findConversationsByExactMemberIds(membersIds);
    if (conversationsIds.isEmpty()) {
      return Optional.empty();
    } else {
      List<Conversation> conversations = conversationRepository.findByIdAndIsGroupIsFalse(conversationsIds);
      if (conversations.isEmpty()) {
        return Optional.empty();
      } else {
        return Optional.of(conversations.get(0));
      }
    }
  }

  private Optional<ConversationMember> findConversationMemberByConversationAndMemberId(
      Conversation conversation, Long memberId) {
    return conversation.getConversationMembers()
        .stream()
        .filter(convMember -> Objects.equals(convMember.getMember().getId(), memberId))
        .findFirst();
  }

  private Boolean updateDateOnWhichMemberDeleteConversation(
      Optional<ConversationMember> conversationMember, Long conversationId, Long memberId) {
    if (conversationMember.isPresent()) {
      conversationMember.get().setDateOnWhichMemberDeleteConversation(new Date());
      conversationMemberRepository.save(conversationMember.get());
      return true;
    } else {
      ConversationLeftMember conversationLeftMember = conversationLeftMemberRepository
          .findByIdConversationAndMember_Id(conversationId, memberId);
      if (conversationLeftMember != null) {
        conversationLeftMember.setDateOnWhichMemberDeleteConversation(new Date());
        conversationLeftMemberRepository.save(conversationLeftMember);
      }
      return false;
    }
  }


  private void setOtherMembersAsAdmin(Long conversationId, Long memberId) {
    Set<ConversationMember> otherConversationMembers =
        conversationMemberRepository.findByConversation_Id(conversationId)
            .stream()
            .filter(
                conversationByMember -> !conversationByMember.getMember().getId().equals(memberId))
            .peek(filtredConversationMember -> filtredConversationMember.setAdmin(true))
            .collect(
                Collectors.toSet());
    conversationMemberRepository.saveAll(otherConversationMembers);
  }


  private Set<ConversationDto> setMembersForConversationDtos(Set<ConversationDto> conversationDtos,
      List<ConversationMember> conversationMemberList, List<ConversationLeftMember> conversationLeftMembers, Long memberId) {
    List<Long> conversationIds = conversationDtos.stream().map(ConversationDto::getId).toList();

// Fetch conversation members
    Map<Long, Set<MemberDto>> conversationMembersMap = new HashMap<>();
    conversationMemberList
        .forEach(conversationMember -> {
          Set<ConversationMember> conversationMembers = getFirstThreeMembers(conversationMember.getConversation().getConversationMembers());
          Set<Member> members = conversationMembers.stream().map(ConversationMember::getMember).collect(Collectors.toSet());
          conversationMembersMap.put(conversationMember.getConversation().getId(), memberMapper.memberSetToMemberDtoSet(members));
        });

// Fetch left members
    Map<Long, Set<MemberDto>> conversationLeftMembersMap = conversationLeftMembers
        .stream()
        .filter(conversationLeftMember -> conversationIds.contains(conversationLeftMember.getIdConversation()))
        .collect(Collectors.groupingBy(
            ConversationLeftMember::getIdConversation,
            Collectors.mapping(conversationMember -> memberMapper.memberToMemberDto(conversationMember.getMember()),
                Collectors.toSet())
        ));

// Update conversationDtos with the fetched data
    conversationDtos.forEach(conversation -> {
      conversation.setMembers(conversationMembersMap.getOrDefault(conversation.getId(), Collections.emptySet()));
      conversation.setLeftMembers(conversationLeftMembersMap.getOrDefault(conversation.getId(), Collections.emptySet()));
      if (!conversation.isGroup()) {
        conversation.setGroup(conversation.getMembers().size() > MIN_GROUP_SIZE);
      }
    });

    setConverastionName(conversationDtos, memberId);
    setImageName(conversationDtos, memberId);
    setConversationMuted(conversationDtos, memberId);

    return conversationDtos;
  }

  private Set<ConversationMember> getFirstThreeMembers(Set<ConversationMember> conversationMembers) {
    if (conversationMembers.size() <= THREE_MEMBER_THRESHOLD) {
      return conversationMembers;
    }
    List<ConversationMember> memberList = conversationMembers.stream().limit(THREE_MEMBER_THRESHOLD).toList();
    return new LinkedHashSet<>(memberList);
  }


  private Set<ConversationDto> createConversationDtoSet(
      HashMap<ConversationDto, HashMap<String, Boolean>> conversationHashMap) {
    Set<ConversationDto> result = new HashSet<>();
    conversationHashMap.forEach((dto, currentMemberStatus) -> {
      dto.setCurrentMemberLeftGroup(currentMemberStatus.get("leftGroup"));
      dto.setCurrentMemberAdmin(currentMemberStatus.get("isAdmin"));
      result.add(dto);
    });
    return result;
  }

  private HashMap<ConversationDto, HashMap<String, Boolean>> createConversationHashMap(
      List<ConversationMember> conversationMemberList, Long currentMemberId) {
    HashMap<ConversationDto, HashMap<String, Boolean>> conversationHashMap = new HashMap<>();

    List<Object[]> countMessagesObjects = getCountMessagesForConversationMember();
    conversationMemberList.forEach(conversationMember -> {
      if (Objects.equals(conversationMember.getMember().getId(), currentMemberId)) {
        HashMap<String, Boolean> currentMemberStatus = new HashMap<>();
        currentMemberStatus.put("leftGroup", false);
        currentMemberStatus.put("isAdmin", conversationMember.isAdmin());
        ConversationDto conversationDto = conversationMapper.conversationToConversationDto(
            conversationMember.getConversation());
        Long countMessages = countMessagesObjects.stream()
            .filter(countMessagesObject ->
                Objects.equals((Long.parseLong(String.valueOf(countMessagesObject[1]))), conversationMember.getConversation().getId())
                    && Objects.equals((Long.parseLong(String.valueOf(countMessagesObject[MEMBER_ID_POSITION]))),
                    conversationMember.getMember().getId()))
            .map(countMessagesObject -> (Long.parseLong(String.valueOf(countMessagesObject[0]))))
            .findFirst()
            .orElse(0L);
        conversationDto.setCountMessages(countMessages);
        if (conversationMember.getDateOfSight() != null && !conversationMember.getMember().getId().equals(currentMemberId)) {
          conversationDto.setSeen(true);
        }

        conversationHashMap.put(conversationDto, currentMemberStatus);


      }

    });
    return conversationHashMap;
  }


  private void setConversationSeen(ConversationDto dto) {
    Set<MemberDto> members = dto.getMembers();
    List<MessageSeenDto> membersSeenList = new ArrayList<>();
    for (MemberDto member : members) {
      Optional<ConversationMember> conversationMember = conversationMemberRepository.findByConversation_IdAndMember_Id(
          dto.getId(), member.getId());
      conversationMember.ifPresent(convMember -> {
        Date dateOfSight = convMember.getDateOfSight();
        if (dateOfSight != null) {
          Long timestamp = dateOfSight.getTime();
          MessageSeenDto messageSeenDto = new MessageSeenDto(member.getId(), timestamp);
          membersSeenList.add(messageSeenDto);
        }
      });
    }
    dto.setMembersSeenList(membersSeenList);
  }

  private List<Object[]> getCountMessagesForConversationMember() {
    return messageRepository.countMessagesAfterDateOnWhichMemberHasDeletedConversation();
  }


}
