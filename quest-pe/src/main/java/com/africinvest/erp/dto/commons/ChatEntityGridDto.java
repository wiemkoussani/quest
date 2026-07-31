package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatEntityGridDto {

  private List<DocumentDto> attachment;

  private String body;

  private Date creationDate;

  private Long id;

  private AIUserDto sender;

  private String subject;

  private List<AIUserDto> receivers;

  private List<AfricinvestEntityDto> relatedTo;

  public ChatEntityGridDto() {
    this.attachment = new ArrayList<DocumentDto>();
    this.receivers = new ArrayList<AIUserDto>();
    this.relatedTo = new ArrayList<AfricinvestEntityDto>();
  }

}
