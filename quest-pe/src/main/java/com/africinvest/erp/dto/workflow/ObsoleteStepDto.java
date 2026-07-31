package com.africinvest.erp.dto.workflow;

import java.util.Objects;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ObsoleteStepDto {

  private String label;

  public ObsoleteStepDto() {
  }

  public ObsoleteStepDto(String label) {
    this.label = label;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof ObsoleteStepDto)) {
      return false;
    }
    ObsoleteStepDto that = (ObsoleteStepDto) o;
    return Objects.equals(getLabel(), that.getLabel());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getLabel());
  }
}
