package com.africinvest.erp.dto.deliverables;

import java.util.ArrayList;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CatalogConfigurationDto {

  private ArrayList<MetricSectionDto> catalog;

  private ArrayList<Long> deletedMetrics;

  private ArrayList<Long> deletedMetricSections;
}
