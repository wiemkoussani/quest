package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatEntityDto {

  private List<DocumentDto> attachment;

  private String body;

  private Long id;

  private AIUserDto sender;

  private String subject;

  private List<MessageReceiverDto> receivers;

  private List<AfricinvestEntityDto> relatedTo;

  public ChatEntityDto() {
    this.attachment = new ArrayList<DocumentDto>();
    this.receivers = new ArrayList<MessageReceiverDto>();
    this.relatedTo = new ArrayList<AfricinvestEntityDto>();
  }
}
