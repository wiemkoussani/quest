package com.africinvest.erp.dto.crm;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactEmailDto {

  private List<DocumentDto> attachment;

  private String body;

  private ContactDto contact;

  private Long id;

  private List<String> mails;

  private AIUserDto sender;

  private String subject;

  public ContactEmailDto() {
    this.attachment = new ArrayList<DocumentDto>();
    this.mails = new ArrayList<String>();
  }
}
