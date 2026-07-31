package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.DashboardLayoutMapper;
import com.africinvest.erp.converters.mappers.DisplayConfigMapper;
import com.africinvest.erp.domain.parameter.DisplayConfig;
import com.africinvest.erp.dto.parameter.DisplayConfigDto;
import com.africinvest.erp.repository.dashboard.DashboardLayoutRepository;
import com.africinvest.erp.repository.parameter.DisplayConfigRepository;
import com.africinvest.erp.service.Parameter.IDisplayConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DisplayConfigServiceImpl implements IDisplayConfigService {

  final DisplayConfigRepository displayConfigRepository;
  final DashboardLayoutRepository dashboardLayoutRepository;
  private final DashboardLayoutMapper dashboardLayoutMapper;
  private final DisplayConfigMapper displayConfigMapper;

  @Override
  @Transactional
  public DisplayConfigDto saveDisplayConfig(DisplayConfigDto displayConfigDto) {
    Optional<DisplayConfig> displayConfig = displayConfigRepository.findOne();
    if (displayConfig.isEmpty()) {
      return displayConfigMapper.displayConfigToDisplayConfigDto(
          displayConfigRepository.save(
              displayConfigMapper.displayConfigDtoToDisplayConfig(displayConfigDto)));
    } else {
      DisplayConfig updatedDisplayConfig = displayConfig.get();
      updatedDisplayConfig.setReportingType(displayConfigDto.getReportingType());
      if (!displayConfigDto.getReportingType().equals("Dashboard Reporting")) {
        updatedDisplayConfig.setDashboardLayout(null);
      }
      if (Objects.nonNull(displayConfigDto.getDashboardLayout())) {
        updatedDisplayConfig.setDashboardLayout(
            dashboardLayoutMapper.dashboardLayoutDtoToDashboardLayout(
                displayConfigDto.getDashboardLayout()));

      }
      return displayConfigMapper.displayConfigToDisplayConfigDto(updatedDisplayConfig);
    }
  }

  @Override
  public DisplayConfigDto getDisplayConfig() {
    DisplayConfig displayConfig = displayConfigRepository.findOne().orElse(null);
    return displayConfigMapper.displayConfigToDisplayConfigDto(displayConfig);
  }

  @Override
  public DisplayConfigDto updateDisplayConfig(DisplayConfigDto displayConfigDto) {
    DisplayConfig displayConfig = displayConfigRepository.findOne().orElse(null);
    displayConfig.setReportingType(displayConfigDto.getReportingType());
    if (Objects.nonNull(displayConfigDto.getDashboardLayout())) {
      displayConfig.setDashboardLayout(
          dashboardLayoutMapper.dashboardLayoutDtoToDashboardLayout(
              displayConfigDto.getDashboardLayout()));
    }
    return displayConfigMapper.displayConfigToDisplayConfigDto(displayConfig);
  }
}
