package com.africinvest.erp.dto.general;

import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class StaticCategoryDto {

  private Long id;
  private String value;
  private Set<StaticSubCategoryDto> subCategories;
  private boolean isDynamic = false;


}
