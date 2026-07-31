package com.africinvest.erp.dto.parameter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EnvironmentOverviewFieldsConfigurationEnvironmentFieldsDto {
    private EnvironmentOverviewFieldsDto environmentOverviewFields;

    private EnvironmentFieldsDto environmentFields;

    private boolean mandatory;

    private boolean displayed = true;
}
