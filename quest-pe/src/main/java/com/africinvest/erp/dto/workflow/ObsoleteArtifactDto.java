package com.africinvest.erp.dto.workflow;

import java.util.Objects;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ObsoleteArtifactDto {

  private String label;

  private String step;

  public ObsoleteArtifactDto() {
  }

  public ObsoleteArtifactDto(String label, String step) {
    this.label = label;
    this.step = step;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof ObsoleteArtifactDto)) {
      return false;
    }
    ObsoleteArtifactDto that = (ObsoleteArtifactDto) o;
    return Objects.equals(getLabel(), that.getLabel()) &&
        Objects.equals(getStep(), that.getStep());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getLabel(), getStep());
  }
}
