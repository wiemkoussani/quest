package com.africinvest.erp.domain.userManagement;

import com.africinvest.erp.enumerations.PasswordStatusEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Getter
@Setter
@Audited
@NoArgsConstructor
public class PasswordHistory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String password;

  private boolean active;

  private PasswordStatusEnum passwordStatus;

  private boolean mustChangedPassword;
  private Date dateOfModification;
  @ManyToOne
  private AIUser user;

  public PasswordHistory(String password, boolean active, PasswordStatusEnum passwordStatus, boolean mustChangedPassword, Date dateOfModification, AIUser user) {
    this.password = password;
    this.active = active;
    this.passwordStatus = passwordStatus;
    this.mustChangedPassword = mustChangedPassword;
    this.dateOfModification = dateOfModification;
    this.user = user;
  }
}
