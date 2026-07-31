package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.chat.Conversation;
import com.africinvest.erp.domain.chat.Message;
import com.africinvest.erp.dto.chat.MessageDto;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class, ConversationMapper.class, MessageDocumentMapper.class, MessageReactionMapper.class ,MemberMapper.class})
public interface MessageMapper {

  //TODO: check for infinite loop
  @Mapping(target = "conversation", source = "conversation.id")
  @Mapping(target = "membersUpdates", source = "memberUpdates")
  @Mapping(target = "message", source = "message", qualifiedByName = "messageToMessageDtoRecursive")
  MessageDto messageToMessageDto(Message message);

  @Named("messageToMessageDtoRecursive")
  @Mapping(target = "conversation", source = "conversation.id")
  @Mapping(target = "membersUpdates", source = "memberUpdates")
  MessageDto messageToMessageDtoRecursive(Message message);

  @Mapping(target = "memberUpdates", source = "membersUpdates")
  @Mapping(target = "conversation", expression = "java(conversation)")
  @Mapping(target = "message", source = "message", qualifiedByName = "messageDtoToMessageRecursive")
  Message messageDtoToMessage(MessageDto messageDto, @Context Conversation conversation);

  @Named("messageDtoToMessageRecursive")
  @Mapping(target = "memberUpdates", source = "membersUpdates")
  @Mapping(target = "conversation", expression = "java(conversation)")
  Message messageDtoToMessageRecursive(MessageDto messageDto, @Context Conversation conversation);
}
