package com.africinvest.erp.dto.fund;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ManagementFeesWrapperDto {

  private Long fundId;

  private List<ManagementFeesConfigurationDto> configurationsDto;

  public ManagementFeesWrapperDto() {
    this.configurationsDto = new ArrayList<ManagementFeesConfigurationDto>();
  }
}
