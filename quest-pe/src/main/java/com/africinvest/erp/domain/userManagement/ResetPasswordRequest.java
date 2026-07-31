package com.africinvest.erp.domain.userManagement;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Getter
@Setter
public class ResetPasswordRequest {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private AIUser user;

  @ManyToOne
  private InvestorPortalUser ipUser;

  @ManyToOne
  private CompanyPortalUser cpUser;

  @Column
  private String uuid;

  @Column
  private String shortToken;

  @Column
  private Date requestDate;


}
