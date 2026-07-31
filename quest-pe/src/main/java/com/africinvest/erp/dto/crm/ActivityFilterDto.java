package com.africinvest.erp.dto.crm;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ActivityFilterDto {

  private List<ParameterDto> type = new ArrayList<>();

  private Date endDate;

  private Date startDate;

  private List<AfricinvestEntityDto> relatedTo = new ArrayList<>();
}
