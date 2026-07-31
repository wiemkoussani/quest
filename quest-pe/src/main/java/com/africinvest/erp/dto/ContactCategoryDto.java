package com.africinvest.erp.dto;

import com.africinvest.erp.enumerations.ContactLinkTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class ContactCategoryDto {

  private ContactLinkTypeEnum contactLinkType;

  private String value;

  private String label;
}
