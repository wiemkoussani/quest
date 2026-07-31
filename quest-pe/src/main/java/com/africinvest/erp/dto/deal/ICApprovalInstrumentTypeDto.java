package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.javers.core.metamodel.annotation.DiffIgnore;

@Getter
@Setter
public class ICApprovalInstrumentTypeDto {

  @DiffIgnore
  private Long id;

  private String value;

  private boolean active = true;

  private Integer sortRank;

  private List<ParameterDto> subInstrumentType;

  private boolean hasFcy;

  public ICApprovalInstrumentTypeDto() {

    subInstrumentType = new ArrayList<ParameterDto>();
  }
}
