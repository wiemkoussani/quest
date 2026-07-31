package com.africinvest.erp.dto.cashflow;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import com.africinvest.erp.dto.position.PositionFieldsLiteDto;
import com.africinvest.erp.dto.positionFieldsConfig.CashflowPositionFieldsLinkLiteDto;
import com.africinvest.erp.enumerations.AutoDerivationMode;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.CashflowSelectionCriteria;
import com.africinvest.erp.enumerations.DerivedFrom;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a single cashflow field along with its configuration.
 * <p>
 * Includes metadata such as display label, type, options, and
 * associated transaction natures.
 */
@Getter
@Setter
public class CashflowFieldsDto {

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


  /** List of parameter configurations for different transaction natures */
  private List<CashflowParametersConfigurationDto> transactionNatureParameters;

  /** Map of transaction nature code to parameter configuration */
  private Map<String, CashflowParametersConfigurationDto> transactionNatureByParameter;

  private List<CashflowFieldsLiteDto> dependents;

  private List<CashflowPositionFieldsLinkLiteDto> cashflowPositionFieldsLinks = new ArrayList<>();
  private boolean isPrincipalField;



  public CashflowFieldsDto() {
    transactionNatureParameters = new ArrayList<CashflowParametersConfigurationDto>();
    transactionNatureByParameter = new HashMap<String, CashflowParametersConfigurationDto>();
  }
}
