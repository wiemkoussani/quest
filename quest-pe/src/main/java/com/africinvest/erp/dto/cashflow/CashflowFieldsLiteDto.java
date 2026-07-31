package com.africinvest.erp.dto.cashflow;

import com.africinvest.erp.domain.position.PositionFields;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import com.africinvest.erp.dto.position.PositionFieldsLiteDto;
import com.africinvest.erp.enumerations.AutoDerivationMode;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import java.util.List;

import com.africinvest.erp.enumerations.CashflowSelectionCriteria;
import com.africinvest.erp.enumerations.DerivedFrom;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class CashflowFieldsLiteDto {

  private Long id;

  private String label;

  private String labelKey;

  private String visibilityKey;

  private String formula;

  private boolean active = true;

  private Integer sortRank;

  private CashflowFieldTypeEnum fieldType;

  private boolean disabled = false;

  private boolean visible = true;

  private boolean staticField = false;

  private List<CashflowFieldOptionDto> options;

  private List<CashflowFieldsLiteDto> dependents;

  private boolean autoDerived;

  private DerivedFrom derivedFrom;

  private AutoDerivationMode autoDerivationMode;

  private CashflowSelectionCriteria cashflowSelectionCriteria;

  private boolean derivedValueFromTheSameInstrument;

  private PositionFieldsLiteDto autoDerivedSourcePositionField;

  private CashflowFieldsLiteDto autoDerivedSourceField;

  private InvestementCashflowTypeDto autoDerivedTransactionNature;

  private CashflowFieldsLiteDto autoDerivationSelectionField;

  private List<CashflowListFieldConfigurationDto> cashflowListFieldConfigurations;
  private boolean isPrincipalField;



}
