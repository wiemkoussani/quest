package com.africinvest.erp.dto.deliverables;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MetricsListFilterDto {

  private List<Long> companies;

  private List<Long> categories;

}
