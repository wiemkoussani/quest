package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MetricOperationDto {

  private Integer id;

  private String label;

  private String operation;

  private ParameterDto metricCategory;
}
