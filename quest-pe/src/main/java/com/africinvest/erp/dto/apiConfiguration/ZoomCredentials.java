package com.africinvest.erp.dto.apiConfiguration;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ZoomCredentials {

  private String accountId;
  private String clientId;
  private String clientSecret;
  private String configName;
}
