package com.africinvest.erp.dto.commons;

import com.africinvest.erp.enumerations.MessageReceiverTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessageReceiverDto {

  private Long id;

  private Long entityId;

  private String name;

  private MessageReceiverTypeEnum type;

  public MessageReceiverDto() {
  }
}
