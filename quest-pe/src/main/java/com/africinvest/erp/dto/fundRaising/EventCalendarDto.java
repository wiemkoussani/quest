package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.enumerations.EventCalendarCategoryEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter

public class EventCalendarDto {

  private Date end;

  private Date start;

  private String title;

  private EventCalendarCategoryEnum type;

}
