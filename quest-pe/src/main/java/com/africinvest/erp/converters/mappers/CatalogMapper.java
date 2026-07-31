package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.deliverable.Metric;
import com.africinvest.erp.domain.deliverable.MetricDefinition;
import com.africinvest.erp.domain.deliverable.MetricSection;
import com.africinvest.erp.dto.deliverables.MetricDto;
import com.africinvest.erp.dto.deliverables.MetricSectionDto;
import com.africinvest.erp.dto.deliverables.MetricSectionNameDto;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {
    ParameterMapper.class,
    CommonMapperService.class})

public abstract class CatalogMapper {

  @Autowired
  protected CommonMapperService commonMapperService;


  @Mapping(source = "definitions", target = "definitions", qualifiedByName = "transformMetricDefinition")
  public abstract Metric metricDtoToMetric(MetricDto dto);


  public abstract MetricSection metricSectionNameDtoToMetricSection(
      MetricSectionNameDto metricSectionName);


  public abstract MetricDto metricToMetricDto(Metric metric);


  @Mapping(target = "metrics", ignore = true)
  @Mapping(target = "parentSection", ignore = true)
  @Mapping(target = "subSections", ignore = true)
  public abstract MetricSection metricSectionDtoToMetricSection(MetricSectionDto dto);


  public abstract MetricSectionDto metricSectionToMetricSectionDto(MetricSection section);


  public abstract MetricSectionNameDto metricSectionToMetricSectionNameDto(MetricSection section);

  @Named("transformMetricDefinition")
  protected List<MetricDefinition> transformMetricDefinition(
      List<MetricDefinition> metricDefinitions) {
    metricDefinitions.forEach(metricDefinition -> metricDefinition.setDefinition(
        commonMapperService.transformTextEditorString(metricDefinition.getDefinition())));
    return metricDefinitions;
  }


}
