package com.africinvest.erp.dto.task;

import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MissingMandatoryFieldsDto {

  private boolean result;

  private List<Long> icApprovalInstrumentTypes;
  private List<Long> dynamicSubICApprovalMandatoryFields;

  private List<Long> companyKeyDates;

  private List<Long> dealMainTerms;

  private List<MandatoryFieldsEnum> mandatoryFields;

  private boolean mandatoryCustomKeyFiguresFilled;

  private boolean mandatoryCustomValuationFilled;

  private boolean mandatoryCustomDealInfoFilled;

  private boolean mandatoryCustomDealOverviewFilled;


  public MissingMandatoryFieldsDto() {
    this.result = false;
  }
}
