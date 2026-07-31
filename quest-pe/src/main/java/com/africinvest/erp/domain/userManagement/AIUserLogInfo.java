package com.africinvest.erp.domain.userManagement;

import java.util.Date;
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
public class AIUserLogInfo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date logDate;

  @Column
  private String ipAddress;

  @Column
  private String location;

  @ManyToOne
  private AIUser loggedUser;

  public AIUserLogInfo() {
  }
}
