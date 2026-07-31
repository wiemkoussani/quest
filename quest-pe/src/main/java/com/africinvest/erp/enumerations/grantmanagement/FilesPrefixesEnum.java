package com.africinvest.erp.enumerations.grantmanagement;

import lombok.Getter;


@Getter
public enum FilesPrefixesEnum {
  DECISION("DOA_", "DEC_"),
  FIRST_UNLOCK_REQUEST("DEB_", "DEM_DEB_", "RIB_", "ATT_DEB_"),
  SECOND_UNLOCK_REQUEST("DEB_", "DEM_DEB_", "RIB_", "ATT_DEB_", "ATT_EP_");

  private final String[] prefixes;

  FilesPrefixesEnum(String... prefixes) {
    this.prefixes = prefixes;
  }
}
