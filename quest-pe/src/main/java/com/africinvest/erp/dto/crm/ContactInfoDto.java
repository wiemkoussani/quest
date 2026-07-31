package com.africinvest.erp.dto.crm;

import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ContactInfoDto {

  private Long id;

  private String value;

  private boolean exclusive;

  private boolean main;

  private ParameterDto type;

  private ContactInfoEnum infoType;

  @Deprecated
  public ContactInfo toContactInfo() {
    ContactInfo contact = new ContactInfo();
    contact.setId(this.id);
    contact.setValue(this.value);
    contact.setExclusive(this.exclusive);
    contact.setMain(this.main);
    contact.setInfoType(this.infoType);
    if (this.type != null) {
      contact.setType(this.type.toParameter());
    }
    return contact;
  }
}
