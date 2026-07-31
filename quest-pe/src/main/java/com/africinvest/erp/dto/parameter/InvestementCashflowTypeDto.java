package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.enumerations.CashflowInstrumentEnum;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO representing a type of investment cashflow, including its properties,
 * categorization, and configuration details.
 */
@Getter
@Setter
public class InvestementCashflowTypeDto {

  /** Whether the cashflow type is active. */
  private boolean active;

  /** Unique code identifying the cashflow type. */
  private String code;

  /** Display label for the cashflow type. */
  private String label;

  /** Detailed description of the cashflow type. */
  private String description;

  /** Unique identifier of the cashflow type. */
  private Long id;

  /** Category of the instrument associated with this cashflow type. */
  private CashflowInstrumentEnum instrumentCategory;

  /** Type of instrument associated with this cashflow type. */
  private InstrumentTypeEnum instrumentType;

  /** Sign of the cashflow (e.g., positive or negative impact). */
  private Long sign;

  /** Type of cashflow (e.g., inflow, outflow). */
  private CashflowTypeEnum type;

  /** Sorting order rank for display or processing purposes. */
  private Integer sortRank;

  /** Whether this cashflow type is the default value. */
  private boolean defaultValue;

  private String investmentValueExpression;

  private String amountInFcyEquivalent;

}
