package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.ParameterSectionEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OtherAeParameterDto {

  private Long id;

  private Date creationDate;

  private String value;

  private AfricinvestEntityDto relatedEntity;

  private OtherParameterDto otherParameter;

  private ParameterSectionEnum section;

  public OtherAeParameterDto() {
  }
}
