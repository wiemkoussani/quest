package com.africinvest.erp.dto.timesheet;

import com.africinvest.erp.dto.parameter.WorkCategoryDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkLoadDto {

  WorkCategoryDto category;
  double volume;

  public WorkLoadDto() {
  }

}
