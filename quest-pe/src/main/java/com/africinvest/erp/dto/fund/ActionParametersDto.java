package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ActionParametersDto {

  private List<AIUserDto> owners;

  public ActionParametersDto() {
    super();
    this.owners = new ArrayList<AIUserDto>();
  }
}
