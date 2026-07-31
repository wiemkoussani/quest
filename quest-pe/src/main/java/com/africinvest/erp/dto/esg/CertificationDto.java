package com.africinvest.erp.dto.esg;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CertificationDto {

  private Long id;

  private String name;

  private Integer year;

  private Boolean planned;

  private Integer futureYear;
}
