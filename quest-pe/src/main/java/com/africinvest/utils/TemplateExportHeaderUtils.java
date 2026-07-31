package com.africinvest.utils;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.dto.company.CompanyKeyDateParameterDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import com.africinvest.erp.dto.importExcel.CellTypeEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TemplateExportHeaderUtils {

  private static final CalculationKey sectorsCalculationKey = CalculationKey.SECTORS_MODE;
  private static final CalculationKey headersCalculationKey = CalculationKey.COMPANY_DEAL_HEADERS_MODE;
  @Autowired
  private static IQuestConfigService questConfigService;

  public TemplateExportHeaderUtils(IQuestConfigService questConfigService) {
    TemplateExportHeaderUtils.questConfigService = questConfigService;
  }

  public static List<TemplateHeader> getCompanyHeaders(String client,
      List<CompanyKeyDateParameterDto> companyKeyDateParameters) {
    List<TemplateHeader> headers = new ArrayList<>();
    headers.add(new TemplateHeader("Name", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Short Name", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Category", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Type", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Company Owner 1", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Company Owner 2", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Company Owner 3", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Office in charge", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Parent Group", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Main Contact", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Tags", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Phone", false, CellTypeEnum.NUMBER));
    headers.add(new TemplateHeader("Number of employees", false, CellTypeEnum.NUMBER));
    headers.add(new TemplateHeader("City", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Country", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("State", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Zip code", false, CellTypeEnum.NUMBER));
    headers.add(new TemplateHeader("Address", false, CellTypeEnum.STRING));
    if (questConfigService.isApplicableValue(sectorsCalculationKey, CalculationMode.PRIMARY_SECONDARY_SECTOR)) {
      headers.add(new TemplateHeader("Primary Sector", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Secondary Sector", false, CellTypeEnum.STRING));
    } else if (questConfigService.isApplicableValue(sectorsCalculationKey, CalculationMode.GICS_SECTOR)) {
      headers.add(new TemplateHeader("Sector 1", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Sector 2", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Sector 3", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Internal Sector", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Business Description", false, CellTypeEnum.STRING));
    }
    for (CompanyKeyDateParameterDto companyKeyDate : companyKeyDateParameters) {
      if (companyKeyDate.isYearDate()) {
        headers.add(new TemplateHeader(companyKeyDate.getValue(), false, CellTypeEnum.NUMBER));
      } else {
        headers.add(new TemplateHeader(companyKeyDate.getValue(), false, CellTypeEnum.DATE));
      }
    }
    headers.add(new TemplateHeader("Website", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Legal form", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Currency", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Financials Currency", false, CellTypeEnum.STRING));
    if (questConfigService.isApplicableValue(headersCalculationKey, CalculationMode.IANDP)) {
      headers.add(new TemplateHeader("Business description", false, CellTypeEnum.STRING));
    } else if (questConfigService.isApplicableValue(headersCalculationKey, CalculationMode.REDMED)) {
      headers.add(new TemplateHeader("Business description", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("key Stakeholders", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Indicative Shareholding", false, CellTypeEnum.STRING));
    } else {
      headers.add(new TemplateHeader("Turnover", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Net income", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Total assets", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("As of date", false, CellTypeEnum.NUMBER));
      headers.add(new TemplateHeader("Ebitda", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Equity", false, CellTypeEnum.STRING));
    }
//    headers.add(new TemplateHeader("Confidential", false, CellTypeEnum.STRING));
    return headers;
  }

  public static List<TemplateHeader> getCompanyDealHeaders(String client) {
    List<TemplateHeader> headers = new ArrayList<>();
    if (questConfigService.isApplicableValue(headersCalculationKey, CalculationMode.IANDP)) {
      headers.add(new TemplateHeader("Deal Type", true, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Fund in charge", true, CellTypeEnum.STRING));
    } else {
      headers.add(new TemplateHeader("Investment Type", true, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Investment Entity", true, CellTypeEnum.STRING));
    }
    headers.add(new TemplateHeader("Deal Owner", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Workflow", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Ticket Size (In FCY)", false, CellTypeEnum.NEGNUMBER));
    headers.add(
        new TemplateHeader("Total Transaction Size (In FCY)", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Ticket Size (In LCY)", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Source Name Type", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Source Name", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Source Type", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Deal currency", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Auditors type", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Auditors", false, CellTypeEnum.STRING));
    return headers;
  }


  public static List<TemplateHeader> getFundHeaders() {
    List<TemplateHeader> headers = new ArrayList<>();
    headers.add(new TemplateHeader("Fund Full Name", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Short Name", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Fund Type", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Fund Status", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Currency", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Region 1", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Region 2", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Region 3", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Fund Owner 1", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Fund Owner 2", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Fund Owner 3", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Fund's Juridiction", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Legal Form", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Legal Representative Type", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Legal Representative(s)", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Incorporation Number", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Management Company", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Dropbox Link", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Mgt.Fees investing period", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Cap. on Fund Expenses", false, CellTypeEnum.STRING));
    headers.add(
        new TemplateHeader("Cap. on Organisational Expenses", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Mgt.Fees divesting period", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Cap. on Broken Deal Fees", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Hurdle Rate(%)", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("LP/GP Split (%)", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Carried Interest Arrangement", false, CellTypeEnum.STRING));
    return headers;
  }

  public static List<TemplateHeader> getContactHeaders() {
    List<TemplateHeader> headers = new ArrayList<>();
    headers.add(new TemplateHeader("First name", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Last name", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Introduction Date", false, CellTypeEnum.DATE));
    headers.add(new TemplateHeader("How did we meet", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Job Title", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Main Mail", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Mails", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Main Phone", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Phones", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Address", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("City", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Country", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("State", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Zip code", false, CellTypeEnum.NUMBER));
    headers.add(new TemplateHeader("Pep", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Pep description", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Have Reputation Issues", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Issues description", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Fatca Status", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Fatca description", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Employed by", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Contact owner 1", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Contact owner 2", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Contact owner 3", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Introduced by type", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Introduced by", false, CellTypeEnum.STRING));
    return headers;
  }

  public static List<TemplateHeader> getCashFlowsHeaders(List<CashflowFields> cashFlowFields) {
    List<TemplateHeader> headers = new ArrayList<>();
    headers.add(new TemplateHeader("Fund Name", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Company", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("SubFund", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Committee", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Instrument", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Investment scope", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Transaction Nature", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Date", true, CellTypeEnum.DATE));
    for (CashflowFields cashFlowField : cashFlowFields) {
      if (cashFlowField.getLabel().equals("Currency") || cashFlowField.getLabel().equals("Loan") || cashFlowField.getLabel().equals("Stage")) {
        headers.add(new TemplateHeader(cashFlowField.getLabel(), false, CellTypeEnum.STRING));
      } else if (cashFlowField.getLabel().equalsIgnoreCase("Exchange Rate")) {
        headers.add(new TemplateHeader(cashFlowField.getLabel(), false, CellTypeEnum.NUMBER));
      } else if (cashFlowField.isActive()&& !cashFlowField.isPrincipalField()) {
        if(CashflowFieldTypeEnum.NUMBER.equals(cashFlowField.getFieldType()) )
        {
          headers.add(new TemplateHeader(cashFlowField.getLabel(), false, CellTypeEnum.NEGNUMBER));

        }
        else if(CashflowFieldTypeEnum.MULTICURRENCY.equals(cashFlowField.getFieldType()))
        {
          headers.add(new TemplateHeader(cashFlowField.getLabel()+" (ICY)", false, CellTypeEnum.NEGNUMBER));
          headers.add(new TemplateHeader(cashFlowField.getLabel()+" (CCY)", false, CellTypeEnum.NEGNUMBER));
          headers.add(new TemplateHeader(cashFlowField.getLabel()+" (FCY)", false, CellTypeEnum.NEGNUMBER));


        }
        else if(CashflowFieldTypeEnum.DATE.equals(cashFlowField.getFieldType()) )
        {
          headers.add(new TemplateHeader(cashFlowField.getLabel(), false, CellTypeEnum.DATE));
        }
        else if(!CashflowFieldTypeEnum.FILE.equals(cashFlowField.getFieldType()) )
        {
          headers.add(new TemplateHeader(cashFlowField.getLabel(), false, CellTypeEnum.STRING));
        }
      }
    }
    headers.add(new TemplateHeader("Description", false, CellTypeEnum.STRING));
    return headers;
  }

  public static List<TemplateHeader> getCapitalCallsHeaders() {
    List<TemplateHeader> headers = new ArrayList<>();
    headers.add(new TemplateHeader("Fund Name", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Investor Name", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Type CashFlow", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Date", true, CellTypeEnum.DATE));
    headers.add(new TemplateHeader("Amount", true, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Description", false, CellTypeEnum.STRING));
    return headers;
  }

  public static List<TemplateHeader> getLoansInfoHeaders(ImportTypeEnum importType) {
    List<TemplateHeader> headers = new ArrayList<>();
    headers.add(new TemplateHeader("Loan Name", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Amount", true, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Currency", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Duration (Months)", true, CellTypeEnum.NUMBER));
    headers.add(new TemplateHeader("Periodicity (Months)", true, CellTypeEnum.NUMBER));
    headers.add(new TemplateHeader("Interest Rate %", true, CellTypeEnum.NUMBER));
    headers.add(new TemplateHeader("Type", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Signature Date", true, CellTypeEnum.DATE));
    headers.add(new TemplateHeader("First Pay Date", true, CellTypeEnum.DATE));
    if (ImportTypeEnum.PORTFOLIO_LOAN.equals(importType)) {
      headers.add(new TemplateHeader("Lender", true, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Beneficiary", true, CellTypeEnum.STRING));
    } else if (ImportTypeEnum.INVESTOR_LOAN.equals(importType)) {
      headers.add(new TemplateHeader("Beneficiary", true, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Lender", true, CellTypeEnum.STRING));
    }
    headers.add(new TemplateHeader("Grace Period (Months)", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Dates effect on interest repayment calculation", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Spv", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Comment", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Capitalized Interest", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Convertible Loan", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Generate Cash Flow", false, CellTypeEnum.STRING));
    return headers;
  }

  public static List<TemplateHeader> getLoansSchedulesHeaders() {
    List<TemplateHeader> headers = new ArrayList<>();
    headers.add(new TemplateHeader("Nb", false, CellTypeEnum.NUMBER));
    headers.add(new TemplateHeader("Date of Repayment", true, CellTypeEnum.DATE));
    headers.add(new TemplateHeader("Principal", true, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Interest Rate", true, CellTypeEnum.NUMBER));
    headers.add(new TemplateHeader("Interest Repayment", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Interest Capitalization", false, CellTypeEnum.NEGNUMBER));
    return headers;
  }

  public static List<TemplateHeader> getInvestorHeaders() {
    List<TemplateHeader> headers = new ArrayList<>();
    headers.add(new TemplateHeader("Investor Type", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Investor Name", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Target countries", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Investor category", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Investor Owner 1", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Investor Owner 2", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Investor Owner 3", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Website", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("About", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Establishment Date", false, CellTypeEnum.DATE));
    headers.add(new TemplateHeader("AUM ($M)", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Investor", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Other Fund Exposure", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Placement agent Type", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Placement agent", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Address", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("City", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Country", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("State", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Zip code", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Active PE Investor", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Impact Investor", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Active Debt Investor/Provider", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Africa Investor", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Active VC Investor", false, CellTypeEnum.STRING));
//    headers.add(new TemplateHeader("Confidential", false, CellTypeEnum.STRING));
    return headers;
  }

  //here add DealMainInfo
  public static List<TemplateHeader> getDealInfoHeaders(String client) {
    List<TemplateHeader> headers = new ArrayList<>();
    if (questConfigService.isApplicableValue(headersCalculationKey, CalculationMode.IANDP)) {
      headers.add(new TemplateHeader("Deal Type", true, CellTypeEnum.STRING));
    } else {
      headers.add(new TemplateHeader("Investment Type", true, CellTypeEnum.STRING));
    }
    headers.add(new TemplateHeader("Deal Owner 1", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Deal Owner 2", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Deal Owner 3", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Company", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Workflow", true, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Status", true, CellTypeEnum.STRING));
    return headers;
  }

  public static List<TemplateHeader> getDealOverviewHeaders(String client) {
    List<TemplateHeader> headers = new ArrayList<>();
    if (questConfigService.isApplicableValue(headersCalculationKey, CalculationMode.MCP)) {
      headers.add(new TemplateHeader("Investment Entity", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Investment Entity Co-Investment", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Deal Temperature", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Deal Sub Status", false, CellTypeEnum.STRING));
    } else {
      headers.add(new TemplateHeader("Fund in charge", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Fund in charge Co-Investment", false, CellTypeEnum.STRING));

    }
//    headers.add(new TemplateHeader("Country", false, CellTypeEnum.STRING)); removed because it's related to company country
    return headers;
  }

  public static List<TemplateHeader> getDealMainInfoHeaders(String client) {
    List<TemplateHeader> headers = new ArrayList<>();
    headers.add(new TemplateHeader("Deal Currency", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Ticket Size (In FCY)", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Ticket Size Co-Investment (In FCY)", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Ticket Size (In LCY)", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Ticket Size Co-Investment (In LCY)", false, CellTypeEnum.NEGNUMBER));
    headers.add(
        new TemplateHeader("Total Transaction Size (In FCY)", false, CellTypeEnum.NEGNUMBER));
    headers.add(
        new TemplateHeader("Total Transaction Size Co-Investment (In FCY)", false, CellTypeEnum.NEGNUMBER));
    headers.add(
        new TemplateHeader("Total Transaction Size (In LCY)", false, CellTypeEnum.NEGNUMBER));
    headers.add(
        new TemplateHeader("Total Transaction Size Co-Investment (In LCY)", false, CellTypeEnum.NEGNUMBER));
    if (questConfigService.isApplicableValue(headersCalculationKey, CalculationMode.MCP)) {
      headers.add(new TemplateHeader("Potential follow-on", false, CellTypeEnum.STRING));
    } else if (questConfigService.isApplicableValue(headersCalculationKey, CalculationMode.IANDP)) {
      headers.add(new TemplateHeader("Range", false, CellTypeEnum.STRING));
    }
//    headers.add(new TemplateHeader("Office in charge", false, CellTypeEnum.STRING)); related to company
    return headers;
  }

  public static List<TemplateHeader> getDealKeyFiguresHeaders(List<String> keyFigures) {
    List<TemplateHeader> headers = new ArrayList<>();
    headers.add(new TemplateHeader("As of date", false, CellTypeEnum.DATE));
    headers.add(new TemplateHeader("Revenues", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("ebitda", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Net income", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Net equity", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Net debt", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Total assets", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Salaries", false, CellTypeEnum.NUMBER));
    keyFigures.forEach(val -> headers.add(new TemplateHeader(val, false, CellTypeEnum.NEGNUMBER)));
    return headers;
  }

  public static List<TemplateHeader> getDealCashInOutHeaders(List<String> cashInOut) {
    List<TemplateHeader> headers = new ArrayList<>();
    headers.add(new TemplateHeader("Cash In (in LCY)", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Cash Out (in LCY)", false, CellTypeEnum.NEGNUMBER));
//    headers.add(new TemplateHeader("Anticipated ownership(%)", false, CellTypeEnum.NUMBER));
    cashInOut.forEach(val -> headers.add(new TemplateHeader(val, false, CellTypeEnum.NEGNUMBER)));
    return headers;
  }

  public static List<TemplateHeader> getDealValuationHeaders(String client,
      List<String> valuations) {
    List<TemplateHeader> headers = new ArrayList<>();
    if (questConfigService.isApplicableValue(headersCalculationKey, CalculationMode.MCP)) {
      headers.add(new TemplateHeader("EBITDA", false, CellTypeEnum.NUMBER));
    }
    headers.add(new TemplateHeader("P/E", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("P/B", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Comments", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Pre-money Valuation", false, CellTypeEnum.NEGNUMBER));
    headers.add(new TemplateHeader("Post-money Valuation", false, CellTypeEnum.NEGNUMBER));
    valuations.forEach(val -> headers.add(new TemplateHeader(val, false, CellTypeEnum.NEGNUMBER)));
    return headers;
  }

  public static List<TemplateHeader> getOtherDealInfoHeaders(String client,
      List<String> otherInfo) {
    List<TemplateHeader> headers = new ArrayList<>();
    headers.add(new TemplateHeader("Development Stage", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Source 1 Name Type", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Source 1 Name", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Source 1 Type", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Source 2 Name Type", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Source 2 Name", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Source 2 Type", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Seller", false, CellTypeEnum.STRING));
    headers.add(
        new TemplateHeader("Single or Multi country investment", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Allocation Criteria", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("SPV", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Countries of Operation", false, CellTypeEnum.STRING));
    otherInfo.forEach(val -> headers.add(new TemplateHeader(val, false, CellTypeEnum.NEGNUMBER)));
    return headers;
  }

  public static List<TemplateHeader> getDealMainTermHeaders(String client, List<String> mainTerms) {
    List<TemplateHeader> headers = new ArrayList<>();
//    headers.add(new TemplateHeader("Business description", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Investment thesis", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Impact thesis", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Use of funds", false, CellTypeEnum.STRING));
    headers.add(new TemplateHeader("Identified risks", false, CellTypeEnum.STRING));
    if (questConfigService.isApplicableValue(headersCalculationKey, CalculationMode.MCP)) {
      headers.add(new TemplateHeader("Considered transaction", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("Approved transaction", false, CellTypeEnum.STRING));
      headers.add(new TemplateHeader("KPIs", false, CellTypeEnum.STRING));
    }
    mainTerms.forEach(term -> headers.add(new TemplateHeader(term, false, CellTypeEnum.STRING)));
    return headers;
  }

  public static List<TemplateHeader> getDealFinancialStructureHeaders(
      List<ICApprovalInstrumentTypeDto> icApprovalInstrumentTypes) {
    List<TemplateHeader> headers = new ArrayList<>();
    headers.add(new TemplateHeader("IC Approval", false, CellTypeEnum.STRING));
    for (ICApprovalInstrumentTypeDto instrumentType : icApprovalInstrumentTypes) {
      String type = instrumentType.getValue();
      headers.add(new TemplateHeader(type + "(in Lcy)", false, CellTypeEnum.NEGNUMBER));
      if (instrumentType.isHasFcy()) {
        headers.add(new TemplateHeader(type + "(in Fcy)", false, CellTypeEnum.NEGNUMBER));
      }
      for (ParameterDto subInstrument : instrumentType.getSubInstrumentType()) {
        String subType = instrumentType.getValue() + "/" + subInstrument.getValue();
        headers.add(new TemplateHeader(subType + "(in Lcy)", false, CellTypeEnum.NEGNUMBER));
        if (instrumentType.isHasFcy()) {
          headers.add(new TemplateHeader(subType + "(in Fcy)", false, CellTypeEnum.NEGNUMBER));
        }
      }
    }
    return headers;
  }

  public static List<String> getInvestorRequiredHeadersOld() {
    List<String> headers = new ArrayList<String>() {
      {
        add("Short name");
        add("Institution name");
        add("Investor Owner");
        add("Category");
        add("Country/Region");
      }
    };
    return headers;
  }

  public static List<String> getNoticeInfoHeaders() {
    List<String> headers = new ArrayList<String>() {
      {
        add("Fund");
        add("Issue Date (*)");
        add("Due Date (*)");
        add("Purpose");
      }
    };
    return headers;
  }

  public static List<String> getHeaders(List<TemplateHeader> headers) {
    return headers.stream().map(TemplateHeader::getName).collect(Collectors.toList());
  }

  public static List<String> getRequiredHeaders(List<TemplateHeader> headers) {
    return headers.stream().filter(TemplateHeader::isRequired).map(TemplateHeader::getName)
        .toList();
  }

  public static List<String> getNumericCellsHeaders(List<TemplateHeader> headers) {
    return headers.stream()
        .filter(templateHeader -> templateHeader.getCellType().equals(CellTypeEnum.NUMBER))
        .map(TemplateHeader::getName).toList();
  }

  public static List<String> getNegativeNumericCellsHeaders(List<TemplateHeader> headers) {
    return headers.stream()
        .filter(templateHeader -> templateHeader.getCellType().equals(CellTypeEnum.NEGNUMBER))
        .map(TemplateHeader::getName).toList();
  }

  public static List<String> getDateCellsHeaders(List<TemplateHeader> headers) {
    return headers.stream()
        .filter(templateHeader -> templateHeader.getCellType().equals(CellTypeEnum.DATE))
        .map(TemplateHeader::getName).toList();
  }
}
