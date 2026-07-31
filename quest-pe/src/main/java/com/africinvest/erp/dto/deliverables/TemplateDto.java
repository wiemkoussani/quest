package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.enumerations.TemplateDisplayModeEnum;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TemplateDto {

  private Long id;

  private String name;

  private ParameterDto categoryParam;

  private String description;

  private TemplateDisplayModeEnum displayMode;

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof TemplateDto)) {
      return false;
    }
    TemplateDto that = (TemplateDto) o;
    return Objects.equals(getId(), that.getId());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getId());
  }
}
