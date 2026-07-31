package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.chat.ChatBotMember;
import com.africinvest.erp.dto.chat.ChatBotMemberDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface ChatBotMemberMapper {

  ChatBotMember chatBotMemberDtoToChatBotMember(ChatBotMemberDto chatBotMemberDto);

  ChatBotMemberDto chatBotMemberToChatBotMemberDto(ChatBotMember chatBotMember);
}
