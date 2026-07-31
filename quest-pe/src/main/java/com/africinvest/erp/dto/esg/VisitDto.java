package com.africinvest.erp.dto.esg;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.DueDilMonitoringTypeEnum;
import com.africinvest.erp.enumerations.VisitQuestTypeEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VisitDto {

  private Date date;

  private DueDilMonitoringTypeEnum dueDilMon;

  private Long id;

  private VisitQuestTypeEnum visitQues;

  private List<AfricinvestEntityDto> madeBy = new ArrayList<AfricinvestEntityDto>();
}
