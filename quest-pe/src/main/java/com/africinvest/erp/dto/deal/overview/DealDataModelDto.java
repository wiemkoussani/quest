package com.africinvest.erp.dto.deal.overview;

import com.africinvest.erp.dto.company.CompanyModelDTO;
import java.util.Date;

import com.africinvest.erp.dto.parameter.CurrencyModelDTO;
import com.africinvest.erp.enumerations.DealTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * DTO representing the minimal information about a Deal
 * required to generate core financial and company due diligence insights.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DealDataModelDto {

  // -----------------------
  // Deal Identification & Context
  // -----------------------

  /**
   * The name of the deal.
   * Used for identification and reporting in due diligence.
   */
  private String name;

  /**
   * The company associated with the deal.
   * Essential to extract company-specific financial and governance information.
   */
  private CompanyModelDTO company;

  /**
   * The date as of which this deal data is relevant.
   * Helps to evaluate the financials and company status at a specific point in time.
   */
  private Date asOfDate;

  /**
   * Type of investment (e.g., Equity, Quasi-Equity, Debt).
   * Provides context for financial assessment and exposure analysis.
   */
  private DealTypeEnum investmentType;

  /**
   * Currency used in the deal.
   * Required to standardize financials and perform cross-currency comparisons.
   */
  private CurrencyModelDTO currency;

  // -----------------------
  // Financials for Q-of-E (quality of earnings) and exposure
  // -----------------------

  /**
   * Pre-money valuation of the company before this investment.
   * Used to assess company value, pricing, and financial exposure.
   */
  private Double premoneyEval;

  /**
   * Post-money valuation after this investment.
   * Essential to calculate ownership dilution and assess returns.
   */
  private Double postmoneyEval;

  /**
   * Total ticket size for the deal.
   * Used to quantify the scale of the investment.
   */
  private Double ticketSize;

  /**
   * The amount of capital invested by the PE firm in this deal.
   * Directly used to evaluate financial exposure and investment sizing.
   */
  private Double cashInAmount;

  /**
   * The expected return or distribution from this investment.
   * Helps assess potential gains and exit strategies.
   */
  private Double cashOutAmount;

  /**
   * Equity invested in local currency (LCY).
   * Used for calculating the equity portion of the deal and company ownership.
   */
  private Double eqLcy;

  /**
   * Equity invested in foreign currency (FCY).
   * Important when analyzing cross-currency investments.
   */
  private Double eqFcy;

  /**
   * Sales of the company at the time of the deal.
   * Core input for financial due diligence and quality of earnings analysis.
   */
  private Double sales;

  // -----------------------
  // Dates for financial analysis
  // -----------------------

  /**
   * The date of investment.
   * Required to calculate investment duration, IRR, and timeline-based financial metrics.
   */
  private Date investmentDate;

  /**
   * The expected exit or realization date of the investment.
   * Needed to estimate investment duration and internal rate of return (IRR).
   */
  private Date exitValoDate;

}
