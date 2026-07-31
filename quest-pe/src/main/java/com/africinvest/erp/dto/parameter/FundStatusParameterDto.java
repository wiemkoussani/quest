package com.africinvest.erp.dto.parameter;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.javers.core.metamodel.annotation.DiffIgnore;

@Getter
@Setter
@NoArgsConstructor
public class FundStatusParameterDto {

  @DiffIgnore
  private Long id;

  private String value;

  private boolean active = true;

  private Integer sortRank;

  private boolean displayedInDealSnapshot;

  private boolean defaultValue;
}
