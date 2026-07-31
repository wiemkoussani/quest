package com.africinvest.erp.dto.thirdParty;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ExternalCalendarDto {

  private Long id;

  private String name;

  private String apiId;

  private String provider;

  private String specificCalendarName;

  private String description;

  private ThirdPartyConfigurationDto thirdPartyConfiguration;

  private boolean isDefault;
}
