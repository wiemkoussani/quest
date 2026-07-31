package com.africinvest.erp.service.formBuilder;

import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import java.util.List;

public interface ISubmittedFormService {

  SubmittedFormDto saveSubmittedForm(SubmittedFormDto submittedFormDto);

  SubmittedForm saveSubmittedFormWithoutConversion(SubmittedFormDto submittedFormDto);

  List<SubmittedForm> saveAllSubmittedForms(List<SubmittedFormDto> submittedFormDtos);


  SubmittedForm copySubmittedForm(SubmittedFormDto dto);

  SubmittedForm updateDealFromSubmittedMandatoryFields(
      SubmittedForm dealSubmittedForm,
      SubmittedFormDto dto,
      List<OverviewFields> mandatoryCustomFields
  );

  SubmittedForm updateSubmittedForm(SubmittedForm submittedForm, SubmittedFormDto dto);

  SubmittedFormDto getSubmittedCustomKeyFiguresByDealId(Long dealId);

  SubmittedFormDto getSubmittedCustomValuationAtEntryByDealId(Long dealId);

  SubmittedFormDto getSubmittedCustomDealInfoByDealId(Long dealId);

  SubmittedFormDto getSubmittedCustomDealOverviewByDealId(Long dealId);

  SubmittedFormDto getSubmittedCustomKeyFiguresByValidationTaskId(Long validationTaskId);

  SubmittedFormDto getSubmittedCustomValuationAtEntryByValidationTaskId(
      Long validationTaskId);

  SubmittedFormDto getSubmittedCustomDealInfoByValidationTaskId(Long validationTaskId);

  SubmittedFormDto getSubmittedCustomDealOverviewByValidationTaskId(Long validationTaskId);
}
