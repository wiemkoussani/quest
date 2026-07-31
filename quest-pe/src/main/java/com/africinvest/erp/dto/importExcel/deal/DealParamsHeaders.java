package com.africinvest.erp.dto.importExcel.deal;

import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DealParamsHeaders {

  List<String> keyFigures;
  List<String> cashInOut;
  List<String> valuations;
  List<String> otherInfo;
  List<String> mainTerms;
  List<ICApprovalInstrumentTypeDto> icApprovalInstrumentTypes;
}
