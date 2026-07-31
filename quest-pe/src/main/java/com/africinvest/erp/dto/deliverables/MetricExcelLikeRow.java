package com.africinvest.erp.dto.deliverables;

import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricExcelLikeRow {

  private MetricValueDto info;
  private Map<String, MetricValueDto> values = new LinkedHashMap<>();

}
