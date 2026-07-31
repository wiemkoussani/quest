package com.africinvest.erp.service.impl.chat;

import com.africinvest.erp.domain.chat.Member;
import com.africinvest.erp.domain.chat.Message;
import com.africinvest.erp.dto.chat.MessageDto;
import com.africinvest.erp.exception.OperationNotAuthorizedException;
import com.africinvest.erp.repository.chat.IMemberRepository;
import com.africinvest.erp.repository.chat.MessageRepository;
import com.africinvest.erp.service.chat.IChatSearchService;
import com.africinvest.erp.service.chat.IConversationMembersService;
import com.africinvest.erp.service.chat.IConversationMessagesService;
import java.security.Principal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatSearchServiceImpl implements IChatSearchService {

  private static final int MESSAGE_BLOC_SIZE = 25;
  private final IConversationMembersService conversationMembersService;
  private final IConversationMessagesService conversationMessagesService;
  private final MessageRepository messageRepository;
  private final IMemberRepository memberRepository;

  @Override
  public Set<MessageDto> searchMessagesByWord(String word, Long conversationId, Long currentMemberId,
      Principal principal)
      throws OperationNotAuthorizedException {
    Member member = memberRepository.findById(currentMemberId).orElse(null);
    if (!conversationMembersService.checkAuthorization(member, principal)) {
      throw new OperationNotAuthorizedException();
    }
    String upperCaseWord = word.toUpperCase();
    List<MessageDto> messages = conversationMessagesService.getMessages(conversationId, currentMemberId, principal);
    return messages.stream()
        .filter(message -> message.getContent() != null)
        .filter(message -> !message.isDeleted())
        .filter(message -> Jsoup.parse(message.getContent()).text().toUpperCase().contains(upperCaseWord))
        .collect(Collectors.toSet());
  }

  @Override
  public List<MessageDto> loadMessagesBySearchArrows(Long messageId, Long conversationId, Long currentUserId, Principal principal)
      throws OperationNotAuthorizedException {
    Message message = messageRepository.getReferenceById(messageId);
    List<Message> messageList = messageRepository.findAllByConversation_IdOrderBySendingTimeDesc(conversationId);
    int block = getBlockByMessage(message, messageList);
    return conversationMessagesService.loadMessages(block * MESSAGE_BLOC_SIZE, MESSAGE_BLOC_SIZE, conversationId, currentUserId, principal);
  }

//  private List<Message> searchMessagesContainingWord(List<Message> messageList, String word) {
//    return  messageList.stream()
//        .filter(message -> message.getContent() != null)
//        .filter(message -> !message.isDeleted())
//        .filter(message -> Jsoup.parse(message.getContent()).text().contains(word))
//        .collect(Collectors.toList());
//  }

  private int getBlockByMessage(Message message, List<Message> messageList) {
    int indexOfMessage = findIndexOfMessage(message, messageList);
    return indexOfMessage / MESSAGE_BLOC_SIZE;
  }

  private int findIndexOfMessage(Message message, List<Message> messageList) {
    return messageList.indexOf(message);
  }

}
