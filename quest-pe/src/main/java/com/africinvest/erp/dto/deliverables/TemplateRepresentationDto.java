package com.africinvest.erp.dto.deliverables;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TemplateRepresentationDto {

  private boolean enableOverwrite = false;

  private String representation;

  //Deprecated
  private List<String> overrides;

  public TemplateRepresentationDto() {
  }
}
