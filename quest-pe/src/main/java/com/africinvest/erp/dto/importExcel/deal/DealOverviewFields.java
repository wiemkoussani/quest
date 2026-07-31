package com.africinvest.erp.dto.importExcel.deal;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DealOverviewFields {

  List<String> fields;
  List<String> mandatoryFields;
  List<String> displayedFields;
}
