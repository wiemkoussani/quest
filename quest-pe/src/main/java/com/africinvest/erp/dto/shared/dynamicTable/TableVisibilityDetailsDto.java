package com.africinvest.erp.dto.shared.dynamicTable;

import com.africinvest.erp.domain.shared.TableColumn;
import com.africinvest.erp.enumerations.ComponentIdentifierForVisibilityEnum;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TableVisibilityDetailsDto {

  private Long Id;
  private String label;
  private ComponentIdentifierForVisibilityEnum dynamicTableEnum;
  private List<TableColumn> tableColumns;
  private boolean mainConfig = true;

}
