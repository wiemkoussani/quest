package com.africinvest.erp.dto.shared.dynamicTable;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TableColumnDto {
  private Long id;
  private String template;
  private boolean invisible;
}
