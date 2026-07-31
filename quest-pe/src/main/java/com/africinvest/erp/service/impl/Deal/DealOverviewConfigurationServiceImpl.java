package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.configuration.FieldConfigurationShortcutDto;
import com.africinvest.erp.repository.parameter.OverviewFieldsStatusConfigurationRepository;
import com.africinvest.erp.service.Deal.IDealOverviewConfigurationService;
import com.africinvest.erp.service.Deal.IDealService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DealOverviewConfigurationServiceImpl implements IDealOverviewConfigurationService {

  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository;

  private final IDealService dealService;

  @Override
  public List<FieldConfigurationShortcutDto> getOverviewFieldsConfigurationByDealCurrentStatus(
      Long dealId, Integer revisionId) {
    List<FieldConfigurationShortcutDto> result = new ArrayList<>();
    Deal deal = dealService.findDealFromRepository(dealId, revisionId);
    Status currentStatus = deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus();
    List<OverviewFieldsStatusConfiguration> configurations = overviewFieldsStatusConfigurationRepository
        .findByStatus(currentStatus);
    configurations.forEach(config -> result.add(
        new FieldConfigurationShortcutDto(config.getAssociatedField().getLabel(),
            config.isMandatory(), config.isDisplayed(), config.getAssociatedField().getLabelKey(),
            config.getAssociatedField().getVisibilityKey(), config.getAssociatedField().getId())));
    return result;
  }
}
