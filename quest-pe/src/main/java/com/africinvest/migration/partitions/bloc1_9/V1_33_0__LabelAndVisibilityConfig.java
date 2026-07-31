package com.africinvest.migration.partitions.bloc1_9;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_33_0__LabelAndVisibilityConfig extends BaseJavaMigration {

  private final OverviewFieldsRepository overviewFieldsRepo = SpringUtility.getBean(
      OverviewFieldsRepository.class);
  private final CashflowFieldsRepository cashflowFieldsRepo = SpringUtility.getBean(
      CashflowFieldsRepository.class);

/*
  public boolean canExecuteInTransactionTEST() {
    return false;
  }
*/

  @Override
  //
  public void migrate(Context context) throws Exception {
    addKeysToAllOverviewFields();
    addKeysToAllCashflowFields();
  }

  //set label and visibility keys to all OverviewFields
  private void addKeysToAllOverviewFields() {
    Iterable<OverviewFields> all = overviewFieldsRepo.findAll();
    for (OverviewFields overviewField : all) {
      setOverviewFieldKeys(overviewField);
    }
  }

  private void setOverviewFieldKeys(OverviewFields overviewField) {
    switch (overviewField.getLabel()) {
      case "Company Name" -> {
        overviewField.setLabelKey("DEAL.COMPANY_NAME");
      }
      case "Short Name" -> {
        overviewField.setLabelKey("COMPANY.SHORT_NAME");
      }
      case "Dropbox Link" -> {
        overviewField.setLabelKey("FIELDS.DROPBOX_LINK");
      }
      case "Parent group" -> {
        overviewField.setLabelKey("COMPANY.PARENT_GROUP");
      }
      case "Monitoring category" -> {
        overviewField.setLabelKey("COMPANY.MONITORING_CATEGORY");
        overviewField.setVisibilityKey("dealCompanyDashboard.monitoringCategory");
      }
      case "Address" -> {
        overviewField.setLabelKey("COMPANY.ADDRESS");
      }
      case "Financial/ESG Sector" -> {
        overviewField.setLabelKey("COMPANY.FINANCIAL_SECTOR");
        overviewField.setVisibilityKey("dealCompanyDashboard.finacialEsgSector");
      }
      case "Countries of Operation" -> {
        overviewField.setLabelKey("COMPANY.COUNTRIES_OF_OPERATION");
      }
      case "Company Description" -> {
        overviewField.setLabelKey("COMPANY.COMPANY_DESCRIPTION");
      }
      case "Sector (GICS)" -> {
        overviewField.setLabelKey("COMPANY.SECTOR_GICS");
        overviewField.setVisibilityKey("dealCompanyDashboard.sector");
      }
      case "Female Led" -> {
        overviewField.setLabelKey("COMPANY.FEMALE_LED");
        overviewField.setVisibilityKey("dealCompanyDashboard.femaleLed");
      }
      case "Youth Led" -> {
        overviewField.setLabelKey("COMPANY.YOUTH_LED");
        overviewField.setVisibilityKey("dealCompanyDashboard.youthLed");
      }
      case "SPV" -> {
        overviewField.setVisibilityKey("dealCompanyDashboard.spv");
      }
      case "Business Model Type" -> {
        overviewField.setLabelKey("COMPANY.BUSINESS_MODEL_TYPE");
        overviewField.setVisibilityKey("dealCompanyDashboard.businessModelType");
      }
      case "Group Industry (GICS)" -> {
        overviewField.setLabelKey("DEAL.GROUP_INDUSTRY_GICS");
        overviewField.setVisibilityKey("dealCompanyDashboard.groupIndustry");
      }
      case "Industry (GICS)" -> {
        overviewField.setLabelKey("DEAL.INDUSTRY_GICS");
        overviewField.setVisibilityKey("dealCompanyDashboard.industry");
      }
      case "Sub-Industry (GICS)" -> {
        overviewField.setLabelKey("DEAL.SUB_INDUSTRY_GICS");
        overviewField.setVisibilityKey("dealCompanyDashboard.subIndustry");
      }
      case "Website" -> {
        overviewField.setLabelKey("INVESTORS.WEBSITE");
      }
      case "Operation Type" -> {
        overviewField.setLabelKey("EDIT_DEAL_COMPANY_OVERVIEW.OPERATION_TYPE");
      }
      case "Source Type" -> {
        overviewField.setLabelKey("DEAL.SOURCE_TYPE");
      }
      case "Source Name" -> {
        overviewField.setLabelKey("EDIT_DEAL_COMPANY_OVERVIEW.SOURCE_NAME");
      }
      case "Seller" -> {
        overviewField.setLabelKey("DEAL.SELLER");
      }
      case "Interested LPs" -> {
        overviewField.setLabelKey("DEAL.INTERESTED_LPS");
        overviewField.setVisibilityKey("dealCompanyDashboard.InterestedLPs");
      }
      case "Ekuity Capital Representative" -> {
        overviewField.setLabelKey("DEAL.EKUITY_CAPITAL");
      }
      case "Expected Investment date" -> {
        overviewField.setLabelKey("DEAL.EXPECTED_INVESTEMENT");
      }
      case "Investment Range" -> {
        overviewField.setLabelKey("FUND.INVESTMENT_RANGE");
        overviewField.setVisibilityKey("dealCompanyDashboard.investmentRange");
      }
      case "Associate" -> {
        overviewField.setLabelKey("DEAL.ASSOCIATE");
      }
      case "Analyst" -> {
        overviewField.setLabelKey("DEAL.ANALYST");
      }
      case "Comment" -> {
        overviewField.setLabelKey("DEAL.COMMENT");
      }
      case "Reason for rejection" -> {
        overviewField.setLabelKey("DEAL.REASON_REJECTION");
      }
      case "As of Date" -> {
        overviewField.setLabelKey("COMPANY.AS_OF_DATE");
      }
      case "Pre-money Valuation" -> {
        overviewField.setLabelKey("DEAL.PRE_MONEY_VALUATION");
      }
      case "Post Money Valuation" -> {
        overviewField.setLabelKey("FIELDS.POST_MONEY_VALUATION");
      }
      case "Net Income" -> {
        overviewField.setLabelKey("COMPANY.NET_INCOME");
      }
      case "Net Equity" -> {
        overviewField.setLabelKey("DEAL.NET_EQUITY");
      }
      case "Net Debt" -> {
        overviewField.setLabelKey("COMPANY.NET_DEBT");
      }
      case "Confidential" -> {
        overviewField.setLabelKey("COMPANY.CONFIDENTIAL");
      }
      case "Total Assets" -> {
        overviewField.setLabelKey("COMPANY.TOTAL_ASSETS");
      }
      case "Salaries" -> {
        overviewField.setLabelKey("DEAL.SALARIES");
      }
      case "Number of employees" -> {
        overviewField.setLabelKey("COMPANY.NUMBER_OF_EMPLOYEES");
      }
      case "Turnover" -> {
        overviewField.setLabelKey("COMPANY.TURNOVER");
        overviewField.setVisibilityKey("dealCompanyDashboard.Turnover");
      }
      case "Cash In (in FCY)" -> {
        overviewField.setLabelKey("DEAL_AND_COMPANY.CASH_IN");
      }
      case "Cash Out (in FCY)" -> {
        overviewField.setLabelKey("DEAL.ANTICIPATED_OWNERSHIP");
      }
      case "Sales" -> {
        overviewField.setLabelKey("DEAL.SALES");
        overviewField.setVisibilityKey("dealCompanyDashboard.sales");
      }
      case "Comments" -> {
        overviewField.setLabelKey("DEAL.COMMENTS");
      }
      case "Business Description" -> {
        overviewField.setLabelKey("COMPANY.BUSINESS_DESCRIPTION");
      }
      case "Sought transaction" -> {
        overviewField.setLabelKey("EDIT_DEAL_COMPANY_OVERVIEW.SOUGHT_TRANSACTION");
        overviewField.setVisibilityKey("dealCompanyDashboard.soughtTransaction");
      }
      case "Approved transaction" -> {
        overviewField.setLabelKey("DEAL.APPROVED_TRANSACTION");
        overviewField.setVisibilityKey(
            "dealCompanyDashboard.descriptionApprovedTransaction");
      }
      case "Impact Thesis" -> {
        overviewField.setLabelKey("DEAL.IMPACT_THESIS");
        overviewField.setVisibilityKey("dealCompanyDashboard.impactThesis");
      }
      case "Investment Thesis" -> {
        overviewField.setLabelKey("DEAL.INVESTMENT_THESIS");
      }
      case "Sourcing Context" -> {
        overviewField.setLabelKey("DEAL.SOURCING_CONTEXT");
        overviewField.setVisibilityKey("dealCompanyDashboard.sourcingContext");
      }
      case "Use of funds" -> {
        overviewField.setLabelKey("DEAL.USE_OF_FUNDS");
      }
      case "Identified risks" -> {
        overviewField.setLabelKey("DEAL.IDENTIFIED_RISKS");
      }
      case "Indicative Shareholding" -> {
        overviewField.setLabelKey("COMPANY.INDICATIVE_SHAREHOLDING");
        overviewField.setVisibilityKey("dealCompanyDashboard.shareholdingText");
      }
      case "KPIs" -> {
        overviewField.setVisibilityKey("dealCompanyDashboard.KPIs");
      }
      case "key Stakeholders" -> {
        overviewField.setLabelKey("COMPANY.KEY_STAKEHOLDERS");
        overviewField.setVisibilityKey("dealCompanyDashboard.KeyStakeholders");
      }
      case "Shareholders Agreement" -> {
        overviewField.setLabelKey("DEAL.SHAREHOLDERS_AGREEMENT");
        overviewField.setVisibilityKey("dealCompanyDashboard.shareholdersAgreement");
      }
      case "Loan Agreement" -> {
        overviewField.setLabelKey("DEAL.LOAN_AGREEMENT");
        overviewField.setVisibilityKey("dealCompanyDashboard.loanAgreement");
      }
      case "IC Approval" -> {
        overviewField.setLabelKey("DEAL.IC_APPROVAL");
        overviewField.setVisibilityKey("dealCompanyDashboard.ICApproval");
      }
      case "Equity (in LCY)" -> {
        overviewField.setLabelKey("EDIT_DEAL_COMPANY_OVERVIEW.EQUITY");
      }
      case "Quasi-Equity (in LCY)" -> {
        overviewField.setLabelKey("EDIT_DEAL_COMPANY_OVERVIEW.QUASI_EQUITY");
      }
      case "Total (in LCY)" -> {
        overviewField.setLabelKey("EDIT_DEAL_COMPANY_OVERVIEW.TOTAL");
      }
      case "Equity (in FCY)" -> {
        overviewField.setLabelKey("DEAL.EQUITY_FCY");
      }
      case "Quasi-Equity (in FCY)" -> {
        overviewField.setLabelKey("DEAL.QUASI_EQUITY_FCY");
      }
      case "Total (in FCY)" -> {
        overviewField.setLabelKey("DEAL.TOTAL_FCY");
      }
      case "Currency" -> {
        overviewField.setLabelKey("COMPANY.CURRENCY");
      }
      case "Fund Investment Size (In FCY)" -> {
        overviewField.setLabelKey("EDIT_DEAL_COMPANY_OVERVIEW.FUND_INVESTMENT_SIZE");
      }
      case "Total Transaction Size (In FCY)" -> {
        overviewField.setLabelKey("DEAL_AND_COMPANY.TOTAL_TRANSACTION_SIZE");
      }
      case "Potential Follow-on Invest.(In FCY)" -> {
        overviewField.setLabelKey("DEAL_AND_COMPANY.POTENTIAL_FOLLOW_ON");
        overviewField.setVisibilityKey("dealCompanyDashboard.potentialFollowOn");
      }
      case "Ticket size" -> {
        overviewField.setLabelKey("DEAL_AND_COMPANY.TICKET_SIZE");
      }
      case "Transaction" -> {
        overviewField.setLabelKey("DEAL.TRANSACTION");
      }
      case "Deal Owner" -> {
        overviewField.setLabelKey("EDIT_DEAL_COMPANY_OVERVIEW.DEAL_OWNER");
      }
      case "Office in charge" -> {
        overviewField.setLabelKey("FIELDS.OFFICE_IN_CHARGE");
        overviewField.setVisibilityKey("dealCompanyDashboard.officeInCharge");
      }
      case "Deal Temperature" -> {
        overviewField.setLabelKey("DEAL.DEAL_TEMPERATURE");
      }
      case "Sub Status" -> {
        overviewField.setLabelKey("FIELDS.DEAL_SUB_STATUS");
      }
      case "Country/Region" -> {
        overviewField.setLabelKey("COMPANY.COUNTRY_REGION");
      }
      case "Screening Memo Link" -> {
        overviewField.setLabelKey("DEAL.SCREENING_MEMO_LINK");
      }
      case "Equity" -> {
        overviewField.setLabelKey("COMPANY.EQUITY");
      }
      case "Debt" -> {
        overviewField.setLabelKey("SPV.DEBT");
      }
      case "Year of start activity" -> {
        overviewField.setLabelKey("EDIT_DEAL_COMPANY_OVERVIEW.YEAR_OF_START_ACTIVITY");
      }
      case "Incorporation date" -> {
        overviewField.setLabelKey("FIELDS.INCORPORATION_DATE");
      }
      case "Investment date" -> {
        overviewField.setLabelKey("DEAL.INVESTMENT_DATE");
      }
      case "Year of identification" -> {
        overviewField.setLabelKey("COMPANY.IDENTIFICATION_YEAR");
      }
      case "%Held" -> {
        overviewField.setLabelKey("DEAL.HELD_RATE");
      }
      case "City" -> {
        overviewField.setLabelKey("CONTACTS.CITY");
      }
      case "State" -> {
        overviewField.setLabelKey("CONTACTS.STATE");
      }
      case "Zip Code" -> {
        overviewField.setLabelKey("CONTACTS.ZIP_CODE");
      }
    }
  }


  //set label and visibility keys to all CashflowFields
  private void addKeysToAllCashflowFields() {
    Iterable<CashflowFields> all = cashflowFieldsRepo.findAll();
    for (CashflowFields cashflowField : all) {
      setCashflowFieldKeys(cashflowField);
    }
  }

  private void setCashflowFieldKeys(CashflowFields cashflowField) {
    switch (cashflowField.getLabel()) {
      case "Amount In Fcy" -> {
        cashflowField.setLabelKey("CASHFLOW.AMOUNT_IN_FCY");
      }
      case "Amount In Lcy" -> {
        cashflowField.setLabelKey("CASHFLOW.AMOUNT_IN_LCY");
      }
      case "Exchange Rate" -> {
        cashflowField.setLabelKey("CASHFLOW.EXCHANGE_RATE");
      }
      case "Number Of Shares" -> {
        cashflowField.setLabelKey("CASHFLOW.NUMBER_SHARES");
      }
      case "Price Per Share" -> {
        cashflowField.setLabelKey("CASHFLOW.PRICE_PER_SHARE");
      }
      case "Nominal Value" -> {
        cashflowField.setLabelKey("CASHFLOW.NOMINAL_VALUE_IN_LCY");
      }
      case "Avg Cost Price Per Share" -> {
        cashflowField.setLabelKey("CASHFLOW.AVG_COST_PER_SHARE");
      }
      case "Balance Loan" -> {
        cashflowField.setLabelKey("CASHFLOW_DIALOG.BALANCE_LOAN");
      }
      case "Number of CB" -> {
        cashflowField.setLabelKey("CASHFLOW_DIALOG.NUMBER_OF_CB");
      }
      case "Price Per CB" -> {
        cashflowField.setLabelKey("CASHFLOW_DIALOG.PRICE_PER_CB");
      }
      case "Exit Type" -> {
        cashflowField.setLabelKey("CASHFLOW.EXIT_TYPE");
      }
      case "Pre-money Valuation" -> {
        cashflowField.setLabelKey("CASHFLOW.PRE_MONEY_EVALUATION");
      }
      case "Post-money Valuation" -> {
        cashflowField.setLabelKey("CASHFLOW.POST_MONEY_EVALUATION");
      }
      case "Ebitda multiples" -> {
        cashflowField.setLabelKey("CASHFLOW.EBITDA_MULTIPLE");
      }
      case "Year Of Reference" -> {
        cashflowField.setLabelKey("CASHFLOW.YEAR_OF_REFERENCE");
        cashflowField.setVisibilityKey("fundCashflows.yearOfReference");
      }
      case "Sales Multiple" -> {
        cashflowField.setLabelKey("CASHFLOW.SALES");
        cashflowField.setVisibilityKey("fundCashflows.multipleSales");
      }
      case "Price To Book" -> {
        cashflowField.setLabelKey("CASHFLOW.PRICE_TO_BOOK");
      }
      case "Currency" -> {
        cashflowField.setLabelKey("FEES.CURRENCY");
        cashflowField.setVisibilityKey("fundCashflows.currency");
      }
      case "Loan" -> {
        cashflowField.setLabelKey("CASHFLOW.LOAN");
      }
      case "Realized" -> {
        cashflowField.setLabelKey("CASHFLOW.REALIZED");
        cashflowField.setVisibilityKey("fundCashflows.realized");
      }
    }
  }
}
