package com.africinvest.erp.dto.formBuilder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomSectionDetailsDto {
  private Long id;
  private String sectionName;
  private String visibilityKey;
  private Boolean isEnabled;
  private Boolean isDynamicSection;
  private Boolean hasMultipleTabView;
  private int sectionOrder;
  private List<CustomTabViewDto> customTabViews;
  private String icon;
}
