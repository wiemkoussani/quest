package com.africinvest.erp.dto.apiConfiguration;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MicrosoftCredentials {

  private String tenantId;
  private String clientId;
  private String secret;
  private String username;
  private String configName;
}