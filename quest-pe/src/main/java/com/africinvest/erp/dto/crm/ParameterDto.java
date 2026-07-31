package com.africinvest.erp.dto.crm;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import lombok.Getter;
import lombok.Setter;
import org.javers.core.metamodel.annotation.DiffIgnore;

@Getter
@Setter
public class ParameterDto {

  @DiffIgnore
  private Long id;

  @DiffIgnore
  //@JsonIgnore
  private ParameterTypeEnum type;

  private String value;

  private boolean active = true;

  private Integer sortRank;

  private boolean defaultValue = false;


  public ParameterDto() {

  }

  public ParameterDto(String value) {
    super();
    this.value = value;
  }

  public ParameterDto(Long id, ParameterTypeEnum type, String value, boolean active,
      Integer sortRank, boolean defaultValue) {
    this.id = id;
    this.type = type;
    this.value = value;
    this.active = active;
    this.sortRank = sortRank;
    this.defaultValue = defaultValue;
  }
  

  public ParameterDto(Long id, String value) {
    this.id = id;
    this.value = value;
  }

  @Deprecated
  public Parameter toParameter() {
    Parameter parameter = new Parameter();
    if (id != null) {
      parameter.setId(id);
    }
    if (value != null) {
      parameter.setValue(value);
    }
    if (type != null) {
      parameter.setType(type);
    }
    parameter.setActive(isActive());
    parameter.setSortRank(sortRank);
    parameter.setDefaultValue(defaultValue);
    return parameter;
  }

  // @Override
  // public int hashCode() {
  // return this.id.intValue();
  // }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof ParameterDto parameterDto) {
      if (parameterDto.getId().equals(this.id) && parameterDto.getType().equals(this.type)) {
        isEqual = true;
      }
    }
    return isEqual;
  }

}
