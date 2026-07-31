package com.africinvest.erp.dto.crm;

import com.africinvest.erp.enumerations.ContactLinkTypeEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class ContactLinkDto {

  AfricinvestEntityDto entity;
  ContactLinkTypeEnum linkTypeEnum;
  String dynamicLinkType;
}
