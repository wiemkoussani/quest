package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BidirectionalRelationParameterDto extends ParameterDto {

  private String originalLink;

  private String reverseLink;

  public BidirectionalRelationParameterDto() {
  }

  public BidirectionalRelationParameterDto(
      Long id,
      ParameterTypeEnum type,
      String value,
      boolean active,
      boolean defaultValue,
      Integer sortRank,
      String originalLink,
      String reverseLink
  ) {
    super(id, type, value, active, sortRank, defaultValue);
    this.originalLink = originalLink;
    this.reverseLink = reverseLink;
  }
}
