package com.africinvest.erp.dto.relations;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class DynamicLinkDto {

  Long linkId;
  AfricinvestEntityDto entity;
  String linkType;
  String linkSubType;
  String description;
}
