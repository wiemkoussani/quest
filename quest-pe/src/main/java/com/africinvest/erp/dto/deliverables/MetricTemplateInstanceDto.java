package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.document.DocumentDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricTemplateInstanceDto {

  private Long id;

  private String category;

  private CompanyNameDto company;

  private Period period;

  private Long templateInstanceId;

  private TemplateInstanceDto templateInstance;

  private String templateInstanceData;

  private String templateData;

  private TemplateDto templateDto;

  private DocumentDto document;

  private List<MetricTemplateInstanceReviewDto> reviews;

  private Date sourceDate;

  private Date date;

  private Long permissionLevel = 0L;

  public MetricTemplateInstanceDto() {
    this.reviews = new ArrayList<>();
  }
}
