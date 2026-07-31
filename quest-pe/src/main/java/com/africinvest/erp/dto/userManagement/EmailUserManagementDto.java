package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.domain.crm.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmailUserManagementDto {

  private Long id;

  @NotNull
  @org.hibernate.validator.constraints.Email
  private String mail;

  public EmailUserManagementDto() {
  }

  @Deprecated
  public Email toEmail() {
    Email newEmail = new Email();
    newEmail.setId(id);
    newEmail.setMail(mail);
    return newEmail;
  }
}
