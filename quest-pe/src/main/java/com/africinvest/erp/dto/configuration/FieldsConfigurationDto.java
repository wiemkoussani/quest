package com.africinvest.erp.dto.configuration;

import com.africinvest.erp.domain.parameter.FieldsConfiguration;
import com.africinvest.erp.enumerations.FieldsConfigurationEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FieldsConfigurationDto {

  private Long id;

  private FieldsConfigurationEnum key;

  private boolean editable;

  public FieldsConfigurationDto() {
  }

  @Deprecated
  public FieldsConfiguration toFieldsConfiguration() {
    FieldsConfiguration fieldsConfiguration = new FieldsConfiguration();
    fieldsConfiguration.setId(this.id);
    fieldsConfiguration.setFieldKey(this.key);
    fieldsConfiguration.setEditable(this.editable);
    return fieldsConfiguration;
  }
}
