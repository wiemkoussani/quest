package com.africinvest.erp.dto.deliverables;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class MetricConfigurationDto {

  public static final int NB_OF_COLUMNS = 100;
  private Long id;

  private Integer nbOfColumns;

  private boolean sort;

  private List<TemplateDto> templates;

  private List<String> identifiers;

  private List<String> hiddenIdentifiersForInvestorPortal;

  private List<String> hiddenIdentifiersForCompanyPortal;

  private boolean adaptable;

  private boolean exist;

  private boolean isCompanyConfig;

  private String category;

  public MetricConfigurationDto() {
    this.templates = new ArrayList<>();
    this.identifiers = new ArrayList<>();
    this.hiddenIdentifiersForCompanyPortal = new ArrayList<>();
    this.hiddenIdentifiersForInvestorPortal = new ArrayList<>();
    this.exist = true;
    this.sort = true;
    this.adaptable = true;
    this.nbOfColumns = NB_OF_COLUMNS;
  }
}
