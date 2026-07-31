package com.africinvest.erp.dto.deal.overview;

import com.africinvest.erp.dto.formBuilder.CustomFormDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class DealOverviewsCustomFormDtos {

  CustomFormDto customKeyFiguresForm;
  CustomFormDto customValuationAtEntryForm;
  CustomFormDto customDealInfoForm;
  CustomFormDto customDealOverviewsForm;
  List<CustomFormDto> dynamicCustomForms;

  public DealOverviewsCustomFormDtos() {
    customKeyFiguresForm = new CustomFormDto();
    customValuationAtEntryForm = new CustomFormDto();
    customDealInfoForm = new CustomFormDto();
    customDealOverviewsForm = new CustomFormDto();
    dynamicCustomForms = new ArrayList<>();
  }
}
