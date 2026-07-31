package com.africinvest.erp.dto.checklist;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomChecklistDto {

  private Long id;
  private String name;
  private String description;
  private Boolean active;
}
