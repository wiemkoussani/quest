package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.commons.Location;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter @Setter
public class OtherGovernorateDto {

  private boolean active = true;

  private List<DelegationDto> delegations;

  private Long id;

  private String name;

  private double longitude;

  private double latitude;

  private Integer sortRank;
}
