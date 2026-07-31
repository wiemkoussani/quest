package com.africinvest.erp.config.imapServerConfig;

public class ImapServerConfig extends GenericImapMailServerConfig {
  public ImapServerConfig(String host, Integer port, String protocol) {
    super(protocol, host, port);
  }
}
