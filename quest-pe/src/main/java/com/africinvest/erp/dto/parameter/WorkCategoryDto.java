package com.africinvest.erp.dto.parameter;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkCategoryDto {

  private Long id;

  private String Label;

  private List<WorkCategoryDto> subCategories;

  private WorkCategoryDto parent;

  private Boolean active;

  private Integer sortRank;

  public WorkCategoryDto() {
    this.subCategories = new ArrayList<>();
  }

}
