package com.africinvest.erp.dto.fundRaising;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO to display fundraising opportunities for a specific fund.
 * Contains only the essential properties for agent display.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Deprecated
public class FundRaisingOpportunitiesDto {

  private String fundName;
  private Long totalCount;
  private List<FundRaisingOpportunityDto> opportunities;

  public FundRaisingOpportunitiesDto(String fundName, Long totalCount) {
    this.fundName = fundName;
    this.totalCount = totalCount;
    this.opportunities = new ArrayList<>();
  }
}
