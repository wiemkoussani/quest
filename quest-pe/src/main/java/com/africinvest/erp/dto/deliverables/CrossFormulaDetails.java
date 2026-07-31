package com.africinvest.erp.dto.deliverables;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CrossFormulaDetails {

  private String metric;
  private List<String> periodIdentifiers = new ArrayList<>();
  private String operation;
  private String template;
}
