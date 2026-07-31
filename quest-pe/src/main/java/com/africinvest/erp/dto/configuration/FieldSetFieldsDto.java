package com.africinvest.erp.dto.configuration;

import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FieldSetFieldsDto {

  OverviewFieldRelatedFieldSetEnum fieldSet;

  Set<MandatoryFieldsEnum> mandatoryFields;


  FieldSetFieldsDto primaryFieldSet;

  FieldSetFieldsDto secondaryFieldSet;


  public FieldSetFieldsDto() {
    mandatoryFields = new HashSet<>();
  }
}
