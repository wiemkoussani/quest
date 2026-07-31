package com.africinvest.erp.service.impl.ExternalCalendars;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.externalEvent.CommonCalendarMapper;
import com.africinvest.erp.converters.mappers.externalEvent.ThirdPartyExternalEventMapper;
import com.africinvest.erp.domain.ExternalEvent.ExternalEvent;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.thirdParty.ExternalCalendar;
import com.africinvest.erp.domain.thirdParty.ThirdPartyConfiguration;
import com.africinvest.erp.dto.ExternalEvent.CommonCalendar;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.thirdParty.ExternalCalendarDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.specification.ExternalCalendarSpecification;
import com.africinvest.erp.repository.specification.ThirdPartyConfigurationSpecification;
import com.africinvest.erp.repository.thirdParty.ExternalCalendarRepository;
import com.africinvest.erp.repository.thirdParty.ExternalEventRepository;
import com.africinvest.erp.repository.thirdParty.ThirdPartyConfigurationRepository;
import com.africinvest.erp.service.IExternalCalendars.IExternalCalendarsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExternalCalendarsServiceImpl implements IExternalCalendarsService {


  private final ThirdPartyConfigurationRepository thirdPartyConfigurationRepository;
  private final ThirdPartyExternalEventMapper thirdPartyExternalEventMapper;
  @Lazy
  private final ExternalCalendarRepository externalCalendarRepository;
  private final CommonCalendarMapper commonCalendarMapper;
  private final ExternalEventRepository externalEventRepository;
  private final ActivityRepository activityRepository;
  @Value("${credentials.dir.path:#{null}}")
  private String GOOGLE_CREDENTIALS_DIRECTORY_PATH;
  @Value("${google.picked.calendar.filename:#{null}}")
  private String GOOGLE_PICKED_CALENDAR_FILENAME;
  @Value("${microsoft.credentials.directory.path:#{null}}")
  private String MICROSOFT_CREDENTIALS_DIRECTORY_PATH;
  @Value("${microsoft.picked.calendar.filename:#{null}}")
  private String MICROSOFT_PICKED_CALENDAR_FILENAME;

  @Override
  public Map<String, String> createPickedGoogleCalendarJsonFile(CommonCalendar commonCalendar, String provider) throws IOException {
    if (provider != null) {
      commonCalendar.setProvider(provider);
    }
    if (provider.equalsIgnoreCase("GOOGLE")) {
      return createPickedCalendarJsonFile(commonCalendar, GOOGLE_CREDENTIALS_DIRECTORY_PATH, GOOGLE_PICKED_CALENDAR_FILENAME);
    } else if (provider.equalsIgnoreCase("MICROSOFT")) {
      return createPickedCalendarJsonFile(commonCalendar, MICROSOFT_CREDENTIALS_DIRECTORY_PATH, MICROSOFT_PICKED_CALENDAR_FILENAME);
    }
    return Map.of("status", "error");
  }

  private Map<String, String> createPickedCalendarJsonFile(CommonCalendar commonCalendar, String path, String fileName) throws IOException {
    Map<String, String> response = new HashMap<>();
    ObjectMapper objectMapper = new ObjectMapper();
    String json = objectMapper.writeValueAsString(commonCalendar);

    Path directory = Path.of(path);
    if (!Files.exists(directory)) {
      Files.createDirectories(directory);
    }

    File file = new File(path, fileName);
    try (FileWriter writer = new FileWriter(file)) {
      writer.write(json);
    }
    response.put("status", "success");
    return response;
  }


  @Override
  public List<ExternalCalendarDto> getExternalCalendarsChoices() {
    List<ExternalCalendarDto> externalCalendarDtos = thirdPartyExternalEventMapper.externalCalendarListToExternalCalendarDtoList(
        externalCalendarRepository.findAll());
    return externalCalendarDtos;
  }

  @Override
  public List<ThirdPartyConfigurationDto> getConfigurationsPerProvider(String provider) {
    List<ThirdPartyConfiguration> thirdPartyConfigurations = thirdPartyConfigurationRepository.findByProvider(provider);
    return thirdPartyExternalEventMapper.thirdPartyConfigurationListToThirdPartyConfigurationDtoList(thirdPartyConfigurations);
  }

  @Override
  public List<ExternalCalendarDto> getCalendarsPerConfiguration(ThirdPartyConfigurationDto thirdPartyConfigurationDto, String provider) {
    ThirdPartyConfiguration thirdPartyConfiguration = thirdPartyConfigurationRepository.findBy_Id(thirdPartyConfigurationDto.getId());
    return thirdPartyExternalEventMapper.externalCalendarListToExternalCalendarDtoList(thirdPartyConfiguration.getExternalCalendars());
  }

  @Override
  public ThirdPartyConfigurationDto savePickedCalendar(ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    ThirdPartyConfiguration thirdPartyConfiguration = thirdPartyConfigurationRepository.findBy_Id(thirdPartyConfigurationDto.getId());
    List<ExternalCalendar> externalCalendars = thirdPartyExternalEventMapper.externalCalendarDtoListToExternalCalendarList(
        thirdPartyConfigurationDto.getExternalCalendars());

    for (ExternalCalendar externalCalendar : externalCalendars) {
      externalCalendar.setThirdPartyConfiguration(thirdPartyConfiguration);
    }
    thirdPartyConfiguration.setExternalCalendars(externalCalendars);
    return thirdPartyExternalEventMapper.thirdPartyConfigurationToThirdPartyConfigurationDto(
        thirdPartyConfigurationRepository.save(thirdPartyConfiguration));
  }

  @Override
  public ResultListWrapper<ThirdPartyConfigurationDto> getThirdPartyConfigurationsPage(String provider, PageRequest pageRequest,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList("name"));

    Specification<ThirdPartyConfiguration> specification = Specification.where(
        new EntitySpecification<>(this.getThirdPartySpecification(provider), specificationConfig));
    List<ThirdPartyConfiguration> configurations = thirdPartyConfigurationRepository.findAll(specification);

    Long count = (long) configurations.size();
    return new ResultListWrapper<>(count,
        thirdPartyExternalEventMapper.thirdPartyConfigurationListToThirdPartyConfigurationDtoList(configurations));
  }

  private ThirdPartyConfigurationSpecification getThirdPartySpecification(String provider) {
    return new ThirdPartyConfigurationSpecification(provider);
  }

  @Override
  public ResultListWrapper<ExternalCalendarDto> getPickedCalendarsPage(String provider, PageRequest pageRequest,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList("name"));

    Specification<ExternalCalendar> specification = Specification.where(
        new EntitySpecification<>(this.getExternalCalendarSpecification(provider), specificationConfig));
    List<ExternalCalendar> configurations = externalCalendarRepository.findAll(specification);

    Long count = (long) configurations.size();
    List<ExternalCalendarDto> externalCalendarDtos = new ArrayList<>();
    for (ExternalCalendar externalCalendar : configurations) {
      ExternalCalendarDto externalCalendarDto = thirdPartyExternalEventMapper.externalCalendarToExternalCalendarDto(externalCalendar);
      ThirdPartyConfigurationDto thirdPartyConfigurationDto = thirdPartyExternalEventMapper.thirdPartyConfigurationToThirdPartyConfigurationDto(
          externalCalendar.getThirdPartyConfiguration());
      externalCalendarDto.setThirdPartyConfiguration(thirdPartyConfigurationDto);
      externalCalendarDtos.add(externalCalendarDto);
    }

    return new ResultListWrapper<>(count, externalCalendarDtos);
  }

  @Override
  public List<ThirdPartyConfigurationDto> getConfigurationsOptionsList() {
    return thirdPartyExternalEventMapper.thirdPartyConfigurationListToThirdPartyConfigurationDtoList(
        thirdPartyConfigurationRepository.findAll());
  }

  @Override
  public Boolean checkCalendarNameExists(String calendarName) {
    return externalCalendarRepository.existsByName(calendarName);
  }

  @Override
  public ExternalCalendarDto updatePickedCalendar(ExternalCalendarDto externalCalendarDto) {
    ExternalCalendar existingCalendar = externalCalendarRepository.findBy_Id(externalCalendarDto.getId());
    existingCalendar.setName(externalCalendarDto.getName());
    existingCalendar.setDescription(externalCalendarDto.getDescription());
    ExternalCalendarDto calendarDto = thirdPartyExternalEventMapper.externalCalendarToExternalCalendarDto(
        externalCalendarRepository.save(existingCalendar));
    return calendarDto;
  }

  @Override
  public void deletePickedCalendar(Long id) {
    List<ExternalEvent> externalEvents = externalEventRepository.findAllByExternalCalendarId(id);
    updateRelatedExternalEvents(externalEvents);
    externalCalendarRepository.deleteById(id);
  }

  @Override
  @Transactional
  public void deleteExternalAccount(Long id) {
    List<Long> relatedExternalCalendarsIds = externalCalendarRepository.findAllByThirdPartyConfiguration_Id(id);
    List<ExternalEvent> externalEvents = externalEventRepository.findAllByExternalCalendarIdIn(relatedExternalCalendarsIds);
    updateRelatedExternalEvents(externalEvents);
    externalCalendarRepository.deleteAllByIdIn(relatedExternalCalendarsIds);
    thirdPartyConfigurationRepository.deleteById(id);
  }

  @Override
  public ThirdPartyConfigurationDto updateExternalAccount(ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    ThirdPartyConfiguration existingThirdPartyAccount = thirdPartyConfigurationRepository.findBy_Id(thirdPartyConfigurationDto.getId());
    existingThirdPartyAccount.setName(thirdPartyConfigurationDto.getName());
    ThirdPartyConfigurationDto accountDto = thirdPartyExternalEventMapper.thirdPartyConfigurationToThirdPartyConfigurationDto(
        thirdPartyConfigurationRepository.save(existingThirdPartyAccount));
    return accountDto;
  }

  private void updateRelatedExternalEvents(List<ExternalEvent> externalEvents) {
    List<Long> eventIds = externalEvents.stream().map(ExternalEvent::getId).collect(Collectors.toList());
    if (!externalEvents.isEmpty()) {
      List<Activity> relatedActivities = activityRepository.findAllByExternalEvent_IdIn(eventIds);
      relatedActivities.forEach(activity -> {
        activity.setExternalEvent(null);
        activity.setRelatedToExternalCalendar(false);
      });
      activityRepository.saveAll(relatedActivities);
    }
  }

  private ExternalCalendarSpecification getExternalCalendarSpecification(String provider) {
    return new ExternalCalendarSpecification(provider);
  }

}
