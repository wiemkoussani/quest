package com.africinvest.erp.dto.chat;

import com.africinvest.erp.service.chat.IMember;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatBotMemberDto implements IMember {

  private Long id;
  private String name;
}
