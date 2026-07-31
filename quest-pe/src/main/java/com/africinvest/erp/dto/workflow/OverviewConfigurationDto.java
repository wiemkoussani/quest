package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OverviewConfigurationDto {

  private List<OverviewFieldsDto> overviewFieldsConfiguration = new ArrayList<OverviewFieldsDto>();

  private List<StatusDto> statusList = new ArrayList<StatusDto>();

}
