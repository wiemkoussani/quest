import { TableAndInfoMapping } from '../models/tableAndInfoMapping';
import { DatePipe, registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { ImportInfoEnum } from '../models/importInfoEnum';
import { ModuleScopeEnum, SubModuleScopeEnum } from 'models-lib';

export class ImportUtil {
  dateFormat = 'dd-MM-yyy';

  constructor() {
    registerLocaleData(localeFr, 'fr-FR');
  }

  getImportInfo(type: string, info: ImportInfoEnum): string {
    switch (type) {
      case 'CONTACT': {
        switch (info) {
          case 'WIZARD_WINDOW_NAME': {
            return 'Contact import';
          }
          case 'TEMPLATE_NAME': {
            return 'Contact Template';
          }
          case 'FIRST_FIELD_ACCESSOR': {
            return 'firstName';
          }
          case 'IMPORT_URI': {
            return 'contacts';
          }
          case 'IMPORT_NAME': {
            return 'contacts';
          }
          default: {
            break;
          }
        }
      }
      case 'FUND': {
        switch (info) {
          case 'WIZARD_WINDOW_NAME': {
            return 'Fund import';
          }
          case 'TEMPLATE_NAME': {
            return 'Fund Template';
          }
          case 'FIRST_FIELD_ACCESSOR': {
            return 'name';
          }
          case 'IMPORT_URI': {
            return 'funds';
          }
          case 'IMPORT_NAME': {
            return 'funds';
          }
          default: {
            break;
          }
        }
      }
      case 'COMPANY': {
        switch (info) {
          case 'WIZARD_WINDOW_NAME': {
            return 'Company import';
          }
          case 'TEMPLATE_NAME': {
            return 'Company Template';
          }
          case 'FIRST_FIELD_ACCESSOR': {
            return 'company.name';
          }
          case 'IMPORT_URI': {
            return 'companies';
          }
          case 'IMPORT_NAME': {
            return 'companies';
          }
          default: {
            break;
          }
        }
      }
      case 'FUNDCASHFLOW': {
        switch (info) {
          case 'WIZARD_WINDOW_NAME': {
            return 'Fund CashFlow import';
          }
          case 'TEMPLATE_NAME': {
            return 'FundCashFlows Template';
          }
          case 'FIRST_FIELD_ACCESSOR': {
            return 'fund.shortName';
          }
          case 'IMPORT_URI': {
            return 'fund-cashflows';
          }
          case 'IMPORT_NAME': {
            return 'fundCashFlows';
          }
          default: {
            break;
          }
        }
      }
      case 'VALUATION': {
        switch (info) {
          case 'WIZARD_WINDOW_NAME': {
            return 'Fund Valuation import';
          }
          case 'TEMPLATE_NAME': {
            return 'Valuation Template';
          }
          case 'FIRST_FIELD_ACCESSOR': {
            return 'fund.shortName';
          }
          case 'IMPORT_URI': {
            return 'valuations';
          }
          case 'IMPORT_NAME': {
            return 'valuations';
          }
          default: {
            break;
          }
        }
      }
      case 'CAPITALCALL': {
        switch (info) {
          case 'WIZARD_WINDOW_NAME': {
            return 'Capital Calls and Distribution import';
          }
          case 'TEMPLATE_NAME': {
            return 'CapitalCallAndDist Template';
          }
          case 'FIRST_FIELD_ACCESSOR': {
            return 'fund.shortName';
          }
          case 'IMPORT_URI': {
            return 'capital-calls-and-dists';
          }
          case 'IMPORT_NAME': {
            return 'Capital Calls and Distributions';
          }
          default: {
            break;
          }
        }
      }
      case 'PORTFOLIO_LOAN':
      case 'INVESTOR_LOAN': {
        switch (info) {
          case 'WIZARD_WINDOW_NAME': {
            return 'Loans import';
          }
          case 'TEMPLATE_NAME': {
            return 'Loan Template';
          }
          case 'FIRST_FIELD_ACCESSOR': {
            return 'loan.name';
          }
          case 'IMPORT_URI': {
            return 'loans';
          }
          case 'IMPORT_NAME': {
            return 'Loans';
          }
          default: {
            break;
          }
        }
      }

      case 'INVESTOR': {
        switch (info) {
          case 'WIZARD_WINDOW_NAME': {
            return 'Investors import';
          }
          case 'TEMPLATE_NAME': {
            return 'Investors Template';
          }
          case 'FIRST_FIELD_ACCESSOR': {
            return 'shortName';
          }
          case 'IMPORT_URI': {
            return 'investors';
          }
          case 'IMPORT_NAME': {
            return 'Investors';
          }
          default: {
            break;
          }
        }
      }
      case 'DEAL': {
        switch (info) {
          case 'WIZARD_WINDOW_NAME': {
            return 'Deals import';
          }
          case 'TEMPLATE_NAME': {
            return 'Deals Template';
          }
          case 'FIRST_FIELD_ACCESSOR': {
            return 'companySummary.shortName';
          }
          case 'IMPORT_URI': {
            return 'deals';
          }
          case 'IMPORT_NAME': {
            return 'Deals';
          }
          default: {
            break;
          }
        }
      }
      case 'NOTICE': {
        switch (info) {
          case 'WIZARD_WINDOW_NAME': {
            return 'Notices import';
          }
          case 'TEMPLATE_NAME': {
            return 'Notice Template';
          }
          case 'FIRST_FIELD_ACCESSOR': {
            return 'subject';
          }
          case 'IMPORT_URI': {
            return 'notices';
          }
          case 'IMPORT_NAME': {
            return 'Notices';
          }
          default: {
            break;
          }
        }
      }
      case 'SHAREHOLDING': {
        switch (info) {
          case 'WIZARD_WINDOW_NAME': {
            return 'Shareholders import';
          }
          case 'TEMPLATE_NAME': {
            return 'Shareholder Template';
          }
          case 'FIRST_FIELD_ACCESSOR': {
            return 'capTable.name';
          }
          case 'IMPORT_URI': {
            return 'shareholders';
          }
          case 'IMPORT_NAME': {
            return 'Shareholders';
          }
          default: {
            break;
          }
        }
      }
      default: {
        return '';
      }
    }
  }

  getTableAndInfoMapping(type: string): TableAndInfoMapping {
    let tableColumnsMapping = [];
    let infoMapping = [];
    switch (type) {
      case 'CONTACT': {
        tableColumnsMapping = [
          { columnName: 'First Name', fieldAccessor: 'firstName' },
          { columnName: 'Last Name', fieldAccessor: 'lastName' },
          { columnName: 'Main Email', fieldAccessor: 'mainMail' },
          { columnName: 'Main Phone', fieldAccessor: 'mainPhone' },
          { columnName: 'Job Title', fieldAccessor: 'jobTitle.value' },
        ];
        infoMapping = [
          { fieldName: 'First Name', fieldAccessor: 'firstName' },
          { fieldName: 'Last Name', fieldAccessor: 'lastName' },
          { fieldName: 'Introduced Date', fieldAccessor: 'introducedDate' },
          { fieldName: 'How did we meet', fieldAccessor: 'howDoWeMeet' },
          { fieldName: 'Job Title', fieldAccessor: 'jobTitle.value' },
          { fieldName: 'Address', fieldAccessor: 'address' },
          { fieldName: 'Mails', fieldAccessor: 'emails' },
          { fieldName: 'Main Mail', fieldAccessor: 'mainMail' },
          { fieldName: 'Phones', fieldAccessor: 'telephones' },
          { fieldName: 'Main Phone', fieldAccessor: 'mainPhone' },
          { fieldName: 'Pep', fieldAccessor: 'kyc.pep' },
          { fieldName: 'Pep description', fieldAccessor: 'kyc.pepDescription' },
          { fieldName: 'Have Reputation Issues', fieldAccessor: 'kyc.haveReputationIssues' },
          { fieldName: 'Issues description', fieldAccessor: 'kyc.issuesDescription' },
          { fieldName: 'Fatca Status', fieldAccessor: 'kyc.fatcaStatusType' },
          { fieldName: 'Fatca description', fieldAccessor: 'kyc.fatcaDescription' },
          { fieldName: 'Employed by', fieldAccessor: 'employedBy.name' },
          { fieldName: 'Contact owner(s)', fieldAccessor: 'contactOwner' },
          { fieldName: 'Introduced by', fieldAccessor: 'introducers' },
          { fieldName: 'Address', fieldAccessor: 'addresses' },
          { fieldName: 'Country', fieldAccessor: 'addresses' },
        ];

        return new TableAndInfoMapping(tableColumnsMapping, infoMapping);
      }
      case 'FUND': {
        tableColumnsMapping = [
          { columnName: 'Fund Full Name', fieldAccessor: 'name' },
          { columnName: 'Short Name', fieldAccessor: 'shortName' },
          { columnName: 'Fund Type', fieldAccessor: 'fundType.value' },
          { columnName: 'Fund Status', fieldAccessor: 'fundStatusParameter.value' },
          { columnName: 'Currency', fieldAccessor: 'currency.name' },
          { columnName: 'Fund Owner(s)', fieldAccessor: 'fundOwners' },
          { columnName: 'Fund Jurisdiction', fieldAccessor: 'juridiction' },
        ];
        infoMapping = [
          { fieldName: 'Fund Full Name', fieldAccessor: 'name' },
          { fieldName: 'Short Name', fieldAccessor: 'shortName' },
          { fieldName: 'Fund Type', fieldAccessor: 'fundType.value' },
          { fieldName: 'Fund Status', fieldAccessor: 'fundStatusParameter.value' },
          { fieldName: 'Currency', fieldAccessor: 'currency.name' },
          { fieldName: 'Region(s)', fieldAccessor: 'fundRegion' },
          { fieldName: 'Fund Owner(s)', fieldAccessor: 'fundOwners' },
          { fieldName: 'Fund Jurisdiction', fieldAccessor: 'juridiction' },
          { fieldName: 'Legal Form', fieldAccessor: 'legalForm.value' },
          {
            fieldName: 'Legal Representative',
            fieldAccessor: 'legalRepresentative',
          },
          {
            fieldName: 'Incorporation Number',
            fieldAccessor: 'incorporationNumber',
          },
          {
            fieldName: 'Management Company',
            fieldAccessor: 'managementCompany',
          },
          { fieldName: 'Dropbox Link', fieldAccessor: 'linkToDocument' },
          {
            fieldName: 'Mgt.Fees investing period',
            fieldAccessor: 'mgtFeesCommitmentPeriod',
          },
          {
            fieldName: 'Cap. on Fund Expenses',
            fieldAccessor: 'capOnFundExpenses',
          },
          {
            fieldName: 'Cap. on Organisational Expenses',
            fieldAccessor: 'capOnOrganisationalExpenses',
          },
          {
            fieldName: 'Mgt.Fees divesting period',
            fieldAccessor: 'mgtFeesPostCommitmentPeriod',
          },
          {
            fieldName: 'Cap. on Broken Deal Fees',
            fieldAccessor: 'capOnBrokenDealFees',
          },
          { fieldName: 'Hurdle Rate(%)', fieldAccessor: 'hurdleRate' },
          { fieldName: 'LP/GP Split (%)', fieldAccessor: 'lpLgSplitPercent' },
          {
            fieldName: 'Carried Interest Arrangement',
            fieldAccessor: 'carriedInterestArrangement',
          },
        ];
        return new TableAndInfoMapping(tableColumnsMapping, infoMapping);
      }
      case 'COMPANY': {
        tableColumnsMapping = [
          { columnName: 'Company', fieldAccessor: 'company.name' },
          { columnName: 'Category', fieldAccessor: 'company.category' },
          {
            columnName: 'Company Owner(s)',
            fieldAccessor: 'company.companyOwners',
          },
          {
            columnName: 'Region',
            fieldAccessor: 'company.fullAddress.country.name',
          },
          { columnName: 'Ccy', fieldAccessor: 'company.currency.name' },
          { columnName: 'Office', fieldAccessor: 'company.office.officeName' },
        ];
        infoMapping = [
          { fieldName: 'Full Name', fieldAccessor: 'company.name' },
          { fieldName: 'Name', fieldAccessor: 'company.shortName' },
          { fieldName: 'Category', fieldAccessor: 'company.category' },
          {
            fieldName: 'Company Owner(s)',
            fieldAccessor: 'company.companyOwners',
          },
          {
            fieldName: 'Parent Group',
            fieldAccessor: 'company.parentGroup.name',
          },
          {
            fieldName: 'Type of Financial Stat',
            fieldAccessor: 'company.financialESGSector.value',
          },
          { fieldName: 'Sector(s)', fieldAccessor: 'company.sectors' },
          {
            fieldName: 'Internal Sector',
            fieldAccessor: 'company.africinvestSector.value',
          },
          {
            fieldName: 'Business Description',
            fieldAccessor: 'company.businessDescription',
          },
          {
            fieldName: 'Office in charge',
            fieldAccessor: 'company.office.officeName',
          },
          {
            fieldName: 'Country',
            fieldAccessor: 'company.fullAddress.country.name',
          },
          {
            fieldName: 'Address',
            fieldAccessor: 'company.fullAddress.address',
          },
          // {fieldName: "Year of start activity", fieldAccessor: "company.companyKeys"},
          // {fieldName: "Incorporation date", fieldAccessor: "company.companyKeys"},
          // {fieldName: "Investment date", fieldAccessor: "company.companyKeys"},
          // {fieldName: "Year of identification", fieldAccessor: "company.companyKeys"},
          { fieldName: 'Website', fieldAccessor: 'company.website' },
          { fieldName: 'Legal form', fieldAccessor: 'company.legalForm.value' },
          // {fieldName: "Auditors", fieldAccessor: "company.auditors"}, //null
          {
            fieldName: 'E&S category',
            fieldAccessor: 'company.eAndgCategory.value',
          },
          {
            fieldName: 'Monitoring Category',
            fieldAccessor: 'company.monitoringCategory.value',
          },
          { fieldName: 'Currency', fieldAccessor: 'company.currency.name' },
          { fieldName: 'Financials Currency', fieldAccessor: 'company.financialsCurrency.name' },
          { fieldName: 'Turnover', fieldAccessor: 'company.turnover' },
          { fieldName: 'Net income', fieldAccessor: 'company.netIncome' },
          { fieldName: 'Total assets', fieldAccessor: 'company.totalAssets' },
          { fieldName: 'As of date', fieldAccessor: 'company.asOfYear' },
          { fieldName: 'Ebitda', fieldAccessor: 'company.ebitda' },
          { fieldName: 'Equity', fieldAccessor: 'company.equity' },
          // {fieldName: "Confidential", fieldAccessor: "confidential"}, //notFound
          //Deal Fields
          {
            fieldName: 'Deal Type',
            fieldAccessor: 'deal.investmentType.value',
          },
          {
            fieldName: 'Fund in charge',
            fieldAccessor: 'deal.investments.firstInvestment.investmentEntity.name',
          },
          { fieldName: 'Deal Owner(s)', fieldAccessor: 'deal.dealOwners' },
          {
            fieldName: 'Ticket Size (In FCY)',
            fieldAccessor: 'deal.investments.firstInvestment.investmentSize',
          },
          {
            fieldName: 'Total Transaction Size',
            fieldAccessor: 'deal.investments.firstInvestment.initialTicket',
          },
          {
            fieldName: 'Ticket Size (In LCY)',
            fieldAccessor: 'deal.investments.firstInvestment.investmentSizeLcy',
          },
          { fieldName: 'Source Type', fieldAccessor: 'deal.dealSources' },
          { fieldName: 'Source Name', fieldAccessor: 'deal.dealSources' },
          { fieldName: 'Deal currency', fieldAccessor: 'deal.currency.name' },
          { fieldName: 'Workflow', fieldAccessor: 'workflow.name' },
        ];
        return new TableAndInfoMapping(tableColumnsMapping, infoMapping);
      }
      case 'FUNDCASHFLOW':
      case 'VALUATION': {
        tableColumnsMapping = [
          { columnName: 'Fund', fieldAccessor: 'fund.shortName' },
          { columnName: 'Company', fieldAccessor: 'company.name' },
          {
            columnName: 'Transaction Nature',
            fieldAccessor: 'transactionNature.code',
          },
          { columnName: 'Date', fieldAccessor: 'date' },
          { columnName: 'Stage', fieldAccessor: 'cashflowStage.value' },
          { columnName: 'Description', fieldAccessor: 'desciption' },
        ];
        infoMapping = [
          { fieldName: 'Fund Name', fieldAccessor: 'fund.shortName' },
          { fieldName: 'Company', fieldAccessor: 'company.name' },
          { fieldName: 'SubFund', fieldAccessor: 'subFund.releaseYear' },
          { fieldName: 'Committee', fieldAccessor: 'committeeMeeting.committeeType.value' },
          { fieldName: 'Instrument', fieldAccessor: 'instrument.name' },
          { fieldName: 'Investment scope', fieldAccessor: 'investmentScope' },
          {
            fieldName: 'Transaction Nature',
            fieldAccessor: 'transactionNature.code',
          },
          { fieldName: 'Date', fieldAccessor: 'date' },
          { fieldName: 'Description', fieldAccessor: 'desciption' },
        ];
        return new TableAndInfoMapping(tableColumnsMapping, infoMapping);
      }
      case 'CAPITALCALL': {
        tableColumnsMapping = [
          { columnName: 'Fund Name', fieldAccessor: 'fund.shortName' },
          { columnName: 'Investor Name', fieldAccessor: 'investor.name' },
          { columnName: 'Type CashFlow', fieldAccessor: 'typeCashflow.code' },
          { columnName: 'Amount', fieldAccessor: 'amount' },
          { columnName: 'Date', fieldAccessor: 'date' },
          { columnName: 'Description', fieldAccessor: 'description' },
        ];
        infoMapping = [
          { fieldName: 'Fund Name', fieldAccessor: 'fund.shortName' },
          { fieldName: 'Investor Name', fieldAccessor: 'investor.name' },
          { fieldName: 'Type CashFlow', fieldAccessor: 'typeCashflow.code' },
          { fieldName: 'Amount', fieldAccessor: 'amount' },
          { fieldName: 'Date', fieldAccessor: 'date' },
          { fieldName: 'Description', fieldAccessor: 'description' },
        ];
        return new TableAndInfoMapping(tableColumnsMapping, infoMapping);
      }
      case 'PORTFOLIO_LOAN':
      case 'INVESTOR_LOAN': {
        tableColumnsMapping = [
          { columnName: 'Loan Name', fieldAccessor: 'loan.name' },
          { columnName: 'Benificiary', fieldAccessor: 'loan.beneficiary.name' },
          { columnName: 'Amount', fieldAccessor: 'loan.amount' },
          { columnName: 'Interest Rate', fieldAccessor: 'loan.ratePercentage' },
          { columnName: 'Type', fieldAccessor: 'loan.type' },
          { columnName: 'Duration (Months)', fieldAccessor: 'loan.duration' },
          {
            columnName: 'Periodicity (Months)',
            fieldAccessor: 'loan.periodicity',
          },
        ];
        infoMapping = [
          { fieldName: 'Loan Name', fieldAccessor: 'loan.name' },
          { fieldName: 'Amount', fieldAccessor: 'loan.amount' },
          { fieldName: 'Currency', fieldAccessor: 'loan.currency.name' },
          { fieldName: 'Interest Rate', fieldAccessor: 'loan.ratePercentage' },
          { fieldName: 'Signature Date', fieldAccessor: 'loan.signatureDate' },
          { fieldName: 'First Pay Date', fieldAccessor: 'loan.firstPayDate' },
          { fieldName: 'Type', fieldAccessor: 'loan.type' },
          { fieldName: 'Duration (Months)', fieldAccessor: 'loan.duration' },
          {
            fieldName: 'Periodicity (Months)',
            fieldAccessor: 'loan.periodicity',
          },
          { fieldName: 'Benificiary', fieldAccessor: 'loan.beneficiary.name' },
          { fieldName: 'Fund', fieldAccessor: 'loan.fund.name' },
          { fieldName: 'SPV', fieldAccessor: 'loan.spv.name' },
          {
            fieldName: 'Capitalized Interest',
            fieldAccessor: 'loan.capitalizedInterest',
          },
          { fieldName: 'Convertible', fieldAccessor: 'loan.convertible' },
          {
            fieldName: 'Generate Cashflow',
            fieldAccessor: 'loan.generateCashflow',
          },
          { fieldName: 'Comment', fieldAccessor: 'loan.comment' },
        ];
        return new TableAndInfoMapping(tableColumnsMapping, infoMapping);
      }
      case 'INVESTOR': {
        tableColumnsMapping = [
          { columnName: 'Investor Name', fieldAccessor: 'investorEntity.name' },
          { columnName: 'Category', fieldAccessor: 'investorCategory.value' },
          { columnName: 'Status', fieldAccessor: 'status' },
          { columnName: 'Address', fieldAccessor: 'fullAddress.address' },
          { columnName: 'About', fieldAccessor: 'about' },
          { columnName: 'Country', fieldAccessor: 'fullAddress.country.name' },
        ];
        infoMapping = [
          { fieldName: 'Investor Name', fieldAccessor: 'investorEntity.name' },
          {
            fieldName: 'Investor category',
            fieldAccessor: 'investorCategory.value',
          },
          { fieldName: 'Investor Owner(s)', fieldAccessor: 'investorOwners' },
          { fieldName: 'Website', fieldAccessor: 'website' },
          { fieldName: 'About', fieldAccessor: 'about' },
          {
            fieldName: 'Establishment Date',
            fieldAccessor: 'establishmentDate',
          },
          { fieldName: 'AUM ($M)', fieldAccessor: 'aum' },
          {
            fieldName: 'Other Fund Exposure',
            fieldAccessor: 'otherFundExposure',
          },
          { fieldName: 'Placement agent', fieldAccessor: 'placementAgent' },
          { fieldName: 'Address', fieldAccessor: 'fullAddress.address' },
          { fieldName: 'City', fieldAccessor: 'fullAddress.city' },
          { fieldName: 'Country', fieldAccessor: 'fullAddress.country.name' },
          { fieldName: 'State', fieldAccessor: 'fullAddress.state' },
          { fieldName: 'Zip code', fieldAccessor: 'fullAddress.zip' },
          {
            fieldName: 'Active PE Investor',
            fieldAccessor: 'activePeInvestor',
          },
          { fieldName: 'Impact Investor', fieldAccessor: 'impactInvestor' },
          {
            fieldName: 'Active Debt Investor/Provider',
            fieldAccessor: 'activeDebtInvestorProvider',
          },
          { fieldName: 'Africa Investor', fieldAccessor: 'africaInvestor' },
          {
            fieldName: 'Active VC Investor',
            fieldAccessor: 'activeVcInvestor',
          },
          { fieldName: 'Confidential', fieldAccessor: 'confidential' },
        ];
        return new TableAndInfoMapping(tableColumnsMapping, infoMapping);
      }
      case 'DEAL': {
        tableColumnsMapping = [
          { columnName: 'Company', fieldAccessor: 'companySummary.name' },
          { columnName: 'Fund(s)', fieldAccessor: 'deal.investments.firstInvestment.investmentEntity.name' },
          {
            columnName: 'Fund(s) Co-Investment',
            fieldAccessor: 'deal.investments.secondInvestment.investmentEntity.name',
          },
          { columnName: 'Deal Owner(s)', fieldAccessor: 'deal.dealOwners' },
          { columnName: 'Workflow', fieldAccessor: 'selectedWorkflow.name' },
          { columnName: 'Deal Status', fieldAccessor: 'deal.status' },
          { columnName: 'Type', fieldAccessor: 'deal.investmentType.value' },
          { columnName: 'Region', fieldAccessor: 'dealExcelImportDetails.countriesOfOperations' }, //list
          { columnName: 'Ticket Size', fieldAccessor: 'dealExcelImportDetails.firstInvestmentEntity.investmentSize' },
          { columnName: 'Ccy', fieldAccessor: 'dealExcelImportDetails.currency.name' },
          { columnName: 'Office', fieldAccessor: 'companySummary.office.officeName' },
        ];
        infoMapping = [
          { fieldName: 'Company', fieldAccessor: 'companySummary.name' },
          { fieldName: 'Deal Type', fieldAccessor: 'deal.investmentType.value' },
          { fieldName: 'Deal Owner(s)', fieldAccessor: 'deal.dealOwners' },
          { fieldName: 'Workflow', fieldAccessor: 'selectedWorkflow.name' },
          { fieldName: 'Status', fieldAccessor: 'deal.status' },
          { fieldName: 'Fund in charge', fieldAccessor: 'deal.investments.firstInvestment.investmentEntity.name' },
          { fieldName: 'Deal Currency', fieldAccessor: 'dealExcelImportDetails.currency.name' },
          {
            fieldName: 'Ticket Size (In FCY)',
            fieldAccessor: 'dealExcelImportDetails.firstInvestmentEntity.investmentSize',
          },
          {
            fieldName: 'Ticket Size Co-Investment (In FCY)',
            fieldAccessor: 'dealExcelImportDetails.secondInvestmentEntity.investmentSize',
          },
          {
            fieldName: 'Ticket Size (In LCY)',
            fieldAccessor: 'dealExcelImportDetails.firstInvestmentEntity.investmentSizeLcy',
          },
          {
            fieldName: 'Ticket Size Co-Investment (In LCY)',
            fieldAccessor: 'dealExcelImportDetails.secondInvestmentEntity.investmentSizeLcy',
          },
          {
            fieldName: 'Total Transaction Size (In FCY)',
            fieldAccessor: 'dealExcelImportDetails.firstInvestmentEntity.initialTicket',
          },
          {
            fieldName: 'Total Transaction Size Co-Investment (In FCY)',
            fieldAccessor: 'dealExcelImportDetails.secondInvestmentEntity.initialTicket',
          },
          {
            fieldName: 'Total Transaction Size (In LCY)',
            fieldAccessor: 'dealExcelImportDetails.firstInvestmentEntity.initialTicketLcy',
          },
          {
            fieldName: 'Total Transaction Size Co-Investment (In LCY)',
            fieldAccessor: 'dealExcelImportDetails.secondInvestmentEntity.initialTicketLcy',
          },
          { fieldName: 'Range', fieldAccessor: 'dealExcelImportDetails.investmentRange.value' },
          { fieldName: 'As of date', fieldAccessor: 'dealExcelImportDetails.asOfDate' },
          { fieldName: 'Financial Currency', fieldAccessor: 'dealExcelImportDetails.financialsCurrency.name' },
          { fieldName: 'Revenues', fieldAccessor: 'dealExcelImportDetails.revenue' },
          { fieldName: 'ebitda', fieldAccessor: 'dealExcelImportDetails.ebitda' },
          { fieldName: 'Net income', fieldAccessor: 'dealExcelImportDetails.netIncome' },
          { fieldName: 'Net equity', fieldAccessor: 'dealExcelImportDetails.netEquity' },
          { fieldName: 'Net debt', fieldAccessor: 'dealExcelImportDetails.netDebt' },
          { fieldName: 'Total assets', fieldAccessor: 'dealExcelImportDetails.totalAssets' },
          { fieldName: 'Salaries', fieldAccessor: 'dealExcelImportDetails.salaries' },
          { fieldName: 'Number of employees', fieldAccessor: 'dealExcelImportDetails.numberOfEmployees' },
          { fieldName: 'Cash In (in LCY)', fieldAccessor: 'dealExcelImportDetails.cashInAmount' },
          { fieldName: 'Cash Out (in LCY)', fieldAccessor: 'dealExcelImportDetails.cashOutAmount' },
          { fieldName: 'Anticipated ownership(%)', fieldAccessor: 'dealExcelImportDetails.anticipatedOwnership' },
          { fieldName: 'P/E', fieldAccessor: 'dealExcelImportDetails.priceEarning' },
          { fieldName: 'P/B', fieldAccessor: 'dealExcelImportDetails.priceToBook' },
          { fieldName: 'Comments', fieldAccessor: 'dealExcelImportDetails.comments' },
          { fieldName: 'Pre-money Valuation', fieldAccessor: 'dealExcelImportDetails.premoneyEval' },
          { fieldName: 'Post-money Valuation', fieldAccessor: 'dealExcelImportDetails.postmoneyEval' },
          { fieldName: 'Development Stage', fieldAccessor: 'dealExcelImportDetails.operationType.value' },
          { fieldName: 'Source(s) Type', fieldAccessor: 'dealExcelImportDetails.dealSources' },
          { fieldName: 'Source(s) Name', fieldAccessor: 'dealExcelImportDetails.dealSources' },
          { fieldName: 'Seller', fieldAccessor: 'dealExcelImportDetails.sellers' },
          { fieldName: 'Single or Multi', fieldAccessor: 'dealExcelImportDetails.singleCountryInvest' },
          { fieldName: 'Allocation Criteria', fieldAccessor: 'dealExcelImportDetails.allocationCriteria' },
          { fieldName: 'SPV', fieldAccessor: 'dealExcelImportDetails.spv.name' },
          { fieldName: 'Countries of Operation', fieldAccessor: 'dealExcelImportDetails.countriesOfOperations' },
        ];
        return new TableAndInfoMapping(tableColumnsMapping, infoMapping);
      }
      case 'NOTICE': {
        tableColumnsMapping = [
          { columnName: 'Fund', fieldAccessor: 'fund.shortName' },
          { columnName: 'Subject', fieldAccessor: 'subject' },
          { columnName: 'Due Date', fieldAccessor: 'dueDate' },
          { columnName: 'Issue Date', fieldAccessor: 'issueDate' },
          { columnName: 'Purpose', fieldAccessor: 'purpose' },
        ];
        infoMapping = [
          { fieldName: 'Fund', fieldAccessor: 'fund.shortName' },
          { fieldName: 'Subject', fieldAccessor: 'subject' },
          { fieldName: 'Due Date', fieldAccessor: 'dueDate' },
          { fieldName: 'Issue Date', fieldAccessor: 'issueDate' },
          { fieldName: 'Purpose', fieldAccessor: 'purpose' },
        ];
        return new TableAndInfoMapping(tableColumnsMapping, infoMapping);
      }
      case 'SHAREHOLDING': {
        tableColumnsMapping = [
          { columnName: 'Name', fieldAccessor: 'capTable.name' },
          { columnName: 'ShareHolders', fieldAccessor: 'capTable.shareholders' },
          { columnName: 'Operations', fieldAccessor: 'operations' },
        ];
        infoMapping = [
          { fieldName: 'Name', fieldAccessor: 'capTable.name' },
          { fieldName: 'ShareHolders', fieldAccessor: 'capTable.shareholders' },
          { fieldName: 'Operations', fieldAccessor: 'operations' },
        ];
        return new TableAndInfoMapping(tableColumnsMapping, infoMapping);
      }
      default: {
        break;
      }
    }
  }

  getDynamicCustomFieldKeyByType(type: string): string {
    switch (type) {
      case 'CONTACT': {
        return 'kyc';
      }
      case 'FUND': {
        return '';
      }
      case 'COMPANY': {
        return 'company';
      }
      case 'FUNDCASHFLOW':
      case 'VALUATION': {
        return '';
      }
      case 'CAPITALCALL': {
        return '';
      }
      case 'PORTFOLIO_LOAN':
      case 'INVESTOR_LOAN': {
        return '';
      }
      case 'INVESTOR': {
        return '';
      }
      case 'DEAL': {
        return 'dealExcelImportDetails';
      }
      case 'NOTICE': {
        return '';
      }
      case 'SHAREHOLDING': {
        return '';
      }
      default: {
        return null;
      }
    }
  }

  formatValue(value: any, fieldName: string, type: string): any {
    switch (type) {
      case 'CONTACT': {
        if (fieldName == 'Introduced Date') {
          return new DatePipe('fr_FR').transform(value, this.dateFormat);
        } else if (fieldName == 'Mails') {
          return this.contactListToString(value, 'value');
        } else if (fieldName == 'Phones') {
          return this.contactListToString(value, 'value');
        } else if (fieldName == 'Country') {
          return this.listToString(value, 'country.name');
        } else if (fieldName == 'Address') {
          return this.listToString(value, 'address');
        } else if (fieldName == 'Contact owner(s)' || fieldName == 'Introduced by') {
          return this.listToString(value, 'name');
        } else if (fieldName == 'Pep' || fieldName == 'Have Reputation Issues') {
          return value ? 'Yes' : 'No';
        }
        return value;
      }
      case 'FUND': {
        if (fieldName == 'Introduced Date') {
          return new DatePipe('fr_FR').transform(value, this.dateFormat);
        } else if (
          fieldName == 'Legal Representative' ||
          fieldName == 'Region(s)' ||
          fieldName == 'Management Company'
        ) {
          return this.listToString(value, 'name');
        } else if (fieldName == 'Fund Owner(s)') {
          return this.listToString(value, 'fullName');
        }
        return value;
      }
      case 'COMPANY': {
        if (fieldName == 'Sector(s)') {
          return this.listToString(value, 'sectorDto.name');
        } else if (fieldName == 'Year of start activity') {
          return new DatePipe('fr_FR').transform(value[0]?.date, 'yyyy');
        } else if (fieldName == 'Incorporation date') {
          return new DatePipe('fr_FR').transform(value[1]?.date, this.dateFormat);
        } else if (fieldName == 'Investment date') {
          return new DatePipe('fr_FR').transform(value[2]?.date, this.dateFormat);
        } else if (fieldName == 'Year of identification') {
          return new DatePipe('fr_FR').transform(value[3]?.date, this.dateFormat);
        } else if (fieldName == 'Company Owner(s)') {
          return this.listToString(value, 'fullName');
        } else if (fieldName == 'Deal Owner(s)') {
          return this.listToString(value, 'fullName');
        } else if (fieldName == 'Source Type') {
          return this.listToString(value, 'sourceType.value');
        } else if (fieldName == 'Source Name') {
          return this.listToString(value, 'source.name');
        }
        return value;
      }
      case 'FUNDCASHFLOW':
      case 'VALUATION':
      case 'CAPITALCALL': {
        if (fieldName == 'Date') {
          return new DatePipe('fr_FR').transform(value, this.dateFormat);
        }
        return value;
      }
      case 'PORTFOLIO_LOAN':
      case 'INVESTOR_LOAN': {
        if (fieldName == 'First Pay Date' || fieldName == 'Signature Date') {
          return new DatePipe('fr_FR').transform(value, this.dateFormat);
        } else if (
          fieldName == 'Capitalized Interest' ||
          fieldName == 'Convertible' ||
          fieldName == 'Generate Cashflow'
        ) {
          return value ? 'Yes' : 'No';
        }
        return value;
      }
      case 'INVESTOR': {
        if (fieldName == 'Establishment Date') {
          return new DatePipe('fr_FR').transform(value, this.dateFormat);
        } else if (fieldName == 'Placement agent') {
          return this.listToString(value, 'name');
        } else if (fieldName == 'Investor Owner(s)') {
          return this.listToString(value, 'fullName');
        } else if (
          fieldName == 'Active PE Investor' ||
          fieldName == 'Impact Investor' ||
          fieldName == 'Active Debt Investor/Provider' ||
          fieldName == 'Africa Investor' ||
          fieldName == 'Active VC Investor' ||
          fieldName == 'Confidential'
        ) {
          return value ? 'Yes' : 'No';
        }
        return value;
      }
      case 'DEAL': {
        if (fieldName == 'Region' || fieldName == 'Countries of Operation') {
          return this.listToString(value, 'locationDto.name');
        } else if (fieldName == 'Seller') {
          return this.listToString(value, 'name');
        } else if (fieldName == 'As of date') {
          return new DatePipe('fr_FR').transform(value, this.dateFormat);
        } else if (fieldName == 'Single or Multi') {
          return value ? 'Multi' : 'Single';
        } else if (fieldName == 'Source(s) Type') {
          return this.listToString(value, 'sourceType.value');
        } else if (fieldName == 'Source(s) Name') {
          return this.listToString(value, 'source.name');
        } else if (fieldName == 'Deal Owner(s)') {
          return this.listToString(value, 'fullName');
        }
        return value;
      }
      case 'NOTICE': {
        if (fieldName == 'Due Date' || fieldName == 'Issue Date') {
          return new DatePipe('fr_FR').transform(value, this.dateFormat);
        }
      }
      case 'SHAREHOLDING': {
        if (fieldName == 'ShareHolders') {
          return this.listToString(value, 'shareholderInfo.name');
        } else if (fieldName == 'Operations') {
          return this.shareEventListToString(value, 'eventType');
        }
        return value;
      }
      default: {
        return value;
      }
    }
  }

  listToString(array: any, listAccessor: string): string {
    let string = '';
    if (array !== undefined && array !== null) {
      array.forEach((elem) => {
        listAccessor.split('.').forEach((acc) => {
          let key = acc as keyof typeof elem;
          elem = elem?.[key];
        });
        string += `${elem}, `;
      });
      return string.trimEnd().slice(0, -1);
    }
  }

  shareEventListToString(array: any, listAccessor: string): string {
    let string = '';
    if (array !== undefined && array !== null) {
      array.forEach((elem) => {
        listAccessor.split('.').forEach((acc) => {
          let key = acc as keyof typeof elem;
          elem = elem?.[key];
        });
        string += `${this.eventTypeEnumToString(elem)}, `;
      });
      return string.trimEnd().slice(0, -1);
    }
  }

  contactListToString(array: any, listAccessor: string): string {
    let string = '';
    if (array !== undefined && array !== null) {
      array = array.filter((elem) => {
        return !elem.main;
      });
      array.forEach((elem) => {
        listAccessor.split('.').forEach((acc) => {
          let key = acc as keyof typeof elem;
          elem = elem?.[key];
        });
        string += `${elem}, `;
      });
      return string.trimEnd().slice(0, -1);
    }
  }

  columnToLetter(column) {
    let temp,
      letter = '';
    while (column > 0) {
      temp = (column - 1) % 26;
      letter = String.fromCharCode(temp + 65) + letter;
      column = (column - temp - 1) / 26;
    }
    return letter;
  }

  eventTypeEnumToString(eventTypeEnum: string): string {
    switch (eventTypeEnum) {
      case 'STOCK':
        return 'Existing structure';
      case 'TRANSFER':
        return 'Shares transfer';
      case 'SPLIT':
        return 'Shares split';
      case 'CASHOUT':
        return 'Capital decrease';
      case 'CONVERSION':
        return 'Capital Increase - Conversion';
      case 'INCREASE':
        return 'Capital Increase - New Money';
      case 'INCORPORATION':
        return 'Capital Increase - Reserves';
      default:
        return null;
    }
  }
}
