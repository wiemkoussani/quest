package com.africinvest.erp.service.impl.chat;

import com.africinvest.erp.converters.mappers.MemberMapper;
import com.africinvest.erp.converters.mappers.MessageMapper;
import com.africinvest.erp.converters.mappers.MessageReactionMapper;
import com.africinvest.erp.domain.chat.*;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.dto.chat.ConversationStatusDto;
import com.africinvest.erp.dto.chat.MemberDto;
import com.africinvest.erp.dto.chat.MessageDto;
import com.africinvest.erp.dto.chat.MessageReactionDto;
import com.africinvest.erp.dto.userManagement.AIUserMemberSummaryDto;
import com.africinvest.erp.enumerations.ChatMessageTypeEnum;
import com.africinvest.erp.exception.OperationNotAuthorizedException;
import com.africinvest.erp.repository.chat.*;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import com.africinvest.erp.service.chat.IChatbotService;
import com.africinvest.erp.service.chat.IConversationMembersService;
import com.africinvest.erp.service.chat.IConversationMessagesService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.notification.INotificationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.security.Principal;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConversationMessagesServiceImpl implements IConversationMessagesService {


  public static final int MAX_MESSAGES_PER_PAGE = 25;
  private final MessageMapper messageMapper;
  private final MemberMapper memberMapper;
  private final IMemberRepository memberRepository;
  private final MessageReactionMapper messageReactionMapper;
  private final MessageRepository messageRepository;
  private final ConversationRepository conversationRepository;
  private final IConversationMembersService conversationMembersService;
  private final INotificationService notificationService;
  private final ConversationMemberRepository conversationMemberRepository;
  private final ConversationLeftMemberRepository conversationLeftMemberRepository;
  private final SimpMessagingTemplate simpMessagingTemplate;
  private final InvestorPortalUserRepository investorPortalUserRepository;
  private final IChatbotService chatbotService;
  private final IDocumentService documentService;
  List<ConversationStatusDto> openedConversations = new ArrayList<>();

  @Override
  public void handleOpenConversation(long conversation, ConversationStatusDto dto) {
    if (dto.isOpen()) {
      boolean idExists = openedConversations.stream()
          .anyMatch(existingDto -> existingDto.getConversationId().equals(dto.getConversationId()) &&
              existingDto.getMemberId().equals(dto.getMemberId()));
      if (!idExists) {
        openedConversations.add(dto);
      }
    } else {
      Iterator<ConversationStatusDto> iterator = openedConversations.iterator();
      while (iterator.hasNext()) {
        ConversationStatusDto conversationDto = iterator.next();
        if (conversationDto.getConversationId().equals(dto.getConversationId()) &&
            conversationDto.getMemberId().equals(dto.getMemberId())) {
          iterator.remove();
        }
      }
    }
  }

  @Override
  @Transactional
  public void sendMessage(long idConversation, MessageDto dto, Principal principal)
      throws OperationNotAuthorizedException, SQLException, JsonProcessingException {
    if (dto.getSendingTime() == null) {
      dto.setSendingTime(new Date());
    }
    Conversation conversation = conversationMembersService.findConversationById(idConversation);
    MemberDto memberDto = memberMapper.memberToMemberDto(memberRepository.findById(dto.getSender().getId()).orElse(null));
    dto.setSender(memberDto);
    Message savedMessage = saveMessage(dto, conversation, principal);
    documentService.removeStagingTagFromMessageDocuments(savedMessage.getDocuments());
    getReceiversAndSendNotifications(savedMessage, dto, idConversation);
    setSeenToNull(idConversation);
    pushMessageToTopic(savedMessage, conversation);
    if (conversation.isChatBot() && memberDto.getMember() instanceof AIUserMemberSummaryDto) {
      sendGptMsg(dto, idConversation);
    }
  }

  private void pushMessageToTopic(Message savedMessage, Conversation conversation) {
    MessageDto messageDto = messageMapper.messageToMessageDto(savedMessage);
    simpMessagingTemplate.convertAndSend("/topic/messages/" + conversation.getId(),
        messageDto);
    simpMessagingTemplate.convertAndSend("/queue/messages",
        messageDto);
  }

  public Message saveMessage(MessageDto messageDto, Conversation conversation, Principal principal)
      throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(messageDto.getSender().getId()).orElse(null);
    if (!(member.getMember() instanceof ChatBotMember) && !conversationMembersService.checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }
    if (messageDto.isEdited()) {
      Optional<Message> message = messageRepository.findById(messageDto.getId());
      if (message.isPresent()) {
        Message existingMessage = message.get();
        existingMessage.setContent(messageDto.getContent());
        existingMessage.setEdited(true);
        existingMessage.setEditeDate(new Date());
        if (member != null && member.getMember() instanceof Investor) {
          existingMessage.setSenderName(getInvestorPortalUserFullName(principal));
        }
        if (messageDto.isDeleted()) {
          existingMessage.setDeleted(true);
        }
        return existingMessage;
      }
    }

    Message convertedMessage = messageMapper.messageDtoToMessage(messageDto, conversation);
    if (member != null && member.getMember() instanceof Investor) {
      convertedMessage.setSenderName(getInvestorPortalUserFullName(principal));
    }
    Message savedMessage = messageRepository.save(convertedMessage);
    conversation.setDateOfLastMessage(new Date());
    if (!messageDto.isDeleted()) {
      conversation.setLastMessage(savedMessage);
    }
    conversationRepository.save(conversation);
    return savedMessage;
  }

  private String getInvestorPortalUserFullName(Principal principal) {
    InvestorPortalUser investorPortalUser = investorPortalUserRepository.findByLogin(principal.getName());
    return investorPortalUser != null ? investorPortalUser.constructFullName() : null;
  }

  @Override
  public List<MessageDto> getMessages(Long conversationId, Long currentMemberId, Principal principal,
      int... pageNumber)
      throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(currentMemberId).orElse(null);
    if (!conversationMembersService.checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }
    List<MessageDto> dtos = new ArrayList<>();
    ConversationMember conversationMember = conversationMemberRepository.findByConversation_IdAndMember_Id(
        conversationId, currentMemberId).orElse(null);
    ConversationLeftMember conversationLeftMember = conversationLeftMemberRepository.findByIdConversationAndMember_Id(
        conversationId, currentMemberId);
    if (conversationMember != null
        && conversationMember.getDateOnWhichMemberDeleteConversation() != null) {
      dtos = findMessagesAfterMemberDeleteConversation(conversationId,
          conversationMember.getDateOnWhichMemberDeleteConversation(), pageNumber);
    } else if (conversationMember != null) {
      dtos = findMessagesInConversation(conversationId, pageNumber);
    }
    if (conversationLeftMember != null
        && conversationLeftMember.getDateOnWhichMemberDeleteConversation() != null) {
      dtos = findMessagesBetweenMemberLeftGroupAndDeleteConversation(conversationId,
          conversationLeftMember.getDateOnWhichMemberLeftGroup(),
          conversationLeftMember.getDateOnWhichMemberDeleteConversation(), pageNumber);
    } else if (conversationLeftMember != null) {
      dtos = findMessagesBeforeMemberLeftGroup(conversationId,
          conversationLeftMember.getDateOnWhichMemberLeftGroup(), pageNumber);
    }

    return updateDtoReactions(dtos);


  }

  @Override
  @Transactional
  public MessageDto saveReaction(MessageReactionDto messageReactionDto, Long messageId,
      Principal principal) throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(messageReactionDto.getMember().getId()).orElse(null);
    if (!conversationMembersService.checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }
    MessageReaction reaction = messageReactionMapper.messageReactionDtoToMessageReaction(
        messageReactionDto);
    if (reaction.getSendingTime() == null) {
      reaction.setSendingTime(new Date());
    }
    Optional<Message> message = messageRepository.findById(messageId);
    if (message.isPresent()) {
      message.get().getReactions().add(reaction);
      Message savedMessage = messageRepository.save(message.get());
      simpMessagingTemplate.convertAndSend(
          "/topic/messages/" + message.get().getConversation().getId(),
          messageMapper.messageToMessageDto(savedMessage));
      sendReactionNotifications(savedMessage, messageReactionDto);
      return messageMapper.messageToMessageDto(savedMessage);
    }
    return null;
  }

  @Override
  @Transactional
  public MessageDto deleteReaction(MessageReactionDto messageReactionDto, Long messageId,
      Principal principal) throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(messageReactionDto.getMember().getId()).orElse(null);
    if (!conversationMembersService.checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }
    Optional<Message> message = messageRepository.findById(messageId);
    if (message.isPresent()) {
      message.get().getReactions().removeIf(
          reaction -> reaction.getMember().getId().equals(messageReactionDto.getMember().getId()) && reaction.getReaction()
              .equals(messageReactionDto.getReaction()));
      Message savedMessage = messageRepository.save(message.get());
      simpMessagingTemplate.convertAndSend(
          "/topic/messages/" + message.get().getConversation().getId(),
          messageMapper.messageToMessageDto(savedMessage));
      return messageMapper.messageToMessageDto(savedMessage);
    }
    return null;
  }

  private void sendReactionNotifications(Message savedMessage, MessageReactionDto dto) {
    Member receiverMember = savedMessage.getSender();
    List<Member> activeMembers = new ArrayList<>();
    activeMembers.add(receiverMember);
    boolean isMemberInOpenConversations = openedConversations.stream()
        .anyMatch(cvm -> cvm.getMemberId().equals(receiverMember.getId()) &&
            cvm.getConversationId().equals(savedMessage.getConversation().getId()));
    if (isReactionReceiverConversationNotMuted(savedMessage) && !receiverMember.getId().equals(dto.getMember().getId())
        && !isMemberInOpenConversations) {
      notificationService.sendMessageNotification(activeMembers, savedMessage, "newMessageReaction",
          dto.getMember().getName());

    }

  }

  private boolean isReactionReceiverConversationNotMuted(Message message) {
    return message.getConversation().getConversationMembers().stream()
        .filter(member -> Objects.equals(member.getMember().getId(), message.getSender().getId()))
        .anyMatch(conversationMember -> !conversationMember.isConversationMuted());
  }

  @Override
  public List<MessageDto> getMessageDocumentsByConversationId(Long conversationId,
      Long currentMemberId, Principal principal) throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(currentMemberId).orElse(null);
    if (!conversationMembersService.checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }
    Set<MessageDto> dtos;
    ConversationMember conversationMember = conversationMemberRepository.findByConversation_IdAndMember_Id(
        conversationId, currentMemberId).orElse(null);

    if (conversationMember != null) {
      dtos = getMessageDtosByConversationId(conversationId,
          conversationMember.getDateOnWhichMemberDeleteConversation());
    } else {
      ConversationLeftMember conversationLeftMember =
          conversationLeftMemberRepository.findByIdConversationAndMember_Id(conversationId,
              currentMemberId);
      if (conversationLeftMember != null) {
        dtos = getMessageDtosByConversationId(conversationId,
            conversationLeftMember.getDateOnWhichMemberDeleteConversation(),
            conversationLeftMember.getDateOnWhichMemberLeftGroup());
      } else {
        dtos = new HashSet<>();
      }
    }
    return dtos.stream().toList();
  }

  @Override
  public List<MessageDto> loadMessages(int endIndex, int rows, Long currentConversationId,
      Long currentMemberId, Principal principal) throws OperationNotAuthorizedException {
    return getMessages(currentConversationId, currentMemberId, principal,
        (endIndex / rows) + 1).stream().toList();
  }


  private List<Member> getOtherMembersNotMutedConversation(Message message) {
    return message.getConversation().getConversationMembers().stream()
        .filter(conversationMember -> !conversationMember.isConversationMuted())
        .map(ConversationMember::getMember)
        .filter(member -> !Objects.equals(member.getId(), message.getSender().getId()))
        .toList();
  }


  private Set<MessageDto> getMessageDtosByConversationId(Long conversationId,
      Date dateOnWhichMemberDeleteConversation) {
    if (dateOnWhichMemberDeleteConversation != null) {
      return messageRepository.findByConversation_IdAndDocumentsNotNullAndDeletedIsFalseAndAfterDateOnWhichMemberDeleteConversation(
              conversationId, dateOnWhichMemberDeleteConversation)
          .stream()
          .map(messageMapper::messageToMessageDto)
          .collect(Collectors.toSet());
    } else {
      return messageRepository.findByConversation_IdAndDocumentsNotNullAndDeletedIsFalse(
              conversationId)
          .stream()
          .map(messageMapper::messageToMessageDto)
          .collect(Collectors.toSet());
    }
  }

  private Set<MessageDto> getMessageDtosByConversationId(Long conversationId,
      Date dateOnWhichMemberDeleteConversation,
      Date dateOnWhichMemberLeftGroup) {
    if (dateOnWhichMemberDeleteConversation != null) {
      return messageRepository
          .findByConversation_IdAndDocumentsNotNullBeforeMemberLeftGroupAndDeletedIsFalseAndAfterDateOnWhichMemberDeleteConversation(
              conversationId, dateOnWhichMemberLeftGroup, dateOnWhichMemberDeleteConversation)
          .stream()
          .map(messageMapper::messageToMessageDto)
          .collect(Collectors.toSet());
    } else {
      return messageRepository.findByConversation_IdAndDocumentsNotNullBeforeMemberLeftGroupAndDeletedIsFalse(
              conversationId, dateOnWhichMemberLeftGroup)
          .stream()
          .map(messageMapper::messageToMessageDto)
          .collect(Collectors.toSet());
    }
  }


  private void getReceiversAndSendNotifications(Message savedMessage, MessageDto dto, long conversationId) {
    List<Member> receivers = new ArrayList<>();
    List<Member> deletedMessageReceivers = new ArrayList<>();
    List<Member> addedMembers;
    List<Member> oldMembers;
    List<Member> remainedMembers;
    List<Member> activeMembers;
    List<Member> deletedMembers;
    List<Member> conversationMembers = getOtherMembersNotMutedConversation(savedMessage);
    MemberDto sender = memberMapper.memberToMemberDto(savedMessage.getSender());
    if (savedMessage.getType() != null) {
      if (savedMessage.getType().equals(ChatMessageTypeEnum.ADD_MEMBER)) {
        addedMembers = conversationMembersService.getAddedMembers(dto);
        oldMembers = conversationMembersService.getOldMembers(conversationMembers, addedMembers);
        notificationService.sendMessageNotification(addedMembers, savedMessage, "NewAddedMemberNotification",
            "You have been added to a group conversation");

        notificationService.sendMessageNotification(oldMembers, savedMessage, "NewMemberNotification",
            sender.getName());

      } else if (savedMessage.getType().equals(ChatMessageTypeEnum.DELETE_MEMBER)) {
        deletedMembers = conversationMembersService.getDeletedMembers(dto);
        remainedMembers = conversationMembers;
        notificationService.sendMessageNotification(deletedMembers, savedMessage, "NewDeletedMemberNotification",
            "You have been deleted from a group conversation");

        notificationService.sendMessageNotification(remainedMembers, savedMessage, "NewDeleteMemberNotification",
            sender.getName());


      } else if (savedMessage.getType().equals(ChatMessageTypeEnum.LEAVE_MEMBER)) {
        activeMembers = conversationMembers;
        notificationService.sendMessageNotification(activeMembers, savedMessage, "NewLeftMemberNotification",
            sender.getName());

      } else if (savedMessage.getType().equals(ChatMessageTypeEnum.EDIT_GROUP_NAME)) {
        activeMembers = conversationMembers;
        notificationService.sendMessageNotification(activeMembers, savedMessage, "EditGroupNameNotification",
            sender.getName());


      } else if (savedMessage.getType().equals(ChatMessageTypeEnum.EDIT_GROUP_IMAGE)) {
        activeMembers = conversationMembers;
        notificationService.sendMessageNotification(activeMembers, savedMessage, "EditGroupImageNotification",
            sender.getName());


      } else {
        savedMessage.getConversation().getConversationMembers().stream().filter(
                conversationMember -> !Objects.equals(conversationMember.getMember().getId()
                    , savedMessage.getSender().getId()))
            .forEach(conversationMember -> {
              boolean isMemberInOpenConversations = openedConversations.stream()
                  .anyMatch(cvm -> cvm.getMemberId().equals(conversationMember.getMember().getId()) &&
                      cvm.getConversationId().equals(conversationId));
              if (savedMessage.isDeleted()) {
                if (conversationMember.getDateOnWhichMemberDeleteConversation() == null
                    || savedMessage.getSendingTime()
                    .after(conversationMember.getDateOnWhichMemberDeleteConversation())) {
                  deletedMessageReceivers.add(conversationMember.getMember());
                }
              } else if (!conversationMember.isConversationMuted() && !isMemberInOpenConversations) {
                receivers.add(conversationMember.getMember());
              }
            });
        notificationService.sendMessageNotification(deletedMessageReceivers, savedMessage, "NewMessageDeleted",
            sender.getName()
                + " has deleted a message.");

        notificationService.sendMessageNotification(receivers, savedMessage, "NewMessage", "New Message Received");
      }
      if (savedMessage.getMentions() != null) {
        notificationService.sendMessageNotification(savedMessage.getMentions(), savedMessage, "NewUserMentionGroupChat",
            "You had mentioned on group discussion");
      }
    }
  }

  private List<MessageDto> findMessagesAfterMemberDeleteConversation(Long conversationId,
      Date dateOnWhichMemberDeleteConversation, int... pageNumber) {
    if (hasPageNumber(pageNumber)) {
      return messageRepository.findByConversation_IdAndSendingTimeAfterOrderBySendingTimeDesc(
              conversationId, dateOnWhichMemberDeleteConversation, getPage(pageNumber))
          .stream()
          .map(messageMapper::messageToMessageDto)
          .toList();
    } else {
      return messageRepository.findByConversation_IdAndAfterDateOnWhichMemberHasDeletedConversation(
              conversationId, dateOnWhichMemberDeleteConversation)
          .stream()
          .map(messageMapper::messageToMessageDto)
          .toList();
    }
  }

  private List<MessageDto> findMessagesBetweenMemberLeftGroupAndDeleteConversation(
      Long conversationId, Date dateOnWhichMemberLeftGroup,
      Date dateOnWhichMemberDeleteConversation, int... pageNumber) {
    if (hasPageNumber(pageNumber)) {
      return messageRepository.findByConversation_IdAndSendingTimeBeforeAndSendingTimeAfterOrderBySendingTimeDesc(
              conversationId, dateOnWhichMemberLeftGroup, dateOnWhichMemberDeleteConversation,
              PageRequest.of(pageNumber[0] - 1, MAX_MESSAGES_PER_PAGE)).stream()
          .map(messageMapper::messageToMessageDto)
          .toList();
    } else {
      return messageRepository.findByConversation_IdAndBeforeMemberLeftGroupAndAfterDateOnWhichMemberHasDeletedConversation(
              conversationId,
              dateOnWhichMemberLeftGroup, dateOnWhichMemberDeleteConversation).stream()
          .map(messageMapper::messageToMessageDto)
          .toList();
    }
  }

  private List<MessageDto> findMessagesInConversation(Long conversationId, int... pageNumber) {
    if (hasPageNumber(pageNumber)) {
      return messageRepository.findByConversation_IdOrderBySendingTimeDesc(conversationId,
              getPage(pageNumber))
          .stream()
          .map(messageMapper::messageToMessageDto)
          .toList();
    } else {
      return messageRepository.findByConversation_Id(conversationId)
          .stream()
          .map(messageMapper::messageToMessageDto)
          .toList();
    }
  }

  private List<MessageDto> findMessagesBeforeMemberLeftGroup(Long conversationId,
      Date dateOnWhichMemberLeftGroup, int... pageNumber) {
    if (hasPageNumber(pageNumber)) {
      return messageRepository.findByConversation_IdAndSendingTimeBeforeOrderBySendingTimeDesc(
              conversationId, dateOnWhichMemberLeftGroup,
              PageRequest.of(pageNumber[0] - 1, MAX_MESSAGES_PER_PAGE)).stream()
          .map(messageMapper::messageToMessageDto)
          .toList();
    } else {
      return messageRepository.findByConversation_IdAndBeforeMemberLeftGroup(conversationId,
              dateOnWhichMemberLeftGroup).stream()
          .map(messageMapper::messageToMessageDto)
          .toList();
    }
  }

  private List<MessageDto> updateDtoReactions(List<MessageDto> dtos) {
    return dtos.stream().peek(dto -> {
      List<MessageReactionDto> result = dto.getReactions()
          .stream()
          .collect(Collectors.groupingBy(MessageReactionDto::getMember,
              Collectors.collectingAndThen(
                  Collectors.maxBy(Comparator.comparing(MessageReactionDto::getSendingTime)),
                  Optional::get)))
          .values()
          .stream()
          .toList();
      dto.setReactions(result);
    }).toList();
  }

  private boolean hasPageNumber(int... pageNumber) {
    return Arrays.stream(pageNumber).count() != 0;
  }

  private Pageable getPage(int... pageNumber) {
    return PageRequest.of(pageNumber[0] - 1, MAX_MESSAGES_PER_PAGE);
  }

  private void setSeenToNull(Long conversationId) {
    conversationMemberRepository.setSeenToNull(conversationId);
  }

  private void sendGptMsg(MessageDto messageDto, Long conversationId)
      throws SQLException, JsonProcessingException, OperationNotAuthorizedException {
    String gptResponse;
    try {
      gptResponse = chatbotService.processUserQuestion(messageDto.getContent());
    } catch (BadSqlGrammarException | SQLException | JsonProcessingException e) {
      gptResponse = "<p>Sorry, I couldn't generate an answer to this question!</p>";
    }
    MessageDto chatBotMessageDto = messageDto;
    chatBotMessageDto.setContent(gptResponse);
    List<Member> chatBotMembers = memberRepository.findByType("CHATBOT_MEMBER");
    MemberDto chatBotMemberDto = memberMapper.memberToMemberDto(chatBotMembers.isEmpty() ? null : chatBotMembers.get(0));
    chatBotMessageDto.setSender(chatBotMemberDto);
    chatBotMessageDto.setSendingTime(new Date());
    sendMessage(conversationId, chatBotMessageDto, null);
  }
}
