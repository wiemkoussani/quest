package com.africinvest.erp.dto.crm;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MailConfigurationDto {

  private Long id;

  private String host;

  private int port;

  private String protocol;

  private String domain;
  
  private boolean defaultConfig;
}
