package com.africinvest.erp.domain.crm;

import com.africinvest.erp.dto.crm.EmailDto;
import com.africinvest.erp.dto.userManagement.EmailUserManagementDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Email {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private boolean isMain;

  @Column
  private String mail;

  @ManyToOne
  private Contact mailOwner;

  public Email() {
  }

  public Email(String email) {
    this.mail = email;
  }

  @Deprecated
  public EmailDto toEmailDto() {
    EmailDto emailDto = new EmailDto();
    if (this.id != null) {
      emailDto.setId(this.id);
    }
    if (this.mail != null) {
      emailDto.setMail(this.mail);
    }
    emailDto.setMain(this.isMain);
    return emailDto;
  }

  @Deprecated
  public EmailUserManagementDto toEmailUserManagementDto() {
    EmailUserManagementDto emailDto = new EmailUserManagementDto();
    emailDto.setId(this.id);
    emailDto.setMail(this.mail);
    return emailDto;
  }

  @Override
  public boolean equals(Object obj) {
    if (obj instanceof Email email) {
      if (email.getId().equals(this.getId())) {
        return true;
      }
    }
    return false;
  }

}
