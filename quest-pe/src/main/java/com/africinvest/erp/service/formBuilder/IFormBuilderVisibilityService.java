package com.africinvest.erp.service.formBuilder;

import com.africinvest.erp.domain.formBuilder.CustomForm;
import com.africinvest.erp.dto.formBuilder.CustomFormVisibilityMapDto;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;

public interface IFormBuilderVisibilityService {

  CustomFormVisibilityMapDto getCustomFormVisibilityMapDto(CustomForm customForm, Long entityId);

  void applyRuleVisibilityFilter(CustomForm customForm, Long entityId);

  CustomFormVisibilityMapDto getCustomFormVisibilityMapDto(SubModuleScopeEnum scope, Object change);

  CustomFormVisibilityMapDto getCustomFormVisibilityMapDtoByCustomTabView(Long customTabViewId, Object change);
}
