package com.africinvest.erp.dto.checklist;

import com.africinvest.erp.enumerations.CheckListTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckListNameDto {

  private Long id;

  private CheckListTypeEnum type;
}
