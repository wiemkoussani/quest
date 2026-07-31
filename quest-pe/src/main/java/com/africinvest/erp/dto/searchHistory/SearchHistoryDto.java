package com.africinvest.erp.dto.searchHistory;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SearchHistoryDto {
  private Long id;
  
  private String entityName;

  private AfricinvestEntityDto entitySummary;

  private DealNameDto deal;
}
