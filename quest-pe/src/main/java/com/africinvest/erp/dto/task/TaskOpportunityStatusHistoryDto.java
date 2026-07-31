package com.africinvest.erp.dto.task;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskOpportunityStatusHistoryDto {
  private Long id;

  private String status;

  private String comment;

  private Date changeDate;
}
