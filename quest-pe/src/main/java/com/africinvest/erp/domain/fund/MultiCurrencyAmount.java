package com.africinvest.erp.domain.fund;

import java.math.BigDecimal;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MultiCurrencyAmount {

  private BigDecimal amountIC = BigDecimal.valueOf(0);
  private BigDecimal amountCC = BigDecimal.valueOf(0);
  private BigDecimal amountFC = BigDecimal.valueOf(0);
}
