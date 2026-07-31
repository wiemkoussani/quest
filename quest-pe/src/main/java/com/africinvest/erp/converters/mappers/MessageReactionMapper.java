package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.chat.MessageReaction;
import com.africinvest.erp.dto.chat.MessageReactionDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class , MemberMapper.class})
public interface MessageReactionMapper {

  MessageReaction messageReactionDtoToMessageReaction(MessageReactionDto messageReactionDto);

  MessageReactionDto messageReactionToMessageReactionDto(MessageReaction messageReaction);

  List<MessageReaction> messageReactionDtoListToMessageReactionList(List<MessageReactionDto> messageReactionDtoList);

  List<MessageReactionDto> messageReactionListToMessageReactionDtoList(List<MessageReaction> messageReactionList);
}
