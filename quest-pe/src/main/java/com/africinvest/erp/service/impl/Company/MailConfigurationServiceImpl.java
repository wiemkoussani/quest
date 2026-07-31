package com.africinvest.erp.service.impl.Company;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.MailConfigurationMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.MailConfiguration;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.MailConfigurationDto;
import com.africinvest.erp.repository.crm.MailConfigurationRepository;
import com.africinvest.erp.repository.specification.MailConfigSpecification;
import com.africinvest.erp.service.Crm.IMailConfigurationService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailConfigurationServiceImpl implements IMailConfigurationService {

  private final MailConfigurationRepository mailConfigurationRepository;

  private final MailConfigurationMapper configurationMapper;

  @Override
  public List<MailConfigurationDto> findAll() {
    List<MailConfigurationDto> dtos = new ArrayList<>();
    List<MailConfiguration> mailConfigurations = mailConfigurationRepository.findAll();
    for (MailConfiguration mailConfiguration : mailConfigurations) {
      dtos.add(configurationMapper.mailConfigurationToMailConfigurationDto(mailConfiguration));
    }
    return dtos;
  }

  @Override
  public ResultListWrapper<MailConfigurationDto> findPage(PageRequest pageRequest, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList("name"));
    List<MailConfigurationDto> dtos = new ArrayList<>();

    Specification<MailConfiguration> specification = Specification.where(
        new EntitySpecification<>(this.getImapConfigurationSpecification(), specificationConfig));
    List<MailConfiguration> configurations = mailConfigurationRepository.findAll(specification);

    Long count = (long) configurations.size();
    for (MailConfiguration mailConfiguration : configurations) {
      dtos.add(configurationMapper.mailConfigurationToMailConfigurationDto(mailConfiguration));
    }
    return new ResultListWrapper<>(count, dtos);
  }

  private MailConfigSpecification getImapConfigurationSpecification() {
    return new MailConfigSpecification();
  }

  @Override
  public MailConfigurationDto saveConfig(MailConfigurationDto mailConfigurationDto) {
    MailConfiguration mailConfiguration = configurationMapper.mailConfigurationDtoToMailConfiguration(mailConfigurationDto);
    if (mailConfiguration.isDefaultConfig()) {
      List<MailConfiguration> existingMailConfigurations = mailConfigurationRepository.findAll();
      existingMailConfigurations.forEach(existingMailConfiguration -> {
        existingMailConfiguration.setDefaultConfig(false);
      });
      mailConfigurationRepository.saveAll(existingMailConfigurations);
    }
    MailConfiguration savedMailConfiguration = mailConfigurationRepository.save(mailConfiguration);
    return configurationMapper.mailConfigurationToMailConfigurationDto(savedMailConfiguration);
  }

  @Override
  public MailConfigurationDto getDefaultConfig() {
    MailConfiguration savedMailConfiguration = mailConfigurationRepository.findByDefaultConfigIsTrue();
    return configurationMapper.mailConfigurationToMailConfigurationDto(savedMailConfiguration);
  }

  @Override
  public void deleteConfig(Long id) {
    MailConfiguration mailConfiguration = mailConfigurationRepository.findById(id);
    if (mailConfiguration.isDefaultConfig()) {
      MailConfiguration nextMailConfiguration = mailConfigurationRepository.findNextMailConfiguration(id);
      nextMailConfiguration.setDefaultConfig(true);
      MailConfiguration savedMailConfiguration = mailConfigurationRepository.save(mailConfiguration);
    }
    mailConfigurationRepository.delete(mailConfiguration);
  }
}
