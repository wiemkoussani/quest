package com.africinvest.erp.dto.thirdParty;

import com.africinvest.erp.dto.ExternalEvent.CommonCalendar;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ThirdPartyConfigurationDto {

  private Long id;

  private String name;

  private String relatedOwnerEmail;

  private String configuration;

  private Date creationDate;

  private String provider;

  private List<ExternalCalendarDto> externalCalendars;

  private CommonCalendar primaryCalendar;

  private boolean isDefault;
}
