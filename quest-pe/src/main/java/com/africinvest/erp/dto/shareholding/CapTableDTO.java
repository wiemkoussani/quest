package com.africinvest.erp.dto.shareholding;

import java.util.List;
import lombok.Data;

@Data
public class CapTableDTO {

  private Long id;

  private String name;

  private List<ShareholderDto2> shareholders;

  private List<ShareholdingEventDto> shareholdingEvents;
}
