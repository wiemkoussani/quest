package com.africinvest.erp.domain.userManagement;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Getter
@Setter
@Table(name = "user_session")
public class UserSession {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private AIUser user;

  @ManyToOne
  private CompanyPortalUser cpUser;

  private String token;

  private String ipAddress;

  private String browserName;

  private Date createdAt;


}
