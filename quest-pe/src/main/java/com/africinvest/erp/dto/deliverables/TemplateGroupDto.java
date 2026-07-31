package com.africinvest.erp.dto.deliverables;

import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TemplateGroupDto {

  private Long id;
  private String name;
  private Set<TemplateDto> templates;
  private String category;

  public TemplateGroupDto() {
    this.templates = new HashSet<>();
  }
}
