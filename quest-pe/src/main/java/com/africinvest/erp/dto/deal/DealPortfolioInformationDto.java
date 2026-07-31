package com.africinvest.erp.dto.deal;

import java.util.Map;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DealPortfolioInformationDto {

  public Map<String, Object> missedValuationQuarter;

  public Map<String, Object> missedValuationTransaction;

  public Map<String, Object> missedOverrideSimulation;

  public boolean missedInformation;
}
