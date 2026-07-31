package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AffiliateDto {

  private String activity;

  private List<AfricinvestEntityDto> boardRepresentatives;

  private Double hold;

  private Long id;

  private AfricinvestEntityDto name;

  public AffiliateDto() {
    super();
    this.boardRepresentatives = new ArrayList<AfricinvestEntityDto>();
  }
}
