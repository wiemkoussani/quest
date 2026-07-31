package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.configuration.FieldConfigurationShortcutDto;

import java.util.List;

public interface IDealOverviewConfigurationService {

  List<FieldConfigurationShortcutDto> getOverviewFieldsConfigurationByDealCurrentStatus(Long dealId,
                                                                                        Integer revisionId);
}
