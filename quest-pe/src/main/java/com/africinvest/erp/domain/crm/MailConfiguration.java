package com.africinvest.erp.domain.crm;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table
@Getter
@Setter
public class MailConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String host;

  private int port;

  private String protocol;

  @Column(unique = true)
  private String domain;

  @Column(nullable = false, columnDefinition = "boolean default false")
  private boolean defaultConfig;

  public Long getId() {
    return id;
  }

}
