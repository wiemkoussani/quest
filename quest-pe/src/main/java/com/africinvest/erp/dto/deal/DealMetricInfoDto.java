package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.parameter.CurrencyDto;
import java.util.Date;
import lombok.*;

@Data
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DealMetricInfoDto {

  private Boolean isFCY;

  private Boolean isSecondFCY;

  private CurrencyDto dealCurrency;

  private CurrencyDto firstFundCurrency;

  private CurrencyDto secondFundCurrency;

  private Date companyClosingDate;

  private Boolean companyClosingDateDisabled;

  private CurrencyDto companyCurrency;
}