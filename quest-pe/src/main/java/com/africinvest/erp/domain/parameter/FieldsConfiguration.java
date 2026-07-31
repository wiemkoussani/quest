package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.dto.configuration.FieldsConfigurationDto;
import com.africinvest.erp.enumerations.FieldsConfigurationEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class FieldsConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  private FieldsConfigurationEnum fieldKey;

  @Column
  private boolean editable;

  public FieldsConfiguration() {
  }

  @Deprecated
  public FieldsConfigurationDto toFieldsConfigurationDto() {
    FieldsConfigurationDto dto = new FieldsConfigurationDto();
    dto.setId(this.id);
    dto.setKey(this.fieldKey);
    dto.setEditable(this.editable);
    return dto;
  }
}
