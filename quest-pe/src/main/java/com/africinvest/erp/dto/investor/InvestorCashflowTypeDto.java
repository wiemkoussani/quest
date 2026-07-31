package com.africinvest.erp.dto.investor;

import com.africinvest.erp.enumerations.InvestorCashflowCategoryEnum;
import com.africinvest.erp.enumerations.InvestorCashflowRecallableEnum;
import com.africinvest.erp.enumerations.InvestorCashflowTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorCashflowTypeDto {

  private boolean active;

  private String code;

  private String description;

  private Long id;

  private Long sign;

  private InvestorCashflowTypeEnum type;

  private Integer sortRank;

  private InvestorCashflowCategoryEnum category;

  private boolean recallable;

  private String label;


  private InvestorCashflowRecallableEnum defaultRecallableValue;

  private boolean defaultValue;

}
