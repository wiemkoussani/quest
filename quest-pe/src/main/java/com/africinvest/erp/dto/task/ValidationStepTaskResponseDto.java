package com.africinvest.erp.dto.task;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidationStepTaskResponseDto {

  private Long id;
  private boolean valid;
  private String comment;
}
