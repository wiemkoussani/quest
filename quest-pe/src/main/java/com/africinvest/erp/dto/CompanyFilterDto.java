package com.africinvest.erp.dto;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyFilterDto {

  private List<Long> funds;
  private List<Long> sectors;
  private List<Long> regions;
  private List<Long> officesInCharge;
  private List<Long> internalSectors;
}
