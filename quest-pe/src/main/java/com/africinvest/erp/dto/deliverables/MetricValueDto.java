package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.domain.deliverable.MetricDefinition;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricValueDto {

  private String label;

  private String value;

  private String key;

  private MetricReportingFormatEnum format;

  private List<String> suggestions;

  private Long templateDataId;

  private String labelHistory;

  private boolean currencyUnit;

  private boolean withUnit;

  private boolean mutable;

  private ParameterDto unit;

  private String template;

  private boolean hasFormula;

  private List<String> formulaMembersKeys;

  private String group;

  private List<MetricDefinition> definitions;

  private long templateInstanceId;

  private boolean required = false;

  private Long metricTemplateInstanceId;

  private Long reviewId;

  private List<CrossFormulaDetails> crossFormulaDependenciesInfo = new ArrayList<>();

  private boolean isMutated;

  private boolean isPercentage;

  private Date date;

  private Long companyId;

  private String category;

  private String identifier;

  public MetricValueDto() {
    this.suggestions = new ArrayList<String>();
  }

  public MetricValueDto(String label, String value, String key, MetricReportingFormatEnum format) {
    this.label = label;
    this.value = value;
    this.key = key;
    this.format = format;
    this.suggestions = new ArrayList<String>();
    this.formulaMembersKeys = new ArrayList<String>();
  }

  public MetricValueDto(String label, String key) {
    this.label = label;
    this.key = key;
    this.suggestions = new ArrayList<String>();
    this.formulaMembersKeys = new ArrayList<String>();
  }

  public MetricValueDto(MetricValueDto metricValueDto) {
    super();
    this.setPercentage(metricValueDto.isPercentage());
    this.setKey(metricValueDto.getKey());
    this.setGroup(metricValueDto.getGroup());
    this.setFormat(metricValueDto.getFormat());
    this.setLabel(metricValueDto.getLabel());
    this.setDate(metricValueDto.getDate());
    this.setMutated(metricValueDto.isMutated());
    this.setCrossFormulaDependenciesInfo(metricValueDto.getCrossFormulaDependenciesInfo());
    this.setMutable(metricValueDto.isMutable());
    this.setReviewId(metricValueDto.getReviewId());
    this.setMetricTemplateInstanceId(metricValueDto.getMetricTemplateInstanceId());
    this.setTemplateInstanceId(metricValueDto.getTemplateInstanceId());
    this.setRequired(metricValueDto.isRequired());
    this.setTemplateDataId(metricValueDto.getTemplateDataId());
    this.setDefinitions(metricValueDto.getDefinitions());
    this.setValue(metricValueDto.getValue());
    this.setUnit(metricValueDto.getUnit());
    this.setWithUnit(metricValueDto.isWithUnit());
    this.setCurrencyUnit(metricValueDto.isCurrencyUnit());
    this.setHasFormula(metricValueDto.isHasFormula());
    this.setLabelHistory(metricValueDto.getLabelHistory());
    this.setSuggestions(metricValueDto.getSuggestions());
    this.setFormulaMembersKeys(metricValueDto.getFormulaMembersKeys());
    this.setTemplate(metricValueDto.getTemplate());
  }
}
