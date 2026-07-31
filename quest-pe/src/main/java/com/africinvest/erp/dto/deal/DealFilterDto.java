package com.africinvest.erp.dto.deal;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealFilterDto {

  private List<Long> funds;

  private List<Long> locations;

  private List<Long> officeInCharge;

  private List<String> status;

  private List<Long> sector;

  private List<Long> dealTemperature;

  private List<Long> africinvestSector;

  private Long ruleId;

  private boolean applyAccessRights = true;

  public DealFilterDto() {
    this.funds = new ArrayList<Long>();
    this.locations = new ArrayList<Long>();
    this.officeInCharge = new ArrayList<Long>();
    this.status = new ArrayList<String>();
    this.sector = new ArrayList<Long>();
    this.dealTemperature = new ArrayList<Long>();
    this.africinvestSector = new ArrayList<>();
    this.ruleId = -1L;
  }
}
