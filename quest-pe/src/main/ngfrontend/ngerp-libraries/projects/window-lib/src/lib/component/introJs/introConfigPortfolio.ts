export const INTRO_CONFIG_PORTFOLIO = {
  SPV: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for SPV module in Quest',
        position: 'top',
      },
      {
        element: '#allSPV',
        title: ' SPV List',
        intro: ' Here you can find the list of SPV ',
        position: 'top',
      },
      {
        element: '#search',
        title: 'SPV Search ',
        intro: 'Use this search bar to find SPVs by entering any relevant detail about them. ',
        position: 'top',
      },
      {
        element: '#addSPV',
        title: 'Add SPV',
        intro: 'Click here to add SPV ',
        position: 'top',
      },
      {
        element: '#editSPV',
        title: 'Edit SPV.',
        intro: " Here's an easy way to edit a SPV",
        position: 'top',
      },
      {
        element: '#removeSPV',
        title: 'Delete SPV',
        intro: 'Click here to delete a SPV',
        position: 'top',
      },
      {
        element: '#auditSPV',
        title: 'Audit',
        intro: 'Click here to see the list of audits. ',
        position: 'top',
      },
    ],
  },
  ESGActionPlan: {
    steps: [
      {
        title: 'Welcome to ESG Action Plans',
        intro:
          'Manage <strong>ESG action plans</strong> for your portfolio.<br><br>' +
          'Track actions, progress, and key sustainability indicators.',
        position: 'top',
      },

      {
        element: '#addESGActionPlan',
        title: 'Add Action Plan',
        intro:
          'Click here to <strong>create a new ESG action plan</strong>.<br><br>' +
          'Define actions, responsibilities, and timelines.',
        position: 'left',
      },

      {
        element: '#mertricsSpeedDialButton',
        title: 'Display Options',
        intro:
          'Customize how <strong>action plan data is displayed</strong>.<br><br>' +
          'Use the <strong>column modifier</strong> to adjust visible fields.',
        position: 'left',
      },

      {
        element: '#committeeFilterButton',
        title: 'Filter Action Plans',
        intro:
          'Open the <strong>filter panel</strong> to refine the list.<br><br>' +
          'Filter by company, fund, category, or status.',
        position: 'left',
      },

      {
        element: '#allESGActionPlan',
        title: 'Action Plans List',
        intro:
          'This table displays all <strong>ESG action plans</strong>.<br><br>' +
          'Review key data such as <strong>category, severity, progress, and dates</strong>.',
        position: 'top',
      },

      {
        element: '#esgActionPlan',
        title: 'Action Plan Actions',
        intro:
          'Manage each action plan using these <strong>actions</strong>.<br><br>' +
          'Edit, delete, or access audit history.',
        position: 'left',
      },
    ],
  },
  Receivables: {
    steps: [
      {
        title: 'Welcome to Receivables & Payables',
        intro:
          'This module provides a <strong>complete overview of receivables and payables</strong>.<br><br>' +
          'Track <strong>amounts to be received or paid</strong>, monitor their status, and manage financial follow-up efficiently.',
        position: 'top',
      },
      {
        element: '#addReceivable',
        title: 'Add Entry',
        intro:
          'Create a <strong>new receivable or payable</strong>.<br><br>' +
          'Define the transaction details such as <strong>type, amount, currency, and dates</strong>.',
        position: 'left',
      },
      {
        element: '#allReceivables',
        title: 'Receivables & Payables Table',
        intro:
          'This table gives a <strong>global view of all receivables and payables</strong>.<br><br>' +
          'Review key information such as <strong>nature, type, amount, currency, invoice date, expected payment date, status, and payment details</strong>.',
        position: 'top',
      },
      {
        element: '#receivableActionButtons',
        title: 'Actions',
        intro:
          'Manage each <strong>entry</strong><br>' +
          'Edit, delete, or access additional information like validation and payment status',
        position: 'top',
      },
      // to be refined !!! at first i have to understad them then split the dom rendering
      // calendar
      {
        element: '#fundraisingCalendarWelcome',
        title: 'Calendar',
        intro: 'Track <strong>events over time</strong><br>' + 'Visualize <strong>upcoming and past events</strong>',
        position: 'bottom',
      },
      {
        element: '#calendarNavigation',
        title: 'Navigation',
        intro: 'Move between <strong>dates</strong> to explore events',
        position: 'bottom',
      },
      {
        element: '#calendarViewSelector',
        title: 'View',
        intro: 'Switch between <strong>month, week or day</strong> views',
        position: 'left',
      },
      {
        element: '#calendarView',
        title: 'Calendar',
        intro: 'Events are displayed based on their <strong>scheduled dates</strong>',
        position: 'top',
      },
    ],
  },
  receivableForm: {
    steps: [
      {
        title: 'Welcome To Receivable Form',
        intro:
          'Here you can <strong>create or update a receivable</strong>.<br><br>' +
          'Fill in the required information such as <strong>nature, type, payer, receiver, amount, and payment dates</strong>.',
        position: 'top',
      },
      {
        element: '#receivableNature',
        title: 'Receivable Nature',
        intro:
          'Choose the <strong>nature of the transaction</strong>.<br><br>' +
          'You can define whether the entry is a <strong>Receivable</strong> (money to be received) or a <strong>Payable</strong> (money to be paid).',
        position: 'top',
      },
      {
        element: '#receivableDates',
        title: 'Invoice Date and Status',
        intro:
          'Specify the <strong>invoice date</strong> for this receivable.<br><br>' +
          'You can also mark the invoice as <strong>validated</strong> or indicate whether the payment has already been <strong>received</strong>.',
        position: 'top',
      },
      {
        element: '#generateReceivable',
        title: 'Generate Cashflow',
        intro:
          'Use this button to <strong>generate a related cashflow</strong> based on the receivable information.<br><br>' +
          'This action helps automatically create the corresponding financial transaction.',
        position: 'top',
      },
      {
        element: '#saveReceivable',
        title: 'Save Receivable',
        intro:
          'Click here to <strong>save the receivable</strong> once all required information has been completed.<br><br>' +
          'The receivable will then be <strong>stored and available in the receivables table</strong>.',
        position: 'top',
      },
    ],
  },
  Valuation: {
    steps: [
      {
        title: 'Welcome to Cashflow Management',
        intro:
          'Manage <strong>cashflows and valuations</strong> related to your investments.<br><br>' +
          'Track transactions, analyze performance, and monitor financial activity.',
        position: 'top',
      },

      {
        element: '#addCashflow',
        title: 'Manage Cashflows',
        intro:
          'Click here to <strong>add a new cashflow</strong>.<br><br>' +
          'Define transaction details and financial information.',
        position: 'left',
      },
      {
        element: '#transactionSpeedDial',
        title: 'Advanced Options',
        intro:
          'Access <strong>additional features</strong>.<br><br>' +
          'Use the <strong>column modifier</strong>, switch between <strong>table and timeline views</strong>, or <strong>import/export data</strong>.',
        position: 'left',
      },
      {
        element: '#transactionFilter',
        title: 'Filters',
        intro: 'Use filters to <strong>refine cashflows</strong> by date, fund, company, or transaction type.',
        position: 'left',
      },

      {
        element: '#aiInsightBtn',
        title: 'AI Insights',
        intro:
          'Get <strong>AI-powered insights</strong> based on your cashflow data.<br><br>' +
          'Quickly understand trends and performance.',
        position: 'left',
      },

      {
        element: '#allCashflows',
        title: 'Cashflows Table',
        intro:
          'This table displays all <strong>cashflow transactions</strong>.<br><br>' +
          'View financial data, instruments, and transaction details.',
        position: 'top',
      },

      {
        element: '#cashflowActions',
        title: 'Actions',
        intro:
          'Use these actions to <strong>edit, delete, or review history</strong>.<br><br>' +
          'Additional options are available in the menu.',
        position: 'left',
      },
    ],
  },
  Fees: {
    steps: [
      {
        title: 'Welcome to Fees Management',
        intro:
          'Manage <strong>fees related to portfolio activities</strong>.<br><br>' +
          'Track advisors, budgets, payments, and financial details in one place.',
        position: 'top',
      },

      {
        element: '#addFeeBtn',
        title: 'Manage Fees',
        intro:
          'Click here to <strong>add a new fee</strong>.<br><br>' +
          'Define advisor, scope, classification, and financial information.',
        position: 'left',
      },
      {
        element: '#feesSpeedDial',
        title: 'Advanced Options',
        intro:
          'Access <strong>extra actions</strong>.<br><br>' +
          'Use the <strong>column modifier</strong> or <strong>export fees and registers</strong>.',
        position: 'left',
      },
      {
        element: '#feesFilterBtn',
        title: 'Filters',
        intro:
          'Use filters to <strong>refine fees</strong> by fund, company, advisor, or classification.<br><br>' +
          'Quickly find the relevant data.',
        position: 'left',
      },

      {
        element: '#feesTable',
        title: 'Fees Table',
        intro:
          'This table displays all <strong>fees and financial data</strong>.<br><br>' +
          'View budgets, currencies, invoiced and paid amounts.',
        position: 'top',
      },

      {
        element: '#feesActionButtons',
        title: 'Actions',
        intro:
          'Use these actions to <strong>edit, delete, or review fee details</strong>.<br><br>' +
          'Additional options are available in the menu.',
        position: 'left',
      },
    ],
  },
  Portfolio: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to the <strong>Portfolio module</strong> tutorial in Quest.<br><br>This page allows you to review <strong>portfolio companies, investments and performance indicators</strong>.',
        position: 'top',
      },

      {
        element: '#calendarPortfolio',
        title: 'Valuation Date',
        intro:
          'Select a <strong>valuation date</strong> to update the portfolio indicators and view data for a specific reporting period.',
        position: 'bottom',
      },
      {
        element: '#currencySelection',
        title: 'Currency Selection',
        intro:
          'Switch between <strong>Fund Currency</strong> and <strong>Local Currency</strong>.<br><br>Fund Currency shows values in the fund reporting currency, while Local Currency shows values in the company’s original currency.',
        position: 'bottom',
      },
      {
        element: '#portfolioToolbar',
        title: 'Import & Export',
        intro:
          'Use these buttons to <strong>import portfolio data</strong> or <strong>export the portfolio table</strong> for reporting and analysis.',
        position: 'bottom',
      },
      {
        element: '#portfolioListSpeedDialId',
        title: 'Portfolio Actions Menu',
        intro: 'This menu provides quick access to <strong>portfolio tools and table actions</strong>.',
        position: 'left',
      },
      {
        element: '#portfolioFilterId',
        title: 'Filter Portfolio',
        intro:
          'Use this filter to <strong>refine the portfolio list</strong>.<br><br>You can filter results by <strong>fund, country, sector or investment dates</strong>.',
        position: 'left',
      },
      {
        element: '#portfolioList',
        title: 'Portfolio Table',
        intro: 'This table displays <strong>all portfolio companies and their investment indicators</strong>.',
        position: 'top',
      },
      {
        element: '#portfolioActionButton',
        title: 'Portfolio Actions',
        intro:
          'Use these buttons to <strong>edit a portfolio company, view additional information or access more options</strong> depending on your permissions.',
        position: 'left',
      },
    ],
  },
  watchList: {
    steps: [],
  },
  FinancialComparator: {
    steps: [],
  },
  Impact: {
    steps: [],
  },
  DashboardCompanies: {
    steps: [
      {
        title: 'Welcome to Dashboard Minutes',
        intro:
          'Monitor the <strong>latest meetings</strong> across portfolio companies.<br><br>Quickly access <strong>recent activity and documents</strong>.',
        position: 'top',
      },

      {
        element: '#dashboardMinutesTable',
        title: 'Dashboard Table',
        intro:
          'This table shows <strong>companies and their latest meetings</strong>.<br><br>' +
          'Each row represents one company.',
        position: 'top',
      },

      {
        element: '#lastMeetingsHeader',
        title: 'Last Meetings',
        intro:
          'View the <strong>last 3 meetings</strong> for each company.<br><br>' +
          'Each block contains key meeting information.',
        position: 'bottom',
      },

      {
        element: '#companyColumn',
        title: 'Company',
        intro:
          'This column displays the <strong>company name</strong>.<br><br>' +
          'Click or double-click to access details.',
        position: 'right',
      },

      {
        element: '#firstMeetingBlock',
        title: 'Latest Meeting',
        intro:
          'This block shows the <strong>most recent meeting</strong>.<br><br>' +
          'Includes date, type, and attached document.',
        position: 'top',
      },

      {
        element: '#secondMeetingBlock',
        title: 'Previous Meeting',
        intro: 'This block shows the <strong>second latest meeting</strong>.<br><br>' + 'Compare with the latest one.',
        position: 'top',
      },

      {
        element: '#thirdMeetingBlock',
        title: 'Older Meeting',
        intro: 'This block shows the <strong>third latest meeting</strong>.<br><br>' + 'Track history over time.',
        position: 'top',
      },
    ],
  },
  Alerts: {
    steps: [
      {
        title: 'Welcome to Alerts & Reminders',
        intro:
          'Manage <strong>alerts and reminders</strong> related to your portfolio.<br><br>' +
          'Track important events, deadlines, and follow-ups in one place.',
        position: 'top',
      },

      {
        element: '#alertsRemindersTabs',
        title: 'Tabs Navigation',
        intro:
          'Switch between <strong>Reminders</strong> and <strong>Alerts table</strong>.<br><br>' +
          'Each tab provides a different way to manage your data.',
        position: 'bottom',
      },

      {
        element: '#addAlert',
        title: 'Manage Reminders',
        intro:
          'Click here to <strong>create a new reminder</strong>.<br><br>' +
          'Use it to track upcoming tasks or important dates.',
        position: 'left',
      },

      {
        element: '#TimeFilterButtons',
        title: 'Time Filters',
        intro:
          'Filter reminders by <strong>time range</strong>.<br><br>' + 'Quickly focus on recent or upcoming alerts.',
        position: 'bottom',
      },

      {
        element: '#alertsSpeedDial',
        title: 'Advanced Options',
        intro:
          'Access <strong>additional actions</strong> such as filters and display settings.<br><br>' +
          'Customize how your data is shown.',
        position: 'left',
      },

      {
        element: '#remindersTable',
        title: 'Reminders Table',
        intro:
          'This table displays all <strong>alerts and reminders</strong>.<br><br>' +
          'View key details like type, dates, and description.',
        position: 'top',
      },

      {
        element: '#reminderActions',
        title: 'Actions',
        intro:
          'Use these actions to <strong>edit, delete, or view audit history</strong>.<br><br>' +
          'Manage each reminder easily.',
        position: 'left',
      },
      {
        element: '#complianceAlertsWelcome',
        title: 'Compliance Alerts',
        intro:
          'Manage <strong>compliance alerts</strong> to monitor rules and ensure governance.<br><br>' +
          'Stay informed about important compliance conditions and actions.',
        position: 'top',
      },

      {
        element: '#addComplianceAlertBtn',
        title: 'Manage Alerts',
        intro:
          'Click here to <strong>create a new compliance alert</strong>.<br><br>' +
          'Define rules, scope, and assign responsible users.',
        position: 'left',
      },

      {
        element: '#complianceAlertsTable',
        title: 'Alerts Table',
        intro:
          'This table displays all <strong>compliance alerts</strong>.<br><br>' +
          'View key details such as name, scope, rule, assignee, and description.',
        position: 'top',
      },

      {
        element: '#complianceAlertActions',
        title: 'Alert Actions',
        intro:
          'Use these controls to <strong>activate, edit, or delete alerts</strong>.<br><br>' +
          'Quickly manage each alert depending on your access rights.',
        position: 'left',
      },
    ],
  },
  Exits: {
    steps: [],
  },
  ImpactDataComparator: {
    steps: [],
  },
  addcrossdeal: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'This guide will help you create a <strong>cross deal</strong> by defining the company, investment details, workflow and saving the deal.',
        position: 'top',
      },
      {
        element: '#crossDealForm',
        title: 'Cross Deal Form',
        intro:
          'This form allows you to define the <strong>main information of the deal</strong> including the company, investment configuration and responsible users.',
        position: 'top',
      },
      {
        element: '#dealInfoSection',
        title: 'Deal Information',
        intro:
          'Select the <strong>company, investment type and investment entity</strong> to define the structure of the deal.',
        position: 'top',
      },
      {
        element: '#investmentAmountsSection',
        title: 'Investment Amounts',
        intro:
          'Define the <strong>investment amounts</strong>. <strong>Ticket Size</strong> is the fund investment amount and <strong>Total Transaction Size</strong> is the overall deal value. Enter values in <strong>FCY (Fund Currency)</strong> and <strong>LCY (Local Currency)</strong>.',
        position: 'top',
      },
      {
        element: '#changeWorkflow',
        title: 'Workflow Selection',
        intro: 'You can change the <strong>workflow used to manage this deal</strong> during its lifecycle.',
        position: 'top',
      },
      {
        element: '#submit',
        title: 'Save Cross Deal',
        intro: 'Click <strong>Save</strong> to create the deal and store all information.',
        position: 'top',
      },
    ],
  },
  editPortfolio: {
    steps: [
      {
        title: 'Welcome to Portfolio Overview',
        intro:
          'This section allows you to manage companies that are already <strong>part of the portfolio</strong>.<br><br>You can monitor <strong>investment performance, financial indicators, governance, and operational information</strong> related to each portfolio company.',
        position: 'top',
      },
      {
        element: '#workflowSection',
        title: 'Portfolio Workflow',
        intro:
          'This section shows the <strong>current lifecycle stage</strong> of the investment.<br><br>You can track the company progression and manage its status within the portfolio.',
        position: 'bottom',
      },
      {
        element: '#overviewIndicators',
        title: 'Key Indicators',
        intro:
          'These cards display <strong>key portfolio indicators</strong> such as currency, ticket size, exchange rate, investment owners and office in charge.',
        position: 'top',
      },
      {
        element: '#showworkflow',
        title: 'Show / Hide Workflow',
        intro:
          'Use this button to <strong>toggle the workflow banner</strong> visibility.<br><br>This allows you to focus on the portfolio information displayed below.',
        position: 'left',
      },
      {
        element: '#dealNavigationMenu',
        title: 'Portfolio Navigation',
        intro:
          'Use this menu to navigate between <strong>different sections of the portfolio company</strong> such as Overview, Activities, Documents, Governance and Financial monitoring.',
        position: 'right',
      },
      {
        element: '#sticky-icons',
        title: 'Quick Shortcuts',
        intro:
          'Access <strong>important portfolio documents</strong> directly from here.<br><br>This provides quick access to key files associated with the company.',
        position: 'left',
      },

      // overview
      {
        element: '#dealOverviewTabs',
        title: 'Overview Tabs',
        intro:
          'Use these tabs to switch between <strong>Overview, Portfolio Profile, Investment Parameters, Main Terms, Financial Structure and Timeline</strong>.',
        position: 'bottom',
      },
      {
        element: '#aiInsightButton',
        title: 'AI Insight',
        intro:
          'Click here to access <strong>AI-powered insights</strong> related to this portfolio company.<br><br>The AI analyzes the available data to highlight important information.',
        position: 'left',
      },
      {
        element: '#companyProfileOverview',
        title: 'Portfolio Overview',
        intro:
          'This section provides a complete overview of the <strong>portfolio company</strong>, including sectors, status, financial indicators and performance metrics.',
        position: 'top',
      },
      {
        element: '#companyProfileCard',
        title: 'Company Profile',
        intro:
          'Displays the <strong>main company information</strong> including logo, status, sectors and description.',
        position: 'right',
      },
      {
        element: '#viewCompanyDashboardBtn',
        title: 'Company Dashboard',
        intro:
          'Click here to access the <strong>full company dashboard</strong> containing detailed information about the company.',
        position: 'left',
      },
      {
        element: '#indicatorsSection',
        title: 'Indicators',
        intro:
          'This section shows the <strong>key financial and operational indicators</strong> related to the portfolio company.',
        position: 'left',
      },
      {
        element: '#indicatorSpeedDeal',
        title: 'View Options',
        intro:
          'Use this button to switch the indicator display between <strong>Chart View</strong> and <strong>Table View</strong>.',
        position: 'left',
      },
      {
        element: '#keyParametersSection',
        title: 'Key Parameters',
        intro:
          'Contains <strong>detailed financial values</strong> such as investment amounts, valuation metrics and multiples.',
        position: 'top',
      },
      {
        element: '#financialStructureSection',
        title: 'Investment Financial Structure',
        intro: 'Provides a breakdown of the <strong>investment structure</strong> and allocation across instruments.',
        position: 'left',
      },

      //sidebar
      {
        element: '#overviewTab',
        title: 'Overview Tab',
        intro:
          'The Overview tab provides a <strong>complete summary of the portfolio company</strong> including company details, KPIs and financial data.',
        position: 'top',
      },

      //profile
      {
        element: '#editDealProfileForm',
        title: 'Portfolio Profile',
        intro:
          'This section defines the <strong>portfolio company configuration</strong> including development stage, geographic scope, currencies, investment size and ownership.',
        position: 'top',
      },
      {
        element: '#developmentStageInput',
        title: 'Development Stage',
        intro: 'Select the <strong>development stage</strong> of the company within the portfolio.',
        position: 'right',
      },
      {
        element: '#singleMultiCountrySection',
        title: 'Investment Scope',
        intro:
          'Define whether the investment operates in a <strong>single country</strong> or across <strong>multiple countries</strong>.',
        position: 'top',
      },
      {
        element: '#countriesOfOperationSection',
        title: 'Countries of Operation',
        intro: 'Select the <strong>countries where the portfolio company operates</strong>.',
        position: 'top',
      },
      {
        element: '#CurrencyInput',
        title: 'Investment Currency',
        intro: 'Select the <strong>currency used for the investment</strong>.',
        position: 'right',
      },
      {
        element: '#investmentEntitiesSection',
        title: 'Investment Entities',
        intro:
          'This section lists all <strong>entities participating in the investment</strong>.<br><br>Each row represents an <strong>investment contribution</strong> from a specific entity.',
        position: 'top',
      },
      {
        element: '#addInvestmentEntityButton',
        title: 'Add Investment Entity',
        intro:
          'Click this button to <strong>add a new investment entity</strong>.<br><br>This allows you to define how the investment is distributed across participants.',
        position: 'left',
      },
      {
        element: '#investmentEntitiesTable',
        title: 'Investment Allocation Table',
        intro:
          'Use this table to define the <strong>investment amounts, transaction size and potential follow-on investments</strong> for each entity.',
        position: 'top',
      },
      {
        element: '#deleteInvestmentEntity',
        title: 'Remove Investment Entity',
        intro: 'Use this button to <strong>remove an investment entity</strong> from the allocation list.',
        position: 'left',
      },
      {
        element: '#ExchangeRateInput',
        title: 'Exchange Rate',
        intro:
          'Define the <strong>exchange rate between Fund Currency and Local Currency</strong> used for financial calculations.',
        position: 'right',
      },
      {
        element: '#companyCurrencyInput',
        title: 'Company Currency',
        intro: 'Select the <strong>company reporting currency</strong>.',
        position: 'right',
      },
      {
        element: '#ticketSizeFCY',
        title: 'Fund Investment Size',
        intro: '<strong>Ticket Size (FCY)</strong> represents the amount invested by the fund.',
        position: 'right',
      },
      {
        element: '#ticketSizeLCY',
        title: 'Ticket Size (LCY)',
        intro: 'Displays the <strong>converted investment amount</strong> in local currency.',
        position: 'right',
      },
      {
        element: '#totalTransactionSizeFCY',
        title: 'Total Investment Size',
        intro: 'Represents the <strong>total investment value</strong> including co-investors.',
        position: 'right',
      },
      {
        element: '#totalSizeLCY',
        title: 'Total Investment Size (LCY)',
        intro: 'Displays the <strong>total investment value converted</strong> into local currency.',
        position: 'right',
      },
      {
        element: '#investmentRangeSection',
        title: 'Investment Range',
        intro: 'Select the <strong>investment size interval</strong> of the investment.',
        position: 'right',
      },
      {
        element: '#dealOwnersInput',
        title: 'Investment Owner',
        intro: 'The <strong>investment owner</strong> is responsible for managing the portfolio company.',
        position: 'left',
      },
      {
        element: '#dealOverviewIndicatorsForm',
        title: 'Portfolio Indicators',
        intro:
          'Configure the <strong>main portfolio indicators</strong> including investment entity, sector classification and financial parameters.',
        position: 'top',
      },

      //main terms
      {
        element: '#mainTermsSection',
        title: 'Main Terms',
        intro:
          'Define the <strong>Investment Thesis, Impact Thesis, Use of Funds and Identified Risks</strong> for the portfolio company.',
        position: 'top',
      },
      //financialStructureSection
      {
        element: '#icApprovalSection',
        title: 'Investment Allocation',
        intro:
          'This section displays the <strong>investment allocation structure</strong> for the portfolio company.<br><br>It shows how the <strong>total investment amount</strong> is distributed across financial instruments such as <strong>Shares, Bonds, Loans or other instruments</strong>, in both <strong>Fund Currency (FCY)</strong> and <strong>Local Currency (LCY)</strong>.',
        position: 'top',
      },
      {
        element: '#icApprovalToggleButton',
        title: 'Investment Committee Decision',
        intro:
          'This indicator shows whether the <strong>Investment Committee (IC)</strong> has formally approved the investment.<br><br>This status confirms that the investment decision has passed the <strong>internal validation process</strong>.',
        position: 'right',
      },
      //timeline
      {
        element: '#InvestmentTimeline',
        title: 'Key Company Dates',
        intro:
          'This section defines the <strong>main company dates</strong> such as identification year, incorporation date and investment date.',
        position: 'top',
      },
      {
        element: '#closingDateSection',
        title: 'Fiscal Year Closing Date',
        intro: 'Define the <strong>company fiscal year closing date</strong> used for financial reporting periods.',
        position: 'top',
      },

      //portfolio specific tabs
      {
        element: '#activitiesSection',
        title: 'Activities and Meetings',
        intro: 'Track <strong>meetings, events and interactions</strong> related to the portfolio company.',
        position: 'top',
      },
      //key contacts
      {
        element: '#contactsWindow',
        title: 'Contacts Tab',
        intro:
          'This section contains the <strong>contact management area</strong> for the portfolio company.<br><br>Here you can manage <strong>key individuals related to the company</strong> such as executives, advisors, partners or operational contacts.',
        position: 'top',
      },
      {
        element: '#addContact',
        title: 'Add Contact',
        intro:
          'Click here to <strong>add a new contact</strong> linked to this portfolio company.<br><br>This allows you to keep track of <strong>key stakeholders and operational contacts</strong>.',
        position: 'top',
      },
      {
        element: '#contactSpeedDial',
        title: 'Display Options',
        intro:
          'Customize how data is displayed<br>' +
          'switch between <strong>table or grid view</strong><br>' +
          'and adjust <strong>visible columns</strong>',
        position: 'left',
      },
      {
        element: '#contactFilter',
        title: 'Filter and Search',
        intro:
          'Use <strong>filters and search criteria</strong> such as First Name, Last Name, Type, Country, Employer and Tags.<br><br>You can <strong>apply, reset or save</strong> your search configuration.',
        position: 'top',
      },
      {
        element: '#allContacts',
        title: 'Contacts List',
        intro:
          'This table displays all <strong>contacts associated with the portfolio company</strong>.<br><br>You can quickly review the people involved in the investment.',
        position: 'top',
      },
      {
        element: '#actionsContact',
        title: 'Contact Actions',
        intro:
          'Use these <strong>action buttons</strong> to <strong>edit, delete, or view the audit history</strong> of contacts depending on your access rights.',
        position: 'top',
      },
      //Stakeholders
      {
        element: '#stakeholdersWindow',
        title: 'Stakeholders Tab',
        intro:
          'The <strong>Stakeholders</strong> section displays all <strong>external parties involved with the portfolio company</strong>.<br><br>This may include <strong>consultants, legal advisors, auditors, partners and other strategic actors</strong> linked to the investment.',
        position: 'top',
      },
      {
        element: '#addStakeholderBtn',
        title: 'Add Stakeholder',
        intro:
          'Click here to <strong>add a new stakeholder</strong> linked to the portfolio company.<br><br>This helps track all <strong>external contributors and partners</strong> involved in the investment.',
        position: 'left',
      },

      // Related Deals
      {
        element: '#relatedDealTab',
        title: 'Related Deals Tab',
        intro:
          'The <strong>Related Deals</strong> tab displays all <strong>other investments associated with the same company</strong>.<br><br>This helps you track the <strong>investment history</strong> of the company.',
        position: 'top',
      },
      {
        element: '#RelatedDeals',
        title: 'Related Investments',
        intro:
          'This section lists all <strong>investment deals created with this portfolio company</strong>.<br><br>It provides a complete view of the <strong>investment relationship over time</strong>.',
        position: 'top',
      },
      {
        element: '#Followon',
        title: 'Follow-on Investments',
        intro:
          '<strong>Follow-on investments</strong> represent additional funding rounds made after the initial investment.<br><br>This allows you to track how the investment <strong>evolves and grows within the portfolio</strong>.',
        position: 'top',
      },
      //shareholder
      {
        element: '#shareholderSection',
        title: 'Shareholders and Governance',
        intro:
          'This section allows you to manage the <strong>capitalization structure of the portfolio company</strong>.<br><br>You can track <strong>shareholders, ownership percentages, governance roles and historical changes</strong> over time.',
        position: 'top',
      },
      {
        element: '#shareholderModeToggle',
        title: 'View Mode Switch',
        intro:
          'Use these buttons to switch between <strong>Shareholders View</strong> and <strong>Documents View</strong>.<br><br>This allows you to manage both the <strong>capitalization data</strong> and the <strong>supporting governance documents</strong>.',
        position: 'bottom',
      },
      {
        element: '#shareholdingStatsSection',
        title: 'Capitalization Overview',
        intro:
          'This section displays the <strong>main capitalization indicators</strong> of the portfolio company.<br><br>It includes <strong>share capital, total number of shares, nominal value and remaining shares</strong>.',
        position: 'top',
      },
      {
        element: '#editStatsButton',
        title: 'Edit Capitalization Parameters',
        intro:
          'Click here to update <strong>capitalization parameters</strong> such as the total number of shares or board seats.',
        position: 'left',
      },
      {
        element: '#addShareholderButton',
        title: 'Add Shareholder',
        intro:
          'Use this button to <strong>add a new shareholder</strong> to the portfolio company.<br><br>You can define ownership percentage, number of shares and related information.',
        position: 'left',
      },
      {
        element: '#historyFilterButton',
        title: 'Shareholding History',
        intro:
          'Click here to activate the <strong>historical view</strong>.<br><br>You can display the <strong>shareholder structure at any past date</strong> to track the evolution of the capitalization.',
        position: 'bottom',
      },
      {
        element: '#exportShareholders',
        title: 'Export Capitalization Table',
        intro:
          'Click here to <strong>export the capitalization table</strong> into an Excel file.<br><br>This allows you to share or analyze the ownership structure externally.',
        position: 'left',
      },
      {
        element: '#dateSelector',
        title: 'Historical Date Selector',
        intro:
          'Select a specific <strong>historical date</strong> to display the shareholder structure at that moment.<br><br>The system automatically retrieves the <strong>latest valid capitalization record</strong> before the selected date.',
        position: 'top',
      },
      {
        element: '#shareholderTreeTable',
        title: 'Shareholders Table',
        intro:
          'This table displays the <strong>shareholder structure of the portfolio company</strong>.<br><br>It includes ownership information such as <strong>number of shares, percentage and roles</strong>.',
        position: 'top',
      },
      {
        element: '#shareholderActions',
        title: 'Shareholder Actions',
        intro:
          'Use these actions to <strong>edit, delete, or view the revision history</strong> of each shareholder entry depending on your access rights.',
        position: 'left',
      },
      //Affiliates
      {
        element: '#affiliatesSection',
        title: 'Affiliates Section',
        intro:
          'This section allows you to manage the <strong>affiliated entities of the portfolio company</strong>.<br><br>It helps track the <strong>group structure, subsidiaries and related companies</strong> connected to the investment.',
        position: 'top',
      },
      {
        element: '#affiliateToolbar',
        title: 'Affiliates View Options',
        intro:
          'Use these controls to switch between the <strong>Affiliates list</strong> and the <strong>documents related to those entities</strong>.<br><br>This helps manage both <strong>structural information and supporting files</strong>.',
        position: 'bottom',
      },
      {
        element: '#addAffiliateButton',
        title: 'Add Affiliate',
        intro:
          'Click here to <strong>add a new affiliated entity</strong> to the portfolio company.<br><br>This allows you to document the <strong>corporate group structure</strong>.',
        position: 'top',
      },
      {
        element: '#affiliatesTable',
        title: 'Affiliates Table',
        intro:
          'This table lists all <strong>affiliate entities linked to the portfolio company</strong>.<br><br>Each row displays the <strong>key information about subsidiaries or related companies</strong>.',
        position: 'top',
      },
      {
        element: '#affiliateActionButtons',
        title: 'Affiliate Actions',
        intro:
          'Use these actions to <strong>edit, remove, or review the history</strong> of an affiliate entry depending on your permissions.',
        position: 'left',
      }, //governance
      {
        element: '#Governance',
        title: 'Governance',
        intro:
          'This section allows you to manage the <strong>governance structure of the portfolio company</strong>.<br><br>You can add <strong>auditors, board members, and governance participants</strong> either from existing contacts or by creating a new company.',
        position: 'top',
      },
      {
        element: '#governanceHistoryButton',
        title: 'Governance History',
        intro:
          'Click here to review the <strong>historical changes</strong> made to the governance structure.<br><br>This helps track how the <strong>board composition and governance roles</strong> evolved over time.',
        position: 'bottom',
      },
      {
        element: '#governanceCommitteeSection',
        title: 'Governance Committees',
        intro:
          'Each section represents a <strong>governance committee</strong> of the portfolio company.<br><br>You can manage the <strong>members and responsibilities</strong> of each committee.',
        position: 'top',
      },
      {
        element: '#addCommitteeMemberButton',
        title: 'Add Committee Member',
        intro:
          'Click here to <strong>add a new member</strong> to the selected governance committee.<br><br>This helps maintain the <strong>organizational structure of decision-making bodies</strong>.',
        position: 'left',
      },
      {
        element: '#governanceSaveButton',
        title: 'Save Governance Changes',
        intro:
          'Click <strong>Save</strong> to apply updates made to the governance structure.<br><br>This records all modifications to the <strong>portfolio company governance data</strong>.',
        position: 'top',
      },

      // Documents
      {
        element: '#documentsWelcome',
        title: 'Documents',
        intro:
          'In the Documents section, you can <strong>upload and manage supporting files</strong> related to the portfolio company.<br><br>This may include <strong>legal agreements, reports, capitalization tables, and governance documents</strong>.',
        position: 'left',
      },
      {
        element: '#addDocument',
        title: 'Add Document',
        intro:
          'Click here to <strong>upload a new document</strong> to the portfolio record.<br><br>This allows you to store and organize <strong>important investment files</strong>.',
        position: 'top',
      },
      {
        element: '#documentsFilterButton',
        title: 'Search & Filter',
        intro:
          'Use filters to <strong>quickly find documents</strong> based on category, date, document type or related entity.',
        position: 'top',
      },
      {
        element: '#allDocuments',
        title: 'Documents List',
        intro:
          'This section displays <strong>all uploaded documents</strong> associated with the portfolio company.<br><br>You can use the search bar to locate specific files.',
        position: 'top',
      },
      {
        element: '#documentsActions',
        title: 'Document Actions',
        intro:
          'Use these actions to <strong>view, edit, audit, download, or delete documents</strong> depending on your access rights.',
        position: 'left',
      },

      //coInvestors
      {
        element: '#coInvestorsWelcome',
        title: 'Co-Investors',
        intro:
          'This section allows you to manage <strong>co-investors involved in the portfolio investment</strong>.<br><br>You can track investors who participated in the same investment round.',
        position: 'top',
      },
      {
        element: '#addCoInvestorButton',
        title: 'Add Co-Investor',
        intro: 'Click here to <strong>add a new co-investor</strong> and define their participation in the investment.',
        position: 'bottom',
      },
      {
        element: '#coInvestorsSearch',
        title: 'Search Co-Investors',
        intro:
          'Use the search bar to <strong>quickly find co-investors</strong> using relevant information such as name or organization.',
        position: 'bottom',
      },
      {
        element: '#coInvestorsTable',
        title: 'Co-Investors List',
        intro:
          'This table displays all <strong>co-investors participating in the portfolio investment</strong> along with their key information.',
        position: 'top',
      },
      {
        element: '#coInvestorActions',
        title: 'Co-Investor Actions',
        intro:
          'Use these actions to <strong>edit, delete, or review the history</strong> of each co-investor entry depending on your permissions.',
        position: 'left',
      },
      //phasehistory
      {
        element: '#phaseHistorySection',
        title: 'Phase History',
        intro:
          'This section shows the <strong>historical progression of the investment</strong> through its different lifecycle phases.<br><br>It helps you track how the company moved from <strong>pipeline evaluation to portfolio management</strong>.',
        position: 'top',
      },
      {
        element: '#ongoingRequestsSection',
        title: 'Ongoing Requests',
        intro:
          'This section displays <strong>pending workflow requests</strong> related to the portfolio company.<br><br>These requests represent <strong>actions awaiting validation or approval</strong>.',
        position: 'top',
      },
      {
        element: '#workflowDetailsTable',
        title: 'Requests Table',
        intro:
          'This table lists the <strong>details of each workflow request</strong> including status, submission date and applicant.',
        position: 'top',
      },
      {
        element: '#workflowDetailsInfoBtn',
        title: 'Request Details',
        intro:
          'Click here to open the <strong>request details</strong> and review the <strong>validation history and related information</strong>.',
        position: 'left',
      },
      {
        element: '#validatedRequestsSection',
        title: 'Validated Requests',
        intro:
          'This section displays all <strong>approved and completed workflow requests</strong> related to the investment.',
        position: 'top',
      },

      //capitalization
      {
        element: '#CapitlizationTable',
        title: 'Capitalization Tables',
        intro:
          'This section allows you to manage <strong>capitalization tables</strong> for the portfolio company.<br><br>You can create multiple cap tables for <strong>different subsidiaries or corporate structures</strong>.',
        position: 'top',
      },

      //metrics
      {
        element: '#FilterMetrics',
        title: 'Filter Metrics',
        intro:
          'Use these controls to <strong>filter the displayed metrics</strong>.<br><br>You can view <strong>financial metrics, operating metrics, or impact data</strong>.',
        position: 'top',
      },
      {
        element: '#ClosingDate',
        title: 'Closing Date',
        intro:
          'Define the <strong>fiscal year closing date</strong> of the company.<br><br>This date is used to structure <strong>financial reporting periods</strong>.',
        position: 'top',
      },
      {
        element: '#Currencyexchange',
        title: 'Currency Conversion',
        intro:
          'Convert monetary indicators into <strong>Fund Currency or Local Currency</strong> using the <strong>latest applicable exchange rate</strong>.',
        position: 'top',
      },

      //Team
      {
        element: '#Team',
        title: 'Portfolio Team',
        intro:
          'This section allows you to assign <strong>users responsible for managing the portfolio company</strong>.<br><br>Each member can have specific <strong>roles and responsibilities</strong>.',
        position: 'top',
      },
      {
        element: '#teamGroupSection',
        title: 'Team Groups',
        intro:
          'Each section represents a <strong>team group</strong>.<br><br>You can manage <strong>roles and assignments</strong> within each group.',
        position: 'top',
      },
      {
        element: '#teamRevision',
        title: 'Team History',
        intro: 'This section displays the <strong>historical changes made to the team allocation</strong>.',
        position: 'top',
      },
      {
        element: '#saveTeamBtn',
        title: 'Save Team',
        intro: 'Click here to <strong>save all modifications</strong> made to the portfolio team configuration.',
        position: 'top',
      },

      //checklists
      {
        element: '#checklistList',
        title: 'Investment Checklists',
        intro:
          'Here you can view the <strong>checklists associated with this investment</strong>.<br><br>Select one to review or complete it.',
        position: 'top',
      },
      {
        element: '#editChecklistBtn',
        title: 'Edit Checklist',
        intro: 'Click this button to <strong>open and complete the selected checklist</strong>.',
        position: 'top',
      },

      //exit
      {
        element: '#exitOutlookSection',
        title: 'Exit Outlook',
        intro:
          'This section defines the <strong>exit strategy for the portfolio investment</strong>.<br><br>It helps plan the potential <strong>divestment of the company</strong>.',
        position: 'top',
      },
      {
        element: '#exitScenarioSection',
        title: 'Exit Scenarios',
        intro:
          'Define potential <strong>exit scenarios</strong> including rationale, probability and projected <strong>IRR at exit</strong>.',
        position: 'top',
      },
      {
        element: '#exitAddButtonSection',
        title: 'Add Exit Scenario',
        intro: 'Click here to <strong>add a new exit scenario</strong> to the exit analysis table.',
        position: 'left',
      },
      {
        element: '#exitStrategySection',
        title: 'Exit Preparation',
        intro:
          'Define the <strong>exit types, potential acquirers, completed actions and next steps</strong> to prepare the portfolio exit.',
        position: 'left',
      },
      {
        element: '#exitFooterSection',
        title: 'Save Exit Outlook',
        intro:
          'Click <strong>Save</strong> to store the exit outlook configuration or <strong>Cancel</strong> to discard changes.',
        position: 'top',
      },

      //exitTerms
      {
        element: '#exitTermsSection',
        title: 'Exit Terms',
        intro:
          'This section defines the <strong>exit terms of the investment</strong> including exit type, taxes and financial conditions.',
        position: 'top',
      },
      {
        element: '#exitTermSection',
        title: 'Exit Characteristics',
        intro:
          'Define the <strong>exit structure</strong> including type, withholding taxes and specific exit conditions.',
        position: 'top',
      },
      {
        element: '#exitMultiplesSection',
        title: 'Multiples at Exit',
        intro:
          'Specify the <strong>financial multiples expected at exit</strong> in order to evaluate the investment performance.',
        position: 'top',
      },

      //metrics summary
      {
        element: '#metricsSummaryWelcome',
        title: 'Metrics Summary',
        intro:
          'This section provides a <strong>summary of key portfolio metrics</strong>.<br><br>It allows quick comparison between <strong>entry values and current performance</strong>.',
        position: 'top',
      },
      {
        element: '#metricsCategoryFilter',
        title: 'Metric Categories',
        intro:
          'Use these buttons to <strong>filter metrics by category</strong> and focus on specific performance indicators.',
        position: 'left',
      },
      {
        element: '#metricsSummaryTable',
        title: 'Key Metrics Table',
        intro:
          'This table displays <strong>metrics at entry, current values and growth evolution</strong> to assess the investment performance.',
        position: 'top',
      },
      {
        element: '#exitRevisionSection',
        title: 'Revision History',
        intro: 'View the <strong>history of modifications</strong> applied to the exit configuration.',
        position: 'top',
      },
      {
        element: '#exitTermFooter',
        title: 'Save Exit Terms',
        intro:
          'Click <strong>Save</strong> to store the exit terms or <strong>Cancel</strong> to discard the modifications.',
        position: 'top',
      },
      //investments and cashFlow
      {
        element: '#cashflowWelcome',
        title: 'Transactions',
        intro: 'Here you can create, track, and manage investment transactions.',
        position: 'top',
      },
      {
        element: '#addCashflow',
        title: 'Add Transaction',
        intro: 'Click here to create a new transaction.',
        position: 'top',
      },
      {
        element: '#transactionSpeedDial',
        title: 'Options',
        intro:
          'Access <strong>additional tools</strong><br>Includes <strong>column settings, timeline view, table view, import and export</strong>',
        position: 'left',
      },
      {
        element: '#transactionFilter',
        title: 'Filter Transactions',
        intro: 'Use this section to filter transactions using different criteria.',
        position: 'top',
      },
      {
        element: '#aiInsightBtn',
        title: 'AI Insight',
        intro: 'Click here to generate AI insights based on the current transactions.',
        position: 'left',
      },
      {
        element: '#allCashflows',
        title: 'Transactions List',
        intro:
          'Displays all recorded transactions and their key details.</br>Use the <strong>search bar</strong> to find transactions using relevant details.',
        position: 'top',
      },
      {
        element: '#cashflowActions',
        title: 'Transaction Actions',
        intro: 'Use these options to edit, delete, or view the audit history of a transaction.',
        position: 'top',
      },

      // Workflow
      // Planned Processes
      {
        element: '#plannedProcessesWelcome',
        title: 'Planned Processes',
        intro:
          'Welcome to the <strong>Planned Processes</strong> section.<br><br>' +
          'These workflows follow a <strong>predefined operational sequence</strong> that supports the <strong>management and monitoring of portfolio companies</strong> throughout their lifecycle.',
        position: 'top',
      },
      {
        element: '#allstandworkflow',
        title: 'Workflow List',
        intro:
          'This table lists <strong>all workflow instances</strong> associated with this <strong>portfolio investment</strong>.<br><br>' +
          'You can monitor their <strong>status and current active steps</strong>.',
        position: 'top',
      },
      {
        element: '#pauseProcess',
        title: 'Pause Process',
        intro:
          'Use this action to <strong>temporarily pause</strong> an active workflow.<br><br>' +
          'The process can be resumed later if required.',
        position: 'top',
      },
      {
        element: '#stopProcess',
        title: 'Stop Process',
        intro:
          'Use this option to <strong>permanently stop</strong> a workflow instance.<br><br>' +
          'This action <strong>cannot be undone</strong>.',
        position: 'top',
      },
      {
        element: '#workflowmanagementPlannedProcess',
        title: 'Workflow Details',
        intro:
          'Click here to open the <strong>detailed workflow overview</strong>.<br><br>' +
          'You can review the <strong>process structure and each validation step</strong>.',
        position: 'top',
      },
      {
        element: '#summary',
        title: 'Workflow Summary',
        intro:
          'This section provides a <strong>summary of workflow steps</strong>, required <strong>documents</strong>, and their <strong>validation status</strong>.',
        position: 'top',
      },

      // Exceptional Processes
      {
        element: '#exceptionalProcessWelcome',
        title: 'Exceptional Processes',
        intro:
          'This section allows you to launch <strong>additional workflows</strong> when specific situations require <strong>custom operational processes</strong> outside the standard lifecycle.',
        position: 'top',
      },
      {
        element: '#launchProcessBtn',
        title: 'Launch Process',
        intro: 'Click here to <strong>launch a new workflow process</strong> for this portfolio investment.',
        position: 'top',
      },
      {
        element: '#extraWorkflowTable',
        title: 'Workflow List',
        intro: 'This table displays <strong>all exceptional workflow instances</strong> and their current status.',
        position: 'top',
      },
      {
        element: '#extraPauseProcess',
        title: 'Pause Process',
        intro: 'Click here to <strong>temporarily pause</strong> the selected workflow instance.',
        position: 'top',
      },
      {
        element: '#extraStopProcess',
        title: 'Stop Process',
        intro: 'Click here to <strong>permanently stop</strong> the selected workflow instance.',
        position: 'top',
      },
      {
        element: '#extraWorkflowOverview',
        title: 'Workflow Details',
        intro: 'Open the <strong>detailed workflow view</strong> to manage steps and validations.',
        position: 'top',
      },
      {
        element: '#extraWorkflowSummary',
        title: 'Workflow Summary',
        intro:
          'Preview the <strong>workflow structure</strong> and check the <strong>validation status of required documents</strong>.',
        position: 'top',
      },
      {
        element: '#workflowmanagement',
        title: 'Workflow Management',
        intro: 'Click here to access the <strong>workflow management interface</strong>.',
        position: 'top',
      },

      // Fees
      {
        element: '#feesWelcome',
        title: 'Fees Management',
        intro:
          'This section allows you to manage all <strong>fees related to the portfolio investment</strong>.<br><br>' +
          'You can track <strong>budgets, invoices, and payments</strong> associated with the investment lifecycle.',
        position: 'top',
      },
      {
        element: '#addFeeBtn',
        title: 'Add Fee',
        intro: 'Click here to <strong>create a new fee entry</strong> linked to this portfolio company.',
        position: 'top',
      },
      {
        element: '#feesTable',
        title: 'Fees List',
        intro:
          'This table displays <strong>all registered fees</strong> with their key information and current status.',
        position: 'top',
      },
      {
        element: '#feesSpeedDial',
        title: 'Advanced Options',
        intro:
          'Access <strong>extra actions</strong>.<br><br>' +
          'Use the <strong>column modifier</strong> or <strong>export fees and registers</strong>.',
        position: 'left',
      },
      {
        element: '#feesFilterBtn',
        title: 'Filter Fees',
        intro:
          'Use filters to <strong>refine the list of fees</strong> based on funds, companies, advisors, or classifications.',
        position: 'top',
      },
      {
        element: '#feesActionButtons',
        title: 'Fee Actions',
        intro: 'Use these actions to <strong>edit, delete, or view the revision history</strong> of a fee.',
        position: 'top',
      },

      // Instruments
      {
        element: '#instrumentWelcome',
        title: 'Financial Instruments',
        intro:
          'This section allows you to manage the <strong>financial instruments associated with the portfolio investment</strong>.',
        position: 'top',
      },
      {
        element: '#instrumentAddBtn',
        title: 'Add Instrument',
        intro: 'Click here to <strong>create a new financial instrument</strong> linked to the investment.',
        position: 'left',
      },
      {
        element: '#instrumentTable',
        title: 'Instrument Table',
        intro: 'This table lists all <strong>financial instruments</strong> with their key attributes.',
        position: 'top',
      },
      {
        element: '#instrumentActionButtons',
        title: 'Instrument Actions',
        intro: 'Use these actions to <strong>edit, delete, or review the audit history</strong> of an instrument.',
        position: 'left',
      },
      //valuation
      {
        element: '#valuationSection',
        title: 'Portfolio Valuations',
        intro:
          'This section displays the <strong>financial valuations of the portfolio investment</strong>.<br><br>' +
          'Valuations help monitor <strong>investment performance, value evolution and key financial indicators</strong>.',
        position: 'top',
      },
      {
        element: '#addValuationBtn',
        title: 'Add Valuation',
        intro: 'Click here to <strong>create a new valuation record</strong> for the portfolio company.',
        position: 'left',
      },
      {
        element: '#valuationOptions',
        title: 'Additional Options',
        intro: 'Use this menu to access <strong>additional actions and utilities</strong> related to valuations.',
        position: 'left',
      },
      {
        element: '#valuationAiInsight',
        title: 'AI Insight',
        intro:
          'Generate <strong>AI-powered insights</strong> based on the current valuation data and performance indicators.',
        position: 'left',
      },
      {
        element: '#valuationTable',
        title: 'Valuation Table',
        intro:
          'This table displays the <strong>historical valuation data</strong> including committed capital, fair value, IRR and performance multiples.',
        position: 'top',
      },
      {
        element: '#valuationActions',
        title: 'Valuation Actions',
        intro:
          'Use these actions to <strong>manage valuation entries</strong>.<br><br>' +
          'Depending on your permissions, you can <strong>edit, review history, or access additional options</strong>.',
        position: 'left',
      },
      //position
      {
        element: '#positionSection',
        title: 'Position Overview',
        intro:
          'The <strong>Position</strong> section displays the current <strong>financial position of the investment</strong>.<br><br>' +
          'It summarizes key information such as <strong>amounts, quantities, and portfolio exposure</strong> calculated from recorded transactions.',
        position: 'top',
      },
      {
        element: '#currencyExchangePosition',
        title: 'Currency Selection',
        intro:
          'Use this selector to <strong>change the currency display</strong>.<br><br>' +
          'All position values will automatically be <strong>converted and displayed in the selected currency</strong>.',
        position: 'left',
      },
      {
        element: '#filterPosition',
        title: 'Filter Position',
        intro:
          'Click here to <strong>open the filter panel</strong>.<br><br>' +
          'Filters allow you to narrow the position data by <strong>end date, instrument type, or specific instruments</strong>.',
        position: 'left',
      },
      {
        element: '#filterActionsPosition',
        title: 'Apply Filters',
        intro:
          'Use these buttons to <strong>reset the filters</strong> or <strong>apply the selected criteria</strong> to update the position view.',
        position: 'top',
      },
      {
        element: '#positionFields',
        title: 'Position Details',
        intro:
          'This area displays the <strong>calculated position metrics</strong>.<br><br>' +
          'Values may include <strong>amount invested, current valuation, quantities, and other portfolio indicators</strong>.',
        position: 'top',
      },

      // Committees
      {
        element: '#committeeSection',
        title: 'Committees',
        intro:
          'This section allows you to manage <strong>committees related to the portfolio company</strong>.<br><br>' +
          'Committees support <strong>decision tracking, governance oversight, and meeting management</strong>.',
        position: 'bottom',
      },
      {
        element: '#addCommitteeButton',
        title: 'Add Committee',
        intro: 'Click here to <strong>create and link a new committee</strong> to this portfolio company.',
        position: 'left',
      },
      {
        element: '#committeeFilterButton',
        title: 'Filter Committees',
        intro: 'Use this menu to <strong>filter committees</strong> and refine the displayed results.',
        position: 'bottom',
      },
      {
        element: '#committeeListTable',
        title: 'Committees List',
        intro:
          'This table displays all committees linked to the portfolio company.<br><br>' +
          'You can view details such as <strong>type, date, fund, location, and related investments</strong>.',
        position: 'top',
      },
      {
        element: '#committeeActionsButtons',
        title: 'Committee Actions',
        intro: 'Use these actions to <strong>edit, delete, or review the audit history</strong> of a committee.',
        position: 'left',
      },

      // Follow-ups
      {
        element: '#followUpSection',
        title: 'Follow-Ups',
        intro:
          'This section allows you to manage <strong>follow-ups related to the portfolio investment</strong>.<br><br>' +
          'Follow-ups help track <strong>tasks, decisions, and operational actions</strong>.',
      },
      {
        element: '#addFollowUpBtn',
        title: 'Add Follow-Up',
        intro: 'Use this button to <strong>create a new follow-up</strong> with a description, due date and status.',
      },
      {
        element: '#followUpTable',
        title: 'Follow-Ups List',
        intro: 'This table displays <strong>all existing follow-ups</strong> and their status.',
      },
      {
        element: '#followUpActions',
        title: 'Manage Follow-Ups',
        intro: 'Use these actions to <strong>edit, delete, or review the history</strong> of a follow-up.',
      },
      // Loans
      {
        element: '#loansSectionWelcome',
        title: 'Loans',
        intro:
          'This section displays the <strong>loans related to the portfolio investment</strong>.<br><br>You can review <strong>investor loans and portfolio company loans</strong> with their main financial details.',
        position: 'top',
      },
      {
        element: '#addInvestorLoan',
        title: 'Add Investor Loan',
        intro:
          'Click here to <strong>create a new investor loan</strong>.<br><br>You can define the <strong>amount, rate, duration and repayment settings</strong>.',
        position: 'left',
      },
      {
        element: '#addPortfolioLoan',
        title: 'Add Portfolio Loan',
        intro:
          'Use this button to <strong>add a new portfolio loan</strong> linked to the company.<br><br>This helps track <strong>financing granted to portfolio entities</strong>.',
        position: 'left',
      },
      {
        element: '#loansSpeedDial',
        title: 'Options',
        intro: 'Access <strong>additional tools</strong><br>Includes <strong>import and column settings</strong>',
        position: 'left',
      },
      {
        element: '#allLoans',
        title: 'Loans Table',
        intro:
          'This table displays all <strong>recorded loans</strong> with key information such as <strong>amount, rate, type, duration and total interests</strong>.',
        position: 'top',
      },
      {
        element: '#loansActionButtons',
        title: 'Loan Actions',
        intro:
          'Use these actions to <strong>manage each loan entry</strong>.<br><br>Depending on your permissions, you can <strong>edit the loan, open more options, review audit history or delete it</strong>.',
        position: 'left',
      },
      // Financial Metrics
      {
        element: '#financialMetricsSection',
        title: 'Financial Metrics',
        intro:
          'This section allows you to analyze the <strong>financial performance of the portfolio company</strong>.<br><br>' +
          'You can monitor indicators such as <strong>revenue, profitability, and operational performance</strong>.',
        position: 'bottom',
      },
      {
        element: '#importReviewsButton',
        title: 'Import Reviews',
        intro: 'Import <strong>review data</strong> related to financial performance.',
        position: 'bottom',
      },
      {
        element: '#importExportMetrics',
        title: 'Import / Export Metrics',
        intro: 'Import financial data from external sources or <strong>export the current metrics dataset</strong>.',
        position: 'bottom',
      },
      {
        element: '#metricsCategorySelector',
        title: 'Metric Categories',
        intro:
          'Select the <strong>metric category</strong> you want to display to focus on specific financial indicators.',
        position: 'bottom',
      },
      {
        element: '#closingDateMetrics',
        title: 'Closing Date',
        intro: 'Define the <strong>fiscal closing date</strong> used for financial reporting periods.',
        position: 'top',
      },
      {
        element: '#reviewDateSelectorMetrics',
        title: 'Review Date',
        intro: 'Select the <strong>reporting period</strong> you want to analyze.',
        position: 'bottom',
      },
      {
        element: '#speedDialButtonMetrics',
        title: 'Additional Options',
        intro: 'Access <strong>additional utilities and actions</strong> related to financial metrics.',
        position: 'left',
      },
      {
        element: '#aiInsightButtonMertics',
        title: 'AI Insight',
        intro: 'Generate <strong>automated AI insights</strong> based on the financial metrics displayed.',
        position: 'left',
      },
      {
        element: '#filterButtonMetrics',
        title: 'Filter Metrics',
        intro: 'Open the <strong>filter panel</strong> to refine the displayed financial indicators.',
        position: 'left',
      },
      {
        element: '#currencySelector',
        title: 'Currency',
        intro: 'Change the <strong>currency used to display financial values</strong>.',
        position: 'top',
      },
      {
        element: '#metricsAnalysisContentWrapper',
        title: 'AI Analysis Results',
        intro: 'View the <strong>insights generated by AI</strong> based on the selected financial metrics.',
        position: 'left',
      },
      {
        element: '#financialMetricsTable',
        title: 'Financial Metrics Table',
        intro:
          'This table displays <strong>financial indicators across reporting periods</strong>.<br><br>' +
          'You can review and edit values for each period.',
        position: 'top',
      },
      {
        element: '#metricPeriodHeader',
        title: 'Reporting Periods',
        intro: 'Each column represents a <strong>financial reporting period</strong>.',
        position: 'bottom',
      },
      {
        element: '#identifierInputSection',
        title: 'Add Period Identifier',
        intro: 'Create a <strong>new reporting period identifier</strong> to add a new column in the metrics table.',
        position: 'bottom',
      },
      {
        element: '#identifierAdderColumn',
        title: 'Add Reporting Period',
        intro: 'Configure and add a <strong>new reporting period</strong> to the financial metrics table.',
        position: 'left',
      }, // ESG SNAPSHOT
      {
        element: '#esgSnapshotSection',
        title: 'ESG Snapshot',
        intro:
          'This section centralizes the <strong>Environmental, Social and Governance (ESG)</strong> information of the <strong>portfolio company</strong>.<br><br>' +
          'It provides an overview of the <strong>sustainability context, ESG indicators, and risk monitoring</strong> associated with the investment.',
        position: 'bottom',
      },
      {
        element: '#projectCompanyField',
        title: 'ESG Project Information',
        intro:
          'Review the <strong>main ESG context of the portfolio company</strong>.<br><br>' +
          'This includes the <strong>company profile, sector, country of operation, investment information and ESG responsible contact</strong>.',
        position: 'bottom',
      },
      {
        element: '#sectorField',
        title: 'Sector',
        intro:
          'Displays the <strong>company sector</strong> used to contextualize the ESG evaluation.<br>' +
          'This value is <strong>automatically retrieved from the company profile</strong>.',
        position: 'bottom',
      },
      {
        element: '#countryField',
        title: 'Country',
        intro:
          'Indicates the <strong>country where the portfolio company operates</strong>, helping define the <strong>regulatory and ESG context</strong>.',
        position: 'bottom',
      },
      {
        element: '#investmentAmountField',
        title: 'Investment Amount',
        intro:
          'Displays the <strong>investment value recorded in the portfolio</strong>.<br><br>' +
          'This information is automatically retrieved from the investment data.',
        position: 'bottom',
      },
      {
        element: '#hseDirectorSelector',
        title: 'HSE Responsible',
        intro:
          'Select the <strong>Health, Safety and Environment responsible person</strong> associated with this portfolio company.',
        position: 'bottom',
      },
      {
        element: '#performanceStandardsSection',
        title: 'Performance Standards',
        intro:
          'Select the <strong>ESG performance standards</strong> applicable to the portfolio company such as <strong>labor conditions, environmental protection, or biodiversity</strong>.',
        position: 'top',
      },
      {
        element: '#sdgSection',
        title: 'Sustainable Development Goals',
        intro:
          'Identify the <strong>UN Sustainable Development Goals (SDGs)</strong> to which this portfolio investment contributes.',
        position: 'top',
      },
      {
        element: '#enhancementsSection',
        title: 'Enhancements / Improvements',
        intro:
          'Track <strong>ESG improvements and initiatives</strong> implemented throughout the <strong>portfolio monitoring lifecycle</strong>.',
        position: 'left',
      },
      {
        element: '#visitHistorySection',
        title: 'ESG Monitoring History',
        intro:
          'Record <strong>ESG monitoring activities</strong> such as <strong>site visits, ESG assessments, due diligence, or questionnaires</strong>.',
        position: 'left',
      },
      {
        element: '#certificationsSection',
        title: 'Certifications',
        intro: 'Manage <strong>ESG certifications</strong> obtained or planned for the portfolio company.',
        position: 'left',
      },
      {
        element: '#riskRatingSection',
        title: 'ESG Risk Rating',
        intro:
          'This section evaluates the <strong>ESG risk profile of the portfolio company</strong>.<br><br>' +
          'It includes <strong>risk categories and scores for Environment, Social and Governance</strong>, combined into a <strong>total ESG score</strong>.',
        position: 'top',
      },
      {
        element: '#incidentsAccidentsSection',
        title: 'Incidents / Accidents',
        intro:
          'Record <strong>incidents, accidents, or ESG-related events</strong> to ensure proper monitoring and traceability.',
        position: 'top',
      },
      {
        element: '#esgFooter',
        title: 'Save Changes',
        intro:
          'Once ESG information is updated, click <strong>Save</strong> to store the changes or <strong>Cancel</strong> to discard them.',
        position: 'top',
      },
      // ESG Action Plan
      {
        element: '#esgActionWelcome',
        title: 'ESG Action Plan',
        intro:
          'This section allows you to manage <strong>ESG action plans</strong> designed to improve the <strong>sustainability performance of the portfolio company</strong>.',
        position: 'top',
      },
      {
        element: '#addESGActionPlan',
        title: 'Add Action Plan',
        intro:
          'Click here to <strong>create a new ESG action plan</strong> to track initiatives, improvements, and sustainability objectives.',
        position: 'bottom',
      },
      {
        element: '#allESGActionPlan',
        title: 'Action Plan Table',
        intro: 'This table lists all <strong>ESG action plans</strong> associated with the portfolio company.',
        position: 'top',
      },
      {
        element: '#esgActionPlan',
        title: 'Action Buttons',
        intro: 'Use these buttons to <strong>edit, delete, or view the audit history</strong> of an ESG action plan.',
        position: 'left',
      },
      // Impact Data
      {
        element: '#impactSectionWelcome',
        title: 'Impact Data',
        intro:
          'This section presents the <strong>impact indicators</strong> used to evaluate the <strong>social, environmental and governance performance</strong> of the portfolio company.',
        position: 'top',
      },
      {
        element: '#addImpactButton',
        title: 'Add Impact Data',
        intro: 'Click <strong>Add Impact</strong> to create a new impact indicator entry.',
        position: 'bottom',
      },

      {
        element: '#impactSortParam',
        title: 'Sort Parameter',
        intro: 'Select a parameter to <strong>sort the impact indicators</strong>.',
        position: 'bottom',
      },
      {
        element: '#impactImportBtn',
        title: 'Import Data',
        intro: 'Import impact data using a <strong>data file</strong>.',
        position: 'bottom',
      },
      {
        element: '#impactFilterBtn',
        title: 'Filter Data',
        intro: 'Open the filter panel to <strong>refine the displayed impact indicators</strong>.',
        position: 'bottom',
      },

      {
        element: '#impactDataTable',
        title: 'Impact Data Table',
        intro: 'This table displays all <strong>impact indicators recorded for the portfolio company</strong>.',
        position: 'top',
      },
      {
        element: '#actionButtonsImpactData',
        title: 'Action Buttons',
        intro: 'Use these buttons to <strong>edit, delete, or review the audit history</strong> of the impact data.',
        position: 'top',
      },
      // Forum
      {
        element: '#forumPostSection',
        title: 'Forum Discussions',
        intro:
          'This section displays <strong>all posts related to the portfolio company</strong>.<br><br>' +
          'Browse discussions, open topics, or create a new post.',
        position: 'top',
      },
      {
        element: '#addForumPostBtn',
        title: 'Add Post',
        intro: 'Use this button to <strong>create a new discussion post</strong>.',
        position: 'left',
      },
      {
        element: '#forumPostsList',
        title: 'Posts List',
        intro: 'Browse the <strong>latest posts shared by users</strong>.',
        position: 'top',
      },
      {
        element: '#openPostDiscussion',
        title: 'Open Discussion',
        intro: 'Click the <strong>post title</strong> to view comments and join the discussion.',
        position: 'top',
      },
      // Post Discussion
      {
        element: '#postContentSection',
        title: 'Discussion View',
        intro:
          'Welcome to the <strong>discussion view</strong>.<br><br>' +
          'Here you can read the post, explore comments and interact with the community.',
        position: 'top',
      },
      {
        element: '#followPostButton',
        title: 'Post Actions',
        intro:
          'Use the <strong>star icon</strong> to follow or unfollow this discussion.<br><br>' +
          'Owners can also manage the post using the options menu.',
        position: 'left',
      },
      {
        element: '#commentFooter',
        title: 'Write a Comment',
        intro: 'Use this area to <strong>write and publish your comment</strong>.',
        position: 'top',
      },
      {
        element: '#commentDocumentUpload',
        title: 'Attach Files',
        intro: 'You can attach <strong>documents or media files</strong> to support your comment.',
        position: 'left',
      },
      {
        element: '#postCommentButton',
        title: 'Post Comment',
        intro: 'Click here to <strong>publish your comment</strong> and participate in the discussion.',
        position: 'top',
      },
      {
        element: '#generalFooter',
        title: 'Finalize',
        intro: 'Click <strong>Save</strong> to apply your changes or <strong>Cancel</strong> to discard them.',
        position: 'top',
      },

      //Receivable
      {
        element: '#addReceivable',
        title: 'Add Receivable',
        intro: 'Click here to <strong>create a new receivable or payable</strong> entry.',
        position: 'left',
      },
      {
        element: '#receivablesTabView',
        title: 'View Mode',
        intro:
          'Switch between <strong>Table view</strong> and <strong>Calendar view</strong><br><strong>Table</strong>: detailed list<br><strong>Calendar</strong>: timeline of payments',
        position: 'bottom',
      },
      {
        element: '#allReceivables',
        title: 'Receivables Table',
        intro:
          'This table lists all <strong>receivable transactions</strong> with amounts, currency, and payment dates.',
        position: 'top',
      },
      {
        element: '#receivableActionButtons',
        title: 'Actions',
        intro:
          'Use these buttons to <strong>edit</strong>, view <strong>audit history</strong>, or <strong>delete</strong> a receivable.',
        position: 'left',
      },
      {
        element: '#receivableCalendar',
        title: 'Calendar View',
        intro: 'View receivables in a <strong>calendar timeline</strong> based on invoice and payment dates.',
        position: 'top',
      },
      //Receivalble calendar
      {
        element: '#receivableCalendarWelcome',
        title: 'Calendar',
        intro:
          'Welcome to the <strong>Receivables Calendar</strong>. Here you can <strong>track receivables over time</strong>, navigate between dates, and switch views to better understand upcoming payments.',
        position: 'bottom',
      },
      {
        element: '#calendarNavigation',
        title: 'Navigate Dates',
        intro:
          'Use these buttons to move between <strong>previous</strong>, <strong>today</strong>, or <strong>next</strong> dates.',
        position: 'bottom',
      },
      {
        element: '#calendarDateTitle',
        title: 'Current Period',
        intro: 'This shows the <strong>current period</strong> displayed in the calendar.',
        position: 'bottom',
      },
      {
        element: '#calendarViewSelector',
        title: 'Change Calendar View',
        intro: 'Switch between <strong>Month</strong>, <strong>Week</strong>, or <strong>Day</strong> views.',
        position: 'left',
      },
      {
        element: '#calendarView',
        title: 'Receivables Calendar',
        intro: 'Receivables appear here based on their <strong>invoice or payment dates</strong>.',
        position: 'top',
      },
      // alerts & reminders(tab1) : reminders
      {
        element: '#alertsRemindersWelcome',
        title: 'Portfolio Alerts & Reminders',
        intro:
          'This section allows you to manage <strong>reminders</strong> and <strong>alerts</strong> related to the portfolio.</br>' +
          '<strong>Reminders</strong> help you track actions or follow-ups,</br>while <strong>alerts</strong> are generated automatically based on compliance rules.',
        position: 'left',
      },
      {
        element: '#alertsRemindersTabs',
        title: 'Views',
        intro:
          'Here you can switch between <strong>Reminders</strong> and the <strong>Alerts table</strong>. ' +
          '<strong>Reminders</strong> track tasks and important dates, while <strong>Alerts</strong> are generated by compliance monitoring.',
        position: 'top',
      },

      {
        element: '#addAlert',
        title: 'Add Reminder',
        intro: 'Create a <strong>new reminder</strong> linked to this portfolio.',
        position: 'top',
      },

      {
        element: '#TimeFilterButtons',
        title: 'Time Filter',
        intro:
          'Use these options to view <strong>all</strong>, <strong>previous</strong>, or <strong>upcoming reminders</strong>.',
        position: 'top',
      },
      {
        element: '#alertsSpeedDial',
        title: 'Display Options',
        intro:
          'This menu allows you to switch between <strong>table</strong> and <strong>calendar</strong> views, and customize the table columns.',
        position: 'left',
      },
      {
        element: '#remindersTable',
        title: 'Portfolio Reminders',
        intro:
          'This table displays all <strong>reminders</strong> linked to the portfolio, including dates, status, and description.</br>' +
          'Use the <strong>search bar</strong> to quickly find reminders.',
        position: 'top',
      },
      {
        element: '#reminderActions',
        title: 'Reminder Actions',
        intro:
          'From here you can <strong>edit, view history, audit or delete</strong> reminders depending on your permissions.',
        position: 'top',
      },

      // alerts & reminders(tab2) : alerts
      {
        element: '#complianceAlertsWelcome',
        title: 'Portfolio Compliance Alerts',
        intro:
          'Alerts are generated by a <strong>rule engine</strong> when compliance conditions related to the portfolio are triggered.',
        position: 'left',
      },
      {
        element: '#addComplianceAlertBtn',
        title: 'Add Alert',
        intro: 'Create a new <strong>compliance alert</strong> for this portfolio.',
        position: 'top',
      },
      {
        element: '#complianceAlertsTable',
        title: 'Compliance Alerts',
        intro:
          'This table displays all <strong>compliance alerts</strong> generated for this portfolio.</br>' +
          'Use the <strong>search bar</strong> to quickly find alerts.',
        position: 'top',
      },

      {
        element: '#complianceAlertActions',
        title: 'Alert Actions',
        intro: 'From here you can <strong>activate, edit, or delete</strong> alerts depending on your permissions.',
        position: 'top',
      },

      {
        element: '#excel-table',
        title: 'Links',
        intro: 'Connections between this <strong>portfolio</strong> and <strong>other related entities</strong>.',
        position: 'top',
      },
    ],
  },
  teamMemberAssignment: {
    steps: [
      {
        title: 'Welcome To Assign Team Member',
        intro:
          'In this window you can <strong>assign a user to the selected team role</strong>.<br><br>' +
          'Search for a user and confirm the assignment.',
        position: 'top',
      },
      {
        element: '#teamMemberUserSelector',
        title: 'Select User',
        intro: 'Use this field to <strong>search and select a user</strong> to assign to the team role.<br><br>',
        position: 'top',
      },

      {
        element: '#saveTeamMemberBtn',
        title: 'Save Assignment',
        intro: 'Click <strong>Save</strong> to assign the selected user to the team role and apply the changes.',
        position: 'top',
      },
    ],
  },
  addSPV: {
    steps: [
      {
        title: 'Welcome',
        intro: 'this is a tutorial for add SPV module in Quest',
        position: 'top',
      },
      {
        element: '#formaddSPV',
        title: ' SPV Form',
        intro: 'This is the form of add SPV',
        position: 'top',
      },
      {
        element: '#Profile',
        title: ' Profile Fieldset',
        intro: 'This is the fieldset  of profile',
        position: 'top',
      },
      {
        element: '#Banking',
        title: ' Banking Fieldset',
        intro: 'This is the fieldset  of banking',
        position: 'top',
      },
      {
        element: '#addbankAccount',
        title: 'Add Bank Account',
        intro: 'Click here to add bank account',
        position: 'top',
      },
      {
        element: '#KYCdocuments',
        title: ' KYCd Dcuments Fieldset',
        intro: 'This is the fieldset  of KYC documents',
        position: 'top',
      },
      {
        element: '#adddocuments',
        title: 'Add Documents',
        intro: 'Click here to add documents',
        position: 'top',
      },
      {
        element: '#saveaddSPV',
        title: 'Save SPV ',
        intro: 'Click to save the new SPV',
        position: 'top',
      },
    ],
  },
  editSPV: {
    steps: [
      {
        title: 'Welcome',
        intro: 'this is a tutorial for edit SPV module in Quest',
        position: 'top',
      },
      {
        element: '#formaddSPV',
        title: ' SPV Form',
        intro: 'This is the form of edit SPV',
        position: 'top',
      },
      {
        element: '#Profile',
        title: ' Profile Fieldset',
        intro: 'This is the fieldset  of profile',
        position: 'top',
      },
      {
        element: '#Banking',
        title: ' Banking Fieldset',
        intro: 'This is the fieldset  of banking',
        position: 'top',
      },
      {
        element: '#addbankAccount',
        title: 'Add Bank Account',
        intro: 'Click here to add bank account',
        position: 'top',
      },
      {
        element: '#editbankAccount',
        title: 'Edit Bank Account',
        intro: " Here's an easy way to edit a bank acoount",
        position: 'top',
      },
      {
        element: '#deletebankAccount',
        title: 'Delete Bank Account',
        intro: 'Click here to delete bank account',
        position: 'top',
      },

      {
        element: '#KYCdocuments',
        title: ' KYCd Dcuments Fieldset',
        intro: 'This is the fieldset  of KYC documents',
        position: 'top',
      },
      {
        element: '#adddocuments',
        title: 'Add Documents',
        intro: 'Click here to add documents',
        position: 'top',
      },
      {
        element: '#downloadDocument',
        title: 'Download Documents',
        intro: 'Click here to download document',
        position: 'top',
      },
      {
        element: '#deleteDocument',
        title: 'Delete  Document',
        intro: 'Click here to delete document',
        position: 'top',
      },
      {
        element: '#saveaddSPV',
        title: 'Save SPV ',
        intro: 'Click to save the new SPV',
        position: 'top',
      },
    ],
  },
  EditActionPlan: {
    steps: [
      {
        title: 'Welcome To Action Plan',
        intro:
          'Use this form to <strong>create or update an ESG action plan</strong>.<br><br>\
          It allows you to define the action, assign responsibilities, track progress and monitor results.',
        position: 'top',
      },

      {
        element: '#actionPlanCompanySection',
        title: 'Company and Category',
        intro:
          'Select the <strong>company concerned</strong>.<br>\
          Then choose the <strong>action plan category</strong> and the related <strong>performance standard</strong>.',
        position: 'top',
      },

      {
        element: '#actionPlanCorrectiveAction',
        title: 'Recommended Action',
        intro:
          'Describe the <strong>recommended corrective or improvement action</strong>.<br>\
          This explains what needs to be implemented to address the issue.',
        position: 'top',
      },

      {
        element: '#actionPlanSeverity',
        title: 'Priority / Severity',
        intro: 'Define the <strong>severity or priority level</strong> of the action plan.',
        position: 'top',
      },

      {
        element: '#actionPlanResponsibleCategory',
        title: 'Responsible Category',
        intro: 'Select the <strong>type of responsible stakeholder</strong> who will oversee the action plan.',
        position: 'top',
      },

      {
        element: '#actionPlanResponsiblePersons',
        title: 'Responsible Persons',
        intro: 'Assign one or several <strong>responsible persons</strong> who will manage and follow the action.',
        position: 'top',
      },

      {
        element: '#actionPlanDeliverable',
        title: 'Deliverable',
        intro: 'Specify the <strong>expected deliverable or outcome</strong> of the action plan.',
        position: 'top',
      },

      {
        element: '#actionPlanCompletionIndicator',
        title: 'Action Status',
        intro: 'Select the <strong>status of the action plan</strong> to track its progress.',
        position: 'top',
      },

      {
        element: '#actionPlanQuarterProgress',
        title: 'Quarter Progress',
        intro: 'Indicate the <strong>progress achieved during the current quarter</strong>.',
        position: 'top',
      },

      {
        element: '#actionPlanPlannedStartDate',
        title: 'Timeline',
        intro: 'Define the <strong>planned and actual start and completion dates</strong>.',
        position: 'top',
      },

      {
        element: '#actionPlanBenefits',
        title: 'Benefits for the Company',
        intro: 'Describe the <strong>expected benefits or improvements</strong> resulting from this action.',
        position: 'top',
      },

      {
        element: '#actionPlanExpectedCost',
        title: 'Resources and Cost',
        intro: 'Provide the <strong>estimated costs and resources</strong> required to implement the action plan.',
        position: 'top',
      },

      {
        element: '#actionPlanComment',
        title: 'Comments',
        intro: 'Add any <strong>additional comments or explanations</strong> related to the action plan.',
        position: 'top',
      },

      {
        element: '#actionPlanFooter',
        title: 'Action Buttons',
        intro:
          'Use these buttons to <strong>save</strong>, <strong>monitor</strong>, or <strong>cancel</strong> the action plan.',
        position: 'top',
      },
    ],
  },
  addFees: {
    steps: [
      {
        title: 'Welcome To Fee Form',
        intro:
          'Use this form to define all information related to a fee, including its context, financial data, services, documents, and invoicing rules.',
        position: 'top',
      },

      {
        element: '#feesFundNameCompanyInput',
        title: 'Fund & Company',
        intro: 'Select the related Fund and Company. ',
        position: 'bottom',
      },

      {
        element: '#feesFinancialSection',
        title: 'Financial Information',
        intro:
          'Enter the estimated budget and the final approved budget for this fee. These values define the expected and validated financial amounts.',
        position: 'top',
      },

      {
        element: '#feesServiceSection',
        title: 'Service & Categorization',
        intro:
          'Define the advisor, describe the scope of services, and categorize the fee using classification and subtype.',
        position: 'top',
      },

      {
        element: '#feesContractSection',
        title: 'Contract Date',
        intro: 'Specify the contract signing date associated with this fee.',
        position: 'top',
      },

      {
        element: '#feesDescriptionSection',
        title: 'Description',
        intro: 'Provide additional explanation or justification related to this fee.',
        position: 'top',
      },

      {
        element: '#feesDocumentsSection',
        title: 'Supporting Documents',
        intro: 'Upload contracts, invoices, or any supporting files. Maximum file size is 50 MB per document.',
        position: 'top',
      },

      {
        element: '#feesReinvoiceSection',
        title: 'Re-Invoicing Rules',
        intro:
          'Indicate whether this fee should be re-invoiced. If Yes or Partially is selected, you can distribute the amount below.',
        position: 'top',
      },

      {
        element: '#feesPaymentDetailsTable',
        title: 'Distribution Details',
        intro: 'If re-invoicing applies, define how the amount is distributed between providers.',
        position: 'top',
      },
      {
        element: '#feesAddPaymentDetailBtn',
        title: 'Add Distribution Line',
        intro:
          'Click here to add a new distribution line and define how part of the fee amount will be allocated to a provider.',
        position: 'left',
      },
      {
        element: '#feesFooterSection',
        title: 'Finalize',
        intro: 'Use Save to store the fee, Register to manage its history, or Cancel to exit without saving.',
        position: 'top',
      },
    ],
  },
  editFees: {
    steps: [
      {
        title: 'Welcome To Fee Edit',
        intro:
          'Use this form to review and update the existing fee information, including financial data, services, documents, and invoicing rules.',
        position: 'top',
      },

      {
        element: '#feesFundNameCompanyInput',
        title: 'Fund & Company',
        intro: 'Review the related Fund and Company. ',
        position: 'bottom',
      },

      {
        element: '#feesFinancialSection',
        title: 'Financial Information',
        intro:
          'Update the estimated budget and the final approved budget if needed. These values define the expected and validated financial amounts.',
        position: 'top',
      },

      {
        element: '#feesServiceSection',
        title: 'Service & Categorization',
        intro: 'Modify the advisor, scope of services, classification, or subtype if adjustments are required.',
        position: 'top',
      },

      {
        element: '#feesContractSection',
        title: 'Contract Date',
        intro: 'Review or update the contract signing date associated with this fee.',
        position: 'top',
      },

      {
        element: '#feesDescriptionSection',
        title: 'Description',
        intro: 'Adjust the description if additional clarification or updates are needed.',
        position: 'top',
      },

      {
        element: '#feesDocumentsSection',
        title: 'Supporting Documents',
        intro: 'Add or review supporting documents related to this fee. Maximum file size is 50 MB per document.',
        position: 'top',
      },

      {
        element: '#feesReinvoiceSection',
        title: 'Re-Invoicing Rules',
        intro:
          'Update the re-invoicing option if necessary. If Yes or Partially is selected, adjust the distribution details below.',
        position: 'top',
      },

      {
        element: '#feesPaymentDetailsTable',
        title: 'Distribution Details',
        intro: 'Modify how the amount is distributed between providers if re-invoicing applies.',
        position: 'top',
      },

      {
        element: '#feesFooterSection',
        title: 'Finalize Changes',
        intro: 'Use Save to confirm your updates, Register to review history, or Cancel to discard changes.',
        position: 'top',
      },
    ],
  },
  editValuation: {
    steps: [],
  },
  valuecreateplan: {
    steps: [
      {
        title: 'Welcome to Value Creation Plans',
        intro:
          'Manage <strong>value creation plans</strong> for your portfolio companies.<br><br>' +
          'Track initiatives, monitor progress, and drive performance improvements.',
        position: 'top',
      },

      {
        element: '#addESGActionPlan',
        title: 'Add Value Creation Plan',
        intro:
          'Click here to <strong>create a new value creation plan</strong>.<br><br>' +
          'Define actions, objectives, and timelines.',
        position: 'left',
      },

      {
        element: '#esgActionSpeedDial',
        title: 'Display Options',
        intro:
          'Customize how <strong>plan data is displayed</strong>.<br><br>' +
          'Use the <strong>column modifier</strong> to adjust visible information.',
        position: 'left',
      },

      {
        element: '#esgActionFilterButton',
        title: 'Filter Plans',
        intro:
          'Open the <strong>filter panel</strong> to refine the list.<br><br>' +
          'Filter by company, category, or status.',
        position: 'left',
      },

      {
        element: '#allESGActionPlan',
        title: 'Plans List',
        intro:
          'This table displays all <strong>value creation plans</strong>.<br><br>' +
          'Review key data such as <strong>progress, resources, and timelines</strong>.',
        position: 'top',
      },

      {
        element: '#esgActionPlan',
        title: 'Plan Actions',
        intro:
          'Manage each plan using these <strong>actions</strong>.<br><br>' + 'Edit, delete, or access audit history.',
        position: 'left',
      },
    ],
  },
  addsite: {
    steps: [],
  },
  editSite: {
    steps: [],
  },
  addSignature: {
    steps: [
      {
        title: 'Welcome To Signature Form',
        intro: 'Use this form to register a participant signature and approval decisions.',
      },
      {
        element: '#signatureMember',
        title: 'Participant',
        intro: 'Select the participant responsible for the signature.',
      },
      {
        element: '#signatureTitle',
        title: 'Role',
        intro: 'Displays the role or title of the selected participant.',
      },
      {
        element: '#signatureGroupTitle',
        title: 'Group Title',
        intro: 'Indicates the participant title within the group.',
      },
      {
        element: '#signatureComments',
        title: 'Comments',
        intro: 'Add additional remarks related to this signature.',
      },
      {
        element: '#signatureSubjects',
        title: 'Subjects',
        intro: 'Assign signature and approval decisions for each subject.',
      },
      {
        element: '#signatureFooter',
        title: 'Finalize',
        intro: 'Save the signature configuration or cancel the operation.',
      },
    ],
  },

  editsignature: {
    steps: [],
  },
  modifyDashboard: {
    steps: [],
  },

  Instruments: {
    steps: [
      {
        title: 'Welcome to Instrument Management',
        intro:
          'Manage <strong>financial instruments</strong> linked to your portfolio.<br><br>' +
          'Track key details such as type, company, currency, and documentation.',
        position: 'top',
      },

      {
        element: '#instrumentAddBtn',
        title: 'Manage Instruments',
        intro:
          'Click here to <strong>add a new instrument</strong>.<br><br>' +
          'Define its main characteristics and related data.',
        position: 'left',
      },

      {
        element: '#instrumentToolbar',
        title: 'Advanced Options',
        intro:
          'Access <strong>additional actions</strong>.<br><br>' +
          'Use the <strong>column modifier</strong> or perform actions like <strong>exporting data</strong>.',
        position: 'left',
      },

      {
        element: '#instrumentTable',
        title: 'Instrument Table',
        intro:
          'This table displays all <strong>instruments</strong>.<br><br>' +
          'View details such as company, type, currency, and identifiers.',
        position: 'top',
      },

      {
        element: '#instrumentActionButtons',
        title: 'Actions',
        intro:
          'Use these actions to <strong>edit, delete, or view history</strong>.<br><br>' +
          'Manage each instrument easily.',
        position: 'left',
      },
    ],
  },
};
