package com.africinvest.erp.dto.checklist;

import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckListParametersDto {

  private List<GICSDto> activity;

  private String companyName;

  private LocationDto Country;

  private String dropboxLink;

  public CheckListParametersDto() {
    this.activity = new ArrayList<GICSDto>();
  }
}
