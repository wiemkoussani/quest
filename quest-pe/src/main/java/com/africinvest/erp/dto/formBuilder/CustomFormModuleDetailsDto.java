package com.africinvest.erp.dto.formBuilder;

import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomFormModuleDetailsDto {
  private Long id;
  private CustomFormModulesEnum moduleName;
  private String visibilityKey;
  private List<CustomSectionDetailsDto> customSections;
}
