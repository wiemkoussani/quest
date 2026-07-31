package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.chat.Conversation;
import com.africinvest.erp.domain.chat.Message;
import com.africinvest.erp.dto.chat.ConversationDto;
import com.africinvest.erp.repository.chat.MessageRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {DocumentMapper.class,MessageMapper.class})

public abstract class ConversationMapper {

  @Autowired
  protected AIUserRepository userRepository;

  @Autowired
  protected MessageRepository messageRepository;
  @Autowired
  protected MessageMapper messageMapper;

  @Mapping(target = "messages", ignore = true)
  @Mapping(target = "lastMessage",source = "conversation.lastMessage")
  public abstract ConversationDto conversationToConversationDto(Conversation conversation);


  @Mapping(target = "messages", source = "messages", qualifiedByName = "getMessageById")
  @Mapping(target = "lastMessage",source = "conversation", qualifiedByName = "getConversationLastMessage")
  public abstract Conversation conversationDtoToConversation(ConversationDto conversation);

  @Named("getMessageById")
  protected Message getMessageById(Long id) {
    return messageRepository.findById(id).get();
  }
  @Named("getConversationLastMessage")
  protected Message getConversationLastMessage(ConversationDto conversation) {
    if(conversation.getLastMessage()!=null) {
      return messageRepository.findById(conversation.getLastMessage().getId()).get();
    }
    return null;
  }

}
