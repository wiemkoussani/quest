package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.DisplayConfigDto;

public interface IDisplayConfigService {

  DisplayConfigDto saveDisplayConfig(DisplayConfigDto displayConfigDto);

  DisplayConfigDto getDisplayConfig();

  DisplayConfigDto updateDisplayConfig(DisplayConfigDto displayConfigDto);
}
