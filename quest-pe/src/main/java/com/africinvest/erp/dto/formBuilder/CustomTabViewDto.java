package com.africinvest.erp.dto.formBuilder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomTabViewDto {
  private Long id;
  private String tabViewName;
  private int tabViewOrder;
  private String visibilityKey;
  private Boolean isEnabled;
  private Boolean invisible;
  private Boolean isDynamicTabView;
}
