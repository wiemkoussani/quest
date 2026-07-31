package com.africinvest.utils;

import java.util.ArrayList;
import java.util.List;

public class TemplateExportFinancialHeaderUtils {

  public static List<String> getFinancialClassicHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        add("Company");
        add("Year");
        add("Financial status");
        add("Financial type");
        add("Currency");
        add("Consolidated");
        addAll(getFinancialClassicNumberHeaders());
      }
    };
    return headers;
  }

  public static List<String> getFinancialClassicNumberHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        add("Fixed assets");
        add("Stocks");
        add("Intangibles assets");
        add("Receivables");
        add("Tangibles assets");
        add("Financial assets");
        add("Other non current assets");
        add("Total non current assets");
        add("Other current assets");
        add("Cash Equivalents");
        add("Cash and cash equivalents");
        add("total assets");
        add("Share capital");
        add("Reserves");
        add("Income surplus");
        add("Net income of period");
        add("Total shareholders funds");
        add("Non controlling interests");
        add("Long terms loans");
        add("Provision");
        add("Suppliers");
        add("Other current liabilities");
        add("Over draft and short term loans");
        add("Total liabilities");
        add("Total shareholders funds liabilities");
        add("Revenues");
        add("Cost of good");
        add("Overdraft and short terms loans");
        add("Changes in inventories");
        add("Gross margin");
        add("Salaries");
        add("Other operating expenses");
        add("Ebitda");
        add("Ebitda margin");
        add("Depreciation and amortization cost");
        add("Ebit");
        add("Finance costs");
        add("Finance income");
        add("Ordinary losses");
        add("Ordinary gains");
        add("Profit before taxes");
        add("Taxes");
        add("Profit of the year");
        add("Minority interests");
        add("Profit of the year after interests");
        add("Gross profit margin");
        add("Profit margin");
        add("Return on equity");
        add("Return on assets");
        add("Working capital");
        add("Working capital needs");
        add("Treasury");
        add("Treasury wc");
        add("Treasury cash");
        add("Net equity funds");
        add("Net debt");
        add("Debt to equity ratio");
        add("Net debt ebitda");
      }
    };
    return headers;
  }


  public static List<String> getFinancialDropdownHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        add("Financial status");
        add("Financial type");
        add("Currency");
        add("Consolidated");
      }
    };
    return headers;
  }

  public static List<String> getFinancialRequiredHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        add("Company");
        add("Year");
        add("Financial status");
        add("Financial type");
        add("Currency");
        add("Consolidated");
      }
    };
    return headers;
  }

  public static List<String> getFinancialBankingHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        add("Company");
        add("Year");
        add("Financial status");
        add("Financial type");
        add("Currency");
        add("Consolidated");
        addAll(getFinancialBankingNumberHeaders());
      }
    };
    return headers;
  }

  public static List<String> getFinancialBankingNumberHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        add("Total assets");
        add("Net equity");
        add("Gross loan portfolio");
        add("Par or non performing loans");
        add("Loss loan reserve");
        add("Net loan portfolio");
        add("International loans and lines");
        add("Local institutional deposits");
        add("Individual deposits and savings");
        add("Off balance sheet guarantees");
        add("Profit after taxes");
        add("Gross interest income");
        add("Gross interest expense");
        add("Net interest income");
        add("Net banking income");
        add("Operating expense");
        add("Cost of risk");
        add("Return on assets");
        add("Return on equity");
        add("Deposits loans");
        add("Car");
        add("Par or npl");
        add("Coverage ratio");
        add("Other banking income");
        add("Cost to income ratio");
        add("Cost of risk or net banking income");
        add("Average lending rate");
        add("Average cost of funding");
        add("Average of outstanding loans");
        add("Average of individual deposit and savings accounts");
        add("Average of employees");
        add("Average of branches and outlets");
        add("Total cost of technical assistance");
        add("Grants received through holding");
        add("Technical assistance coverage by grants");
        add("Grants received directly by company");
        add("Grants received through holding");
      }
    };
    return headers;
  }


  public static List<String> getFinancialInsuranceHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        add("Company");
        add("Year");
        add("Financial status");
        add("Financial type");
        add("Currency");
        add("Consolidated");
        addAll(getFinancialInsuranceNumberHeaders());
      }
    };
    return headers;
  }

  public static List<String> getFinancialInsuranceNumberHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        add("gross premiums");
        add("Net premiums");
        add("Claims");
        add("Paid claims");
        add("Increase in provisions for claims");
        add("Distribution fees");
        add("Reinsurance balance");
        add("Net technical margin");
        add("Operating costs");
        add("Net financial revenues");
        add("Operating income");
        add("Net result");
        add("equity");
        add("Share capital");
        add("Reserves");
        add("Placements");
        add("Underwriting liabilities");
        add("roe");
        add("Premiums growth");
        add("Claims to premiums");
        add("Return on placements");
        add("Underwriting liabilities coverage");
        add("Solvency margin");
        add("Ratios distribution fees");
        add("Ratio operating costs");
        add("Combined ratio");
        add("Reinsurance ceded");
        add("Share of reinsurers");
      }
    };
    return headers;
  }


  public static List<String> getFinancialNumberHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        addAll(getFinancialClassicNumberHeaders());
        addAll(getFinancialInsuranceNumberHeaders());
        addAll(getFinancialBankingNumberHeaders());
      }
    };
    return headers;
  }


}
