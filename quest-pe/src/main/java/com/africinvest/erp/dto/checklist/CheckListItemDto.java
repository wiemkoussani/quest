package com.africinvest.erp.dto.checklist;

import com.africinvest.erp.enumerations.CheckListItemResponseEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckListItemDto {

  private String comment;

  private Long id;

  private CheckListItemResponseEnum response;
}
