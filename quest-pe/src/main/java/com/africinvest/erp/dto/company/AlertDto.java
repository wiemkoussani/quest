package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.commons.AlertAssigneeDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AlertDto {

  private CompanyNameDto company;

  private String description;

  private Long endDate;

  private FundNameDto fund;

  private Long id;

  private Integer reminderBefore;

  private Long startDate;

  private ParameterDto type;

  private boolean reminderDateChanged;

  private List<AfricinvestEntityDto> relatedTo = new ArrayList<>();

  private List<AlertAssigneeDto> assignees = new ArrayList<>();

  private Long permissionLevel = 0L;
}
