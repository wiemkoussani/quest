package com.africinvest.erp.dto.cashflow;

import com.africinvest.erp.dto.esg.EsgPredictionDataDto.EsgCompanyInfo;
import com.africinvest.erp.dto.shareholding.ShareholdingStatsDto;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CashflowModelDTO {

  Map<String, Object> cashflowList;
  EsgCompanyInfo companyInfo;
  Map<String, Object> globalPosition;


}
