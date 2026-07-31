package com.africinvest.erp.dto.document;

import com.africinvest.erp.dto.parameter.CurrencyDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DisbursementSheetAttachement {

  private CurrencyDto currency;

  private Double amount;

  private String useOfFund;
}
