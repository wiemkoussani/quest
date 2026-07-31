package com.africinvest.erp.dto.general;

import java.util.Objects;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class StaticSubCategoryDto {

  private boolean isDynamic = false;
  private String value;

  public StaticSubCategoryDto(boolean isDynamic, String value) {
    this.isDynamic = isDynamic;
    this.value = value;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    StaticSubCategoryDto that = (StaticSubCategoryDto) o;
    // Check if both values are null
    if (value == null && that.value == null) {
      return true;
    }
    // Check if one value is null while the other is not
    if (value == null || that.value == null) {
      return false;
    }
    return value.equals(that.value);
  }

  @Override
  public int hashCode() {
    return Objects.hash(value);
  }
}
