package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IncidentDto {

  private String actionsTaken;

  private String contextualInfos;

  private String cause;

  private Date date;

  private Date time;

  private Long id;

  private String personEnvolved;

  private ParameterDto severity;

  private ParameterDto type;

  private Boolean workRelated;

}
