package com.africinvest.erp.domain.crm;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.dto.crm.PhoneDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Phone {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private boolean isMain;

  @Column
  private String phone;

  @ManyToOne
  private AfricinvestEntity phoneOwner;

  @Deprecated
  public PhoneDto toPhoneDto() {
    PhoneDto phoneDto = new PhoneDto();
    phoneDto.setId(this.id);
    phoneDto.setPhone(this.phone);
    phoneDto.setMain(this.isMain);
    return phoneDto;
  }

}
