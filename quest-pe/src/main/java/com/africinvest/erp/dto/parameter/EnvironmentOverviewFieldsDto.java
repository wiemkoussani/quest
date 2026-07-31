package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.dto.workflow.EnvironmentOverviewConfigurationDto;
import com.africinvest.erp.dto.workflow.OverviewFieldsStatusConfigurationDto;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
@AllArgsConstructor
public class EnvironmentOverviewFieldsDto {

    private Long id;

    private String label;

    private String labelKey;

    private String visibilityKey;

    private Date lastModification;

    private Map<String, EnvironmentConfigurationDto> fieldConfigurationByEnv = new HashMap<String, EnvironmentConfigurationDto>();

    private List<EnvironmentConfigurationDto> environmentConfigurationList = new ArrayList<>();

    private OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum;

    private MandatoryFieldsEnum mandatoryFieldsEnum;

    private boolean isCustomField = false;

    private String relatedCustomFieldsetName;

    public  EnvironmentOverviewFieldsDto() {}

    public EnvironmentOverviewFieldsDto(String label) {
        this.label = label;
    }
}
