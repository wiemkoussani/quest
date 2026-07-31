package com.africinvest.erp.dto.parameter;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class EnvironmentConfigurationDto {
    private Long environmentId;

    private boolean mandatory;

    private boolean displayed = true;

}
