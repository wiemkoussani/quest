package com.africinvest.erp.dto.crm;

import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import lombok.Data;

@Data
public class OutlookTagsDto {

  private Long id;

  private String name;

  private String subType;

  private AfricinvestEntityEnumType type;
}
