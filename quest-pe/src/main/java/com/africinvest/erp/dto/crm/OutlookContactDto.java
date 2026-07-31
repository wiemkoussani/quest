package com.africinvest.erp.dto.crm;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OutlookContactDto extends ContactDto {

  private boolean conflicted;

  public OutlookContactDto() {
    super();
  }
}
