package com.africinvest.erp.dto.crm;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.ExtraDetails;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.javers.core.metamodel.annotation.DiffIgnore;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class AfricinvestEntityDto {

  @DiffIgnore
  private Long id;

  private String name;

  @DiffIgnore
  private String subType;

  @DiffIgnore
  private AfricinvestEntityEnumType type;

  @DiffIgnore
  private AfricinvestEntityCategoryEnum category;

  private AfricinvestEntityDto parentGroup;

  private ExtraDetails extraDetails;

  public AfricinvestEntityDto() {
  }

  public AfricinvestEntityDto(Long id, String name, AfricinvestEntityEnumType type) {
    this.id = id;
    this.name = name;
    this.type = type;
  }

  public AfricinvestEntityDto(String name) {
    this.name = name;
  }

  public AfricinvestEntity toAfricinvestEntity() {
    AfricinvestEntity africinvestEntity = new AfricinvestEntity();
    africinvestEntity.setId(this.getId());
    return africinvestEntity;
  }

  public AfricinvestEntitySummary toAfricinvestEntitySummary() {
    AfricinvestEntitySummary africinvestEntitySummary = new AfricinvestEntitySummary();
    africinvestEntitySummary.setId(this.getId());
    africinvestEntitySummary.setName((this.getName()));
    return africinvestEntitySummary;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    AfricinvestEntityDto entityDto = (AfricinvestEntityDto) o;
    return Objects.equals(id, entityDto.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
