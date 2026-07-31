package com.africinvest.erp.dto.crm;

import com.africinvest.erp.domain.crm.Phone;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PhoneDto {

  private Long id;

  private String phone;

  @JsonProperty(value = "isMain")
  private boolean isMain;

  @Deprecated
  public Phone toPhone() {
    Phone phone = new Phone();
    phone.setId(this.id);
    phone.setPhone(this.phone);
    phone.setMain(this.isMain);
    return phone;
  }

}
