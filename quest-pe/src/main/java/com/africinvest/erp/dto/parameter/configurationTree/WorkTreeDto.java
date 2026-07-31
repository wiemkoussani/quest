package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.WorkCategoryDto;
import java.util.ArrayList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WorkTreeDto {

  private ArrayList<WorkCategoryDto> workCategories;

  private ParameterDto maximumHoursWorkingPerDay;
}
