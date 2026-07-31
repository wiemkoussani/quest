package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AffiliateCtkdDto {

  private Long id;
  private AfricinvestEntityDto name;
  private Double shareholdingPercentage;
  private String description;
}
