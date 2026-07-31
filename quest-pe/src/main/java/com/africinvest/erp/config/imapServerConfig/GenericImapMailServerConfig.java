package com.africinvest.erp.config.imapServerConfig;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public abstract class GenericImapMailServerConfig {
  private String PROTOCOL;
  private String HOST;
  private Integer PORT;
}
