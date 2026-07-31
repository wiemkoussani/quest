package com.africinvest.utils;

import java.util.ArrayList;
import java.util.List;

public class TemplateExportImpactHeaderUtils {

  public static List<String> getImpactClassicHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        add("Company");
        add("Year");
        add("Currency");
        add("Exports");
        add("Imports");
        add("Number of employees received training");
        add("Amount invested in training");
        add("Amount of wages paid");
        add("Average annual salary");
        add("Corporate taxes");
        add("Taxes and other payments government");
        add("Number of direct jobs");
        add("Number of permanent jobs");
        add("Number of part time seasonal jobs");
        add("Number of women employed");
        add("Number of management jobs");
        add("Number women holding managerial positions");
        add("Number of women board company");
        add("Number employees aged GT fifty");
        add("Number employees aged LT thirty");
        add("Number of dismissals");
      }
    };
    return headers;
  }

  public static List<String> getImpactNumberHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        add("Exports");
        add("Imports");
        add("Number of employees received training");
        add("Amount invested in training");
        add("Amount of wages paid");
        add("Average annual salary");
        add("Corporate taxes");
        add("Taxes and other payments government");
        add("Number of direct jobs");
        add("Number of permanent jobs");
        add("Number of part time seasonal jobs");
        add("Number of women employed");
        add("Number of management jobs");
        add("Number women holding managerial positions");
        add("Number of women board company");
        add("Number employees aged GT fifty");
        add("Number employees aged LT thirty");
        add("Number of dismissals");
        add("Consolidated");
        addAll(TemplateExportFinancialHeaderUtils.getFinancialInsuranceNumberHeaders());
        addAll(TemplateExportFinancialHeaderUtils.getFinancialBankingNumberHeaders());
      }
    };
    return headers;
  }

  public static List<String> getImpactDropdownHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        // add("Company");
        add("Currency");
      }
    };
    return headers;
  }

  public static List<String> getImpactBankingHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        add("Company");
        add("Year");
        add("Currency");
        add("Total loan portfolio");
        add("Loans disbursed during year");
        add("Percentage of borrowers with no relationship with a financial institution");
        add("Total housing loan portfolio");
        add("Net loan portfolio");
        add("Total consumer loan portfolio");
        add("Total microentreprises loan portfolio");
        add("Total small entreprises loan portfolio");
        add("Total medium entreprises loan portfolio");
        add("Total corporate loan portfolio");
        add("Total loan portfolio governments");
        add("Total loan portfolio financial insitutions");
        add("Loan portfolio women");
        add("Loan portfolio men");
        add("Loan rural");
        add("Loan urban");
        add("Agricultural activities");
        add("Industry and manufacturing");
        add("Services");
        add("Infrastructure");
        add("Consumption & others");
        add("Number of branches");
        add("Number of branches outside capitalCity");
        add("Percentage of loans disbursed within twelve days");
        add("Number of full time employees");
        add("Number of temporary employees");
        add("Number of full time female employees");
        add("Number of temporary female employees");
        add("Number of jobs created during year");
        add("Number of departures");
        add("Total salaries paid");
        add("Full time wages");
        add("Full time wages female");
        add("Training expense");
        add("Number of employees trained");
        add("Income taxes");
        add("Other taxes paid locally");
        add("List of certifications and endorsements");
        add("List of memberships and partnerships");
        add("Signed audited accounts");
        add("Confirmation letter from auditors");
      }
    };
    return headers;
  }

  public static List<String> getImpactWithApprovalDropdownHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        // add("Company");
        add("Currency");
        add("Signed audited accounts");
        add("Confirmation letter from auditors");
      }
    };
    return headers;
  }

  public static List<String> getImpactInsuranceHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        add("Company");
        add("Year");
        add("Currency");
        add("Total gross premiums");
        add("Percentage of clients with no relationship with insurer");
        add("Gross premiums life individuals");
        add("Gross premiums life corporates");
        add("Gross premiums non life individuals");
        add("Gross premiums non life corporates");
        add("Gross premiums women");
        add("Gross premiums men");
        add("Gross premiums rural");
        add("Gross premiums urban");
        add("Claims paid life individuals");
        add("Claims paid life collective");
        add("Claims paid non life individuals");
        add("Claims paid non life corporates");
        add("Breakdown public");
        add("Breakdown banks");
        add("Breakdown insurance");
        add("Breakdown communication");
        add("Breakdown real estate");
        add("Breakdown other placements");
        add("Number of inhouse branches");
        add("Number of branches of brokers");
        add("Number of branches outside capital city");
        add("Percentage of claims reimbursed");
        add("Number of full time employees");
        add("Number of temporary employees");
        add("Number of temporary female employees");
        add("Number of full time female employees");
        add("Number of jobs created during year");
        add("Number of departures");
        add("Total salaries paid");
        add("Full time wages");
        add("Full time wages for female");
        add("Training expense");
        add("Number of employees trained");
        add("Income taxes");
        add("Other taxes paid locally");
        add("List of certifications and endorsements");
        add("List of memberships and partnerships");
        add("Signed audited accounts");
        add("Confirmation letter from auditors");
      }
    };
    return headers;
  }

}
