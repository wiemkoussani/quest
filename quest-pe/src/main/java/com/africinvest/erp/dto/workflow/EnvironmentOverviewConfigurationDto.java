package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.dto.parameter.EnvironmentFieldsDto;
import com.africinvest.erp.dto.parameter.EnvironmentOverviewFieldsConfigurationEnvironmentFieldsDto;
import com.africinvest.erp.dto.parameter.EnvironmentOverviewFieldsDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class EnvironmentOverviewConfigurationDto {


    private List<EnvironmentOverviewFieldsDto> overviewFieldsConfiguration = new ArrayList<>();
    private List<EnvironmentFieldsDto> environmentFields = new ArrayList<>();
}
