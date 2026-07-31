package com.africinvest.erp.service.IExternalCalendars;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.ExternalEvent.CommonCalendar;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.thirdParty.ExternalCalendarDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;

public interface IExternalCalendarsService {

  public Map<String, String> createPickedGoogleCalendarJsonFile(CommonCalendar commonCalendar, String probider) throws IOException;

  List<ExternalCalendarDto> getExternalCalendarsChoices();

  List<ThirdPartyConfigurationDto> getConfigurationsPerProvider(String provider);

  List<ExternalCalendarDto> getCalendarsPerConfiguration(ThirdPartyConfigurationDto thirdPartyConfigurationDto, String provider);

  ThirdPartyConfigurationDto savePickedCalendar(ThirdPartyConfigurationDto thirdPartyConfigurationDto);

  ResultListWrapper<ThirdPartyConfigurationDto> getThirdPartyConfigurationsPage(String provider, PageRequest pageRequest,
      SpecificationConfig specificationConfig);

  ResultListWrapper<ExternalCalendarDto> getPickedCalendarsPage(String provider, PageRequest pageRequest,
      SpecificationConfig specificationConfig);

  List<ThirdPartyConfigurationDto> getConfigurationsOptionsList();

  Boolean checkCalendarNameExists(String calendarName);

  ExternalCalendarDto updatePickedCalendar(ExternalCalendarDto externalCalendarDto);

  void deletePickedCalendar(Long id);

  void deleteExternalAccount(Long id);

  ThirdPartyConfigurationDto updateExternalAccount(ThirdPartyConfigurationDto thirdPartyConfigurationDto);
}
