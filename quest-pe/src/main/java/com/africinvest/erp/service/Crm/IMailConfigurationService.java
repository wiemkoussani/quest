package com.africinvest.erp.service.Crm;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.MailConfigurationDto;
import java.util.List;
import org.springframework.data.domain.PageRequest;

public interface IMailConfigurationService {

  public List<MailConfigurationDto> findAll();

  public ResultListWrapper<MailConfigurationDto> findPage(PageRequest pageRequest, SpecificationConfig specificationConfig);

  MailConfigurationDto saveConfig(MailConfigurationDto mailConfigurationDto);

  MailConfigurationDto getDefaultConfig();

  void deleteConfig(Long id);
}
