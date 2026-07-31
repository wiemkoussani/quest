package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentDetailDto {

  private Long id;


  private AfricinvestEntityDto provider;

  private double amount;

  private FeesDto fee;
}
