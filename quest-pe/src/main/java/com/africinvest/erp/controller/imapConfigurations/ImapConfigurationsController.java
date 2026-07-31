package com.africinvest.erp.controller.imapConfigurations;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.MailConfigurationDto;
import com.africinvest.erp.service.Crm.IMailConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/imap-config")
public class ImapConfigurationsController {

  private final IMailConfigurationService mailConfigurationService;

  @PostMapping(value = "/configurations")
  public ResponseEntity<ResultListWrapper<MailConfigurationDto>> getAllConfigs(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm
  ) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(mailConfigurationService.findPage(pageRequest, specificationConfig),
        HttpStatus.OK);
  }

  @PostMapping(value = "/save/configuration")
  public ResponseEntity<MailConfigurationDto> saveConfig(@RequestBody MailConfigurationDto mailConfigurationDto) {

    return new ResponseEntity<>(mailConfigurationService.saveConfig(mailConfigurationDto),
        HttpStatus.OK);
  }

  @GetMapping(value = "/default/configuration")
  public ResponseEntity<MailConfigurationDto> getDefaultConfig() {

    return new ResponseEntity<>(mailConfigurationService.getDefaultConfig(),
        HttpStatus.OK);
  }

  @DeleteMapping(value = "/delete/configuration/{id}")
  public ResponseEntity<Void> deleteConfig(@PathVariable Long id) {
    mailConfigurationService.deleteConfig(id);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
