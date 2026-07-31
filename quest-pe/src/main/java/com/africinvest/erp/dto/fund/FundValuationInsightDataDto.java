package com.africinvest.erp.dto.fund;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FundValuationInsightDataDto {

  FundDetails fundDetails;
  List<Valuation> valuations;

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class FundDetails {

    private String name;
    private String type;
    private String status;
    private String legalForm;
  }

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class Valuation {

    private String name;
    private String value;
  }
}
