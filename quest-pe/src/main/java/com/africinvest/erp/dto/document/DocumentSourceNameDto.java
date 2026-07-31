package com.africinvest.erp.dto.document;

import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DocumentSourceNameDto {

  private String moduleName;

  private String sectionName;

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DocumentSourceNameDto that = (DocumentSourceNameDto) o;
    return Objects.equals(moduleName, that.moduleName) && Objects.equals(sectionName, that.sectionName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(moduleName, sectionName);
  }

}
