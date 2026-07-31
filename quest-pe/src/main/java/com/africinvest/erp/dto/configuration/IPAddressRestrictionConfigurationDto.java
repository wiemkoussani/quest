package com.africinvest.erp.dto.configuration;

import com.africinvest.erp.enumerations.IPRestrictionStrategyEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IPAddressRestrictionConfigurationDto {

  private Long id;

  private IPRestrictionStrategyEnum strategy;

  private List<String> selectedAddress;

  public IPAddressRestrictionConfigurationDto() {
    this.selectedAddress = new ArrayList<String>();
  }
}
