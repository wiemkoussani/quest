package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AffiliateParametersDto {

  private List<AfricinvestEntityDto> boardMembers;

  public AffiliateParametersDto() {
    super();
    this.boardMembers = new ArrayList<AfricinvestEntityDto>();
  }
}
