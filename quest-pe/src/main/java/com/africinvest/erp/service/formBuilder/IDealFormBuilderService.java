package com.africinvest.erp.service.formBuilder;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.dto.deal.overview.DealCustomOverviewsDtos;
import com.africinvest.erp.dto.deal.overview.DealOverviewsCustomFormDtos;
import com.africinvest.erp.dto.formBuilder.CustomFormDto;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedEntityEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface IDealFormBuilderService {

  List<CustomFormDto> getCustomFormByDealScopes(Long entityId);

  List<CustomFormDto> getDealOverviewCustomForms(Long entityId);

  DealOverviewsCustomFormDtos getDealCustomFormsByRelatedOverviewIds(List<Long> overviewIdsList);

  DealOverviewsCustomFormDtos getUnfilledCustomFieldsByCheckedMandatoryOverviewIdsAndDealId(
      List<Long> overviewsIds, Long dealId);

  DealCustomOverviewsDtos getUnfilledCheckedMandatoryOverviewIds(
      List<Long> overviewsIds, Deal deal);

  DealOverviewsCustomFormDtos getDealCustomForms();

  @Transactional
  Object getMandatoryFieldValueByMandatoryFieldsEnum(Long dealId, MandatoryFieldsEnum mandatoryFieldsEnum);

  void saveRelatedOverviewFields(List<CustomField> fields, SubModuleScopeEnum moduleScope,
      OverviewFieldRelatedEntityEnum relatedEntityEnum);
}
