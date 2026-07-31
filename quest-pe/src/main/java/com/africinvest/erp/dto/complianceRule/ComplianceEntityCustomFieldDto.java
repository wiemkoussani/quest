package com.africinvest.erp.dto.complianceRule;

import com.africinvest.erp.dto.formBuilder.CustomFieldShortcutDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Deprecated
public class ComplianceEntityCustomFieldDto extends ComplianceEntityFieldDto {

  private CustomFieldShortcutDto customField;

}
