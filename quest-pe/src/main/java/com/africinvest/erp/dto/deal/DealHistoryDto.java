package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.workflow.StatusGroupDto;
import java.util.Date;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealHistoryDto {

  private StatusGroupDto statusGroup;
  private Map<String, Date> history;
}
