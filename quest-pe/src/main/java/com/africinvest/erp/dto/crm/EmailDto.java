package com.africinvest.erp.dto.crm;

import com.africinvest.erp.domain.crm.Email;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmailDto {

  private Long id;

  private String mail;

  @JsonProperty(value = "isMain")
  private boolean isMain;

  private String owner;

  @Deprecated
  public Email toEmail() {
    Email email = new Email();
    if (this.id != null) {
      email.setId(this.id);
    }
    if (this.mail != null) {
      email.setMail(this.mail);
    }
    email.setMain(this.isMain);
    return email;
  }

}
