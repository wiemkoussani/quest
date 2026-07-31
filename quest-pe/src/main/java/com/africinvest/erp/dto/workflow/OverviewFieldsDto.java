package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedEntityEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.enumerations.OverviewFieldTypeEnum;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OverviewFieldsDto {

  private Long id;

  private String label;

  private List<OverviewFieldsStatusConfigurationDto> overviewStatusConfigurationList = new ArrayList<OverviewFieldsStatusConfigurationDto>();

  private Map<String, OverviewFieldsStatusConfigurationDto> fieldConfigurationByStatus = new HashMap<String, OverviewFieldsStatusConfigurationDto>();

  private OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum;

  private OverviewFieldRelatedEntityEnum relatedEntityEnum;

  private MandatoryFieldsEnum mandatoryFieldsEnum;

  private String labelKey;

  private String visibilityKey;

  private OverviewFieldTypeEnum overviewFieldType;

  private boolean isCustomField = false;

  private String relatedCustomFieldsetName;
}
