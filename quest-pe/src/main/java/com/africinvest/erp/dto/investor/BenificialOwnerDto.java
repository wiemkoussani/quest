package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BenificialOwnerDto {

  private Long id;

  private AfricinvestEntityDto name;

  private Double owned;

  private Boolean usPerson;

}
