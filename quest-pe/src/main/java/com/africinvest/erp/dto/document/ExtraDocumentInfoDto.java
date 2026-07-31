package com.africinvest.erp.dto.document;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExtraDocumentInfoDto {

  private Long id;
  private Integer year;
  private String category;
  private Long categoryId;
  private AfricinvestEntityDto africInvestEntityDto;
}
