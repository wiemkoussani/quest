package com.africinvest.erp.dto.deal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
public class HiddenIdentifiersDto {

  Set<String> hiddenIdentifiers;

  Set<String> hiddenIdentifiersForCompanyPortal;

  Set<String> hiddenIdentifiersForInvestorPortal;

  public HiddenIdentifiersDto() {
    hiddenIdentifiers = new HashSet<>();
    hiddenIdentifiersForCompanyPortal = new HashSet<>();
    hiddenIdentifiersForInvestorPortal = new HashSet<>();
  }
}
