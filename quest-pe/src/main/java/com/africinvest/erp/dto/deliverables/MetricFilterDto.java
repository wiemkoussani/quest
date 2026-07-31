package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.deal.DealMetricInfoDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.enumerations.PeriodTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
public class MetricFilterDto {

  private Set<TemplateDto> templates;

  private Set<OrderedParameterDto> scenario;

  private List<Integer> years;

  private Set<PeriodTypeEnum> periodicity;

  private Date entreeDate;

  private Map<Long, List<MetricsGroupDto>> templatesVerbose;

  private List<UnselectedMetricsDto> unselectedMetrics;

  private List<UnselectedGroupDto> unselectedGroups;

  private List<MetricTemplateInstanceReviewInformationDto> reviews;

  private DealMetricInfoDto dealMetricInfo;

  public MetricFilterDto() {
    this.templates = new HashSet<>();
    this.scenario = new HashSet<>();
    this.years = new ArrayList<>();
    this.periodicity = new HashSet<>();
    this.entreeDate = null;
    this.templatesVerbose = new LinkedHashMap<>();
    this.unselectedMetrics = new ArrayList<>();
    this.unselectedGroups = new ArrayList<>();
    this.reviews = new ArrayList<>();
    this.dealMetricInfo = new DealMetricInfoDto();
  }
}
