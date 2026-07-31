export const INTRO_CONFIG_FUND = {
  listFunds: {
    steps: [
      {
        title: 'Welcome to the Fund module',
        intro:
          'Welcome to the <strong>Fund module</strong>.<br><br>A fund is an <strong>investment structure</strong> used to manage money and investments.<br><br>Here you can track <strong>capital, transactions and performance</strong>.',
        position: 'top',
      },
      {
        element: '#addFund',
        title: 'Add Fund',
        intro: 'Click to <strong>create a new fund</strong>.<br><br>Start by entering its main information.',
        position: 'bottom',
      },
      {
        element: '#fundSpeedDial',
        title: 'Actions Menu',
        intro: 'Open this menu to access <strong>extra actions</strong> like export or tools.',
        position: 'left',
      },
      {
        element: '#calendarFund',
        title: 'Select Date',
        intro: 'Pick a <strong>date</strong> to view fund data at a specific moment.',
        position: 'bottom',
      },
      {
        element: '#browseByDate',
        title: 'Browse by Date',
        intro:
          'Search and select a <strong>valuation date</strong>.<br><br>Then click <strong>Run</strong> to apply it.',
        position: 'bottom',
      },
      {
        element: '#runFund',
        title: 'Run',
        intro: 'Click to <strong>refresh data</strong> based on the selected date.',
        position: 'bottom',
      },
      {
        element: '#allFunds',
        title: 'Active Fund List',
        intro: 'This table shows all <strong>active funds</strong>.<br><br>Click or edit to view more details.',
        position: 'top',
      },
      {
        element: '#fundsActionButtons',
        title: 'Commands buttons',
        intro: 'Use these buttons to <strong>edit, delete or view history</strong> of a fund.',
        position: 'left',
      },
    ],
  },
  addFund: {
    steps: [
      {
        title: 'Welcome to the Add Fund module',
        intro:
          'Create a new <strong>investment fund</strong>.<br><br>Fill key information, define strategy and save your fund.',
        position: 'top',
      },
      {
        element: '#profile',
        title: 'Fund Profile',
        intro: 'Enter <strong>main fund details</strong>.<br><br>Includes name, region, structure and key contacts.',
        position: 'top',
      },
      {
        element: '#mainterms',
        title: 'Main Terms',
        intro:
          'Define <strong>investment strategy and governance</strong>.<br><br>Includes policies, key persons and scope.',
        position: 'top',
      },
      {
        element: '#overlapotherfunds',
        title: 'Overlap Other Funds',
        intro: 'Link <strong>related funds</strong>.<br><br>Track overlaps and relationships.',
        position: 'top',
      },
      {
        element: '#fees',
        title: 'Fees & Economics',
        intro: 'Configure <strong>financial terms</strong>.<br><br>Includes fees, carried interest and splits.',
        position: 'top',
      },
      {
        element: '#dates',
        title: 'Fund Dates',
        intro: 'Set <strong>important dates</strong>.<br><br>Closing, commitment and fund duration.',
        position: 'top',
      },
      {
        element: '#save',
        title: 'Save Fund',
        intro: 'Click to <strong>save your fund</strong>.<br><br>Ensure required fields are completed.',
        position: 'top',
      },
    ],
  },
  editfund: {
    steps: [
      {
        title: 'Welcome to Edit Fund',
        intro:
          'This module allows you to <strong>manage the complete fund lifecycle</strong>.<br><br>Access and update <strong>profile, investors, portfolio, performance, documents and operations</strong> across all sections.',
        position: 'top',
      },

      // dashboard
      {
        element: '#fundTabs',
        title: 'Fund Navigation',
        intro:
          'Use these tabs to <strong>navigate across all fund overview sections</strong>.<br><br>Each tab corresponds to a key area such as <strong>profile, investors, portfolio, valuation and reporting</strong>.',
        position: 'bottom',
      },
      {
        element: '#fundSummary',
        title: 'Fund Summary',
        intro:
          'Provides a <strong>high-level overview</strong> of the fund including <strong>description, investment strategy and risk management</strong>.',
        position: 'top',
      },
      {
        element: '#fundSize',
        title: 'Fund Size',
        intro:
          'Displays key <strong>financial indicators</strong> such as <strong>total commitments, invested capital, distributed amounts and portfolio size</strong>.',
        position: 'top',
      },
      {
        element: '#fundAllocation',
        title: 'Allocation',
        intro: 'Shows the <strong>distribution of investments</strong> by <strong>sector and geography</strong>.',
        position: 'top',
      },
      {
        element: '#allocationSwitch',
        title: 'View Switch',
        intro:
          'Use this button to <strong>switch between sector and country allocation</strong>.<br><br>This helps analyze investments from different perspectives.',
        position: 'bottom',
      },
      {
        element: '#fundShareholders',
        title: 'Fund Shareholders',
        intro: 'Visual representation of <strong>investor allocation</strong> within the fund.',
        position: 'top',
      },
      {
        element: '#fundPerformance',
        title: 'Fund Performance',
        intro:
          'Track <strong>fund performance over time</strong> including <strong>Net IRR, Gross IRR, TVPI, DPI and RVPI</strong>.',
        position: 'top',
      },

      // profile
      {
        element: '#fundProfileWelcome',
        title: 'Fund Profile',
        intro:
          'Define the <strong>core identity of the fund</strong> including legal, operational and descriptive information.',
        position: 'top',
      },
      {
        element: '#fundLogo',
        title: 'Fund Logo',
        intro: 'Upload a <strong>visual identity</strong> for the fund.',
        position: 'right',
      },
      {
        element: '#fundIdentity',
        title: 'Fund Identity',
        intro: 'Enter the <strong>fund full name and short name</strong>.<br><br>These are mandatory identifiers.',
        position: 'bottom',
      },
      {
        element: '#fundRegion',
        title: 'Region & Commitments',
        intro: 'Define the <strong>fund region</strong> and review the <strong>total commitments</strong>.',
        position: 'bottom',
      },
      {
        element: '#fundLegal',
        title: 'Legal Information',
        intro: 'Specify <strong>jurisdiction and legal structure</strong> of the fund.',
        position: 'bottom',
      },
      {
        element: '#fundContacts',
        title: 'Fund Stakeholders',
        intro: 'Assign <strong>management company, fund owners and key stakeholders</strong>.',
        position: 'top',
      },
      {
        element: '#fundClassification',
        title: 'Fund Classification',
        intro: 'Define <strong>fund type, status and currency</strong>.',
        position: 'top',
      },
      {
        element: '#fundDescription',
        title: 'Fund Description',
        intro: 'Provide additional <strong>context and descriptive information</strong> about the fund.',
        position: 'top',
      },

      // mainterms
      {
        element: '#mainTermsWelcome',
        title: 'Main Terms',
        intro: 'Define the <strong>investment strategy, governance and operational framework</strong> of the fund.',
        position: 'top',
      },
      {
        element: '#fundKeyPersons',
        title: 'Key Persons',
        intro: 'Identify <strong>key persons</strong> and their <strong>level of involvement</strong>.',
        position: 'bottom',
      },
      {
        element: '#fundComposition',
        title: 'Committees',
        intro: 'Define <strong>AC and IC composition</strong> responsible for governance and investment decisions.',
        position: 'bottom',
      },
      {
        element: '#fundStrategy',
        title: 'Investment Strategy',
        intro: 'Describe <strong>target companies and investment range</strong>.',
        position: 'top',
      },
      {
        element: '#fundRisk',
        title: 'Risk Management',
        intro: 'Define <strong>investment limits and risk policies</strong>.',
        position: 'top',
      },
      {
        element: '#fundPolicies',
        title: 'Policies',
        intro: 'Configure <strong>co-investment and cross-investment rules</strong>.',
        position: 'top',
      },
      {
        element: '#fundFinancials',
        title: 'Fund Expenses',
        intro: 'Define <strong>expenses, follow-on funds and financial structure</strong>.',
        position: 'top',
      },
      {
        element: '#fundObservation',
        title: 'Observations',
        intro: 'Add <strong>additional notes</strong> related to the fund.',
        position: 'top',
      },

      // fees
      {
        element: '#fundFeesWelcome',
        title: 'Fund Fees',
        intro: 'Configure the <strong>fee structure and economic terms</strong> of the fund.',
        position: 'top',
      },
      {
        element: '#feesCommitment',
        title: 'Commitment Fees',
        intro: 'Define <strong>management fees during investment period</strong> and expense caps.',
        position: 'bottom',
      },
      {
        element: '#feesPostCommitment',
        title: 'Post-Investment Fees',
        intro: 'Set <strong>fees after commitment period</strong> and organizational expenses.',
        position: 'bottom',
      },
      {
        element: '#feesStructure',
        title: 'Economic Structure',
        intro: 'Configure <strong>hurdle rate, LP/GP split and broken deal fees</strong>.',
        position: 'top',
      },
      {
        element: '#feesManagement',
        title: 'Carried Interest',
        intro: 'Define <strong>carried interest and share value</strong>.',
        position: 'top',
      },

      // dates
      {
        element: '#fundDateWelcome',
        title: 'Fund Dates',
        intro: 'Manage all <strong>key lifecycle dates</strong> of the fund.',
        position: 'top',
      },
      {
        element: '#datesClosing',
        title: 'Closing Dates',
        intro: 'Set <strong>first and last closing dates</strong>.',
        position: 'bottom',
      },
      {
        element: '#datesCommitment',
        title: 'Commitment Period',
        intro: 'Define <strong>end of commitment period</strong>.',
        position: 'bottom',
      },
      {
        element: '#datesFollowOn',
        title: 'Follow-on Period',
        intro: 'Define <strong>follow-on investment period</strong>.',
        position: 'top',
      },
      {
        element: '#datesTerm',
        title: 'Fund Term',
        intro: 'Define <strong>fund duration and term</strong>.',
        position: 'top',
      },
      {
        element: '#datesInception',
        title: 'Inception',
        intro: 'Define <strong>fund inception and incorporation dates</strong>.',
        position: 'top',
      },
      {
        element: '#datesDerived',
        title: 'Derived Dates',
        intro: 'System-generated <strong>calculated dates</strong>.',
        position: 'top',
      },
      {
        element: '#datesLiquidation',
        title: 'Pre-Liquidation',
        intro: 'Define <strong>pre-liquidation phase</strong>.',
        position: 'top',
      },

      // overlap
      {
        element: '#fundOverlapWelcome',
        title: 'Overlapping Funds',
        intro: 'Manage <strong>overlaps with other funds</strong> to identify conflicts or shared exposure.',
        position: 'top',
      },
      {
        element: '#overlapAdd',
        title: 'Add Overlap',
        intro: 'Add a <strong>new overlapping fund</strong>.',
        position: 'left',
      },
      {
        element: '#overlapList',
        title: 'Overlap Details',
        intro: 'Define the <strong>fund and overlap description</strong>.',
        position: 'top',
      },

      // save (generic)
      {
        element: '#save',
        title: 'Save Changes',
        intro: 'Click here to <strong>save your changes</strong>.',
        position: 'left',
      }, // contacts
      {
        element: '#listContactsWelcome',
        title: 'Contacts',
        intro:
          'This section centralizes <strong>all contacts linked to fund investors</strong>.<br><br>It covers roles such as fundraising, committee members, signatories, monitoring, administration, capital calls, and legal.',
        position: 'top',
      },
      {
        element: '#addContact',
        title: 'Add Contact',
        intro: 'Click here to <strong>add a new contact</strong>.',
        position: 'left',
      },
      {
        element: '#allContacts',
        title: 'Contacts Table',
        intro:
          'This table provides a <strong>complete and structured view of all contacts</strong>.<br><br>Each column represents a specific role or responsibility.',
        position: 'top',
      },
      {
        element: '#contactsSearch',
        title: 'Search',
        intro: 'Use this field to <strong>quickly filter contacts</strong> and find specific entries.',
        position: 'bottom',
      },
      {
        element: '#contactListActionButton',
        title: 'Actions',
        intro:
          'Manage contacts using these actions:<br><br>• <strong>Edit</strong> contact<br>• <strong>Delete</strong> contact<br>• <strong>View history</strong> (if enabled)',
        position: 'left',
      },
      //team
      {
        element: '#teamSectionWelcome',
        title: 'Team',
        intro:
          'Manage the <strong>fund team structure</strong>.<br><br>Assign members to different roles and ensure proper responsibility distribution.',
        position: 'top',
      },
      {
        element: '#Team',
        title: 'Team Structure',
        intro:
          'The team is organized into <strong>roles grouped by categories</strong>.<br><br>Each section represents a specific responsibility within the fund.',
        position: 'top',
      },
      {
        element: '#teamGroupSection',
        title: 'Roles',
        intro: 'Each section represents a <strong>specific role</strong> within the fund team.',
        position: 'top',
      },
      {
        element: '#addMemberTeam',
        title: 'Add Member',
        intro: 'Click here to <strong>add or assign a member</strong> to this role.',
        position: 'right',
      },
      {
        element: '#memberNameContainer',
        title: 'Assigned Members',
        intro:
          'Here you can see all <strong>assigned members</strong> for each role.<br><br>You can remove members if needed.',
        position: 'top',
      },
      {
        element: '#teamRevision',
        title: 'Team Revisions',
        intro: 'Access the <strong>history of team changes</strong> to track updates over time.',
        position: 'top',
      },
      {
        element: '#saveTeamBtn',
        title: 'Save Team',
        intro: 'Click here to <strong>save your team configuration</strong>.',
        position: 'left',
      },
      // shareholder list
      {
        element: '#fundShareholderListWelcome',
        title: 'Investors',
        intro:
          'Manage <strong>investor subscriptions</strong> within the fund.<br><br>Track commitments and visualize investor distribution.',
        position: 'top',
      },
      {
        element: '#addShareholderBtn',
        title: 'Add Investor',
        intro: 'Click here to <strong>add a new investor subscription</strong>.',
        position: 'left',
      },
      {
        element: '#shareholderRunFilter',
        title: 'Run Simulation',
        intro: 'Click here to <strong>apply the selected date</strong> and update investor data.',
        position: 'left',
      },
      {
        element: '#shareholderSearch',
        title: 'Search',
        intro: 'Search and filter <strong>investors</strong> in the table.',
        position: 'bottom',
      },
      {
        element: '#shareholderTable',
        title: 'Investors Table',
        intro: 'View all <strong>subscriptions and financial indicators</strong> (commitment, DPI, RVPI, TVPI).',
        position: 'top',
      },
      {
        element: '#shareholderChart',
        title: 'Investor Distribution',
        intro: 'This chart shows the <strong>distribution of investors</strong> within the fund.',
        position: 'left',
      },
      // release
      {
        element: '#fundLiberationWelcome',
        title: 'Release',
        intro:
          'Manage and analyze <strong>investor release data</strong>.<br><br>Track values, apply filters, and monitor sub-fund indicators.',
        position: 'top',
      },
      {
        element: '#liberationControls',
        title: 'Release Controls',
        intro:
          'Use these controls to <strong>select a date</strong>, <strong>run calculations</strong>, and manage <strong>automatic release updates</strong>.',
        position: 'left',
      },
      {
        element: '#liberationOptions',
        title: 'Options',
        intro:
          'Access additional features such as <strong>column customization</strong> and <strong>exporting release data</strong>.',
        position: 'left',
      },
      {
        element: '#allLiberations',
        title: 'Release Table',
        intro: 'View <strong>all release data</strong> including totals and calculated indicators.',
        position: 'top',
      },
      // notice
      {
        element: '#noticeWelcome',
        title: 'Notice',
        intro: 'Manage <strong>investor notices</strong> related to the fund.',
        position: 'bottom',
      },
      {
        element: '#addNoticeBtn',
        title: 'Add Notice',
        intro: 'Click here to <strong>create a new notice</strong> for investors.',
        position: 'left',
      },
      {
        element: '#importNoticeBtn',
        title: 'Import Notices',
        intro: 'Use this button to Upload and <strong>import notices</strong>.',
        position: 'left',
      },
      {
        element: '#noticeReportBtn',
        title: 'Notice Report',
        intro: 'Generate and view <strong>reports related to notices</strong>.',
        position: 'left',
      },
      {
        element: '#noticeTable',
        title: 'Notices List',
        intro: 'View all <strong>notices with their details</strong> such as subject, issue date, and due date.',
        position: 'top',
      },
      {
        element: '#noticeActions',
        title: 'Actions',
        intro: 'Edit, download, view history, or <strong>delete notices</strong>.',
        position: 'left',
      },
      // Capital Calls & Distributions
      {
        element: '#capitalCallsWelcome',
        title: 'Capital Calls & Distributions',
        intro:
          'Manage <strong>capital calls and distributions</strong> for investors.<br><br>Track cash flows, analyze data, and perform operations.',
        position: 'top',
      },
      {
        element: '#addCapitalCallBtn',
        title: 'Add Entry',
        intro: 'Click here to <strong>add and manage a new capital call or distribution</strong>.',
        position: 'left',
      },
      {
        element: '#capitalCallSpeedDial',
        title: 'Options',
        intro: 'Access features like <strong>column customization</strong> and <strong>data import</strong>.',
        position: 'left',
      },
      {
        element: '#capitalCallFilter',
        title: 'Filter',
        intro: 'Filter data by <strong>fund, investor, date, and cash flow type</strong>.',
        position: 'left',
      },
      {
        element: '#capitalCallAiBtn',
        title: 'AI Insight',
        intro: 'Get <strong>AI-powered analysis</strong> for capital calls and distributions.',
        position: 'left',
      },
      {
        element: '#capitalCallTable',
        title: 'Entries List',
        intro: 'View all <strong>capital calls and distributions</strong> with detailed information.',
        position: 'top',
      },
      {
        element: '#capitalCallActions',
        title: 'Actions',
        intro: 'Edit, audit, or <strong>delete entries</strong> based on your permissions.',
        position: 'left',
      },
      //Drawdowns & Distributions
      {
        element: '#globalNoticeDrawDownWelcome',
        title: 'Drawdowns & Distributions',
        intro:
          'This section displays all <strong>drawdowns and distributions</strong> linked to investors, with a global view of transactions and allocations.',
        position: 'top',
      },
      {
        element: '#noticeAddDrawdownBtn',
        title: 'Add Drawdown / Distribution',
        intro: 'Click here to <strong>create a new transaction</strong> for investors.',
        position: 'left',
      },
      {
        element: '#globalNoticeExportBtn',
        title: 'Export',
        intro: 'Use this button to <strong>export the current data</strong>.',
        position: 'left',
      },
      {
        element: '#globalNoticeFilterBtn',
        title: 'Filter',
        intro: 'Open the filter panel to <strong>refine data by date</strong>.',
        position: 'left',
      },
      {
        element: '#globalNoticeFilterSidebar',
        title: 'Filter Panel',
        intro: 'Define a <strong>date range</strong> and apply filters to display relevant transactions.',
        position: 'left',
      },
      {
        element: '#noticeDetailsTableWrapper',
        title: 'Drawdowns & Distributions Table',
        intro:
          'This table shows <strong>investors, allocations, transactions, and calculated metrics</strong> for each notice.',
        position: 'left',
      },
      {
        element: '#noticeTotalsRow',
        title: 'Totals',
        intro: 'This row summarizes the <strong>total values</strong> across all investors and transactions.',
        position: 'top',
      },
      // Investor Cashflow Schedule
      {
        element: '#investorCashflowScheduleWelcome',
        title: 'Investor Cashflow Schedule',
        intro:
          'This section provides a detailed view of <strong>cashflows and performance metrics</strong> over time for the selected fund.',
        position: 'top',
      },
      {
        element: '#investorCashflowScheduleExportButton',
        title: 'Export',
        intro: 'Export the <strong>cashflow schedule data</strong>.',
        position: 'left',
      },
      {
        element: '#investorCashflowScheduleFilterButton',
        title: 'Filter',
        intro: 'Open the panel to <strong>filter by fund and date range</strong>.',
        position: 'left',
      },

      {
        element: '#investorCashflowScheduleList',
        title: 'Cashflow Table',
        intro:
          'This table shows <strong>contributions, distributions, NAV, IRR, and key metrics</strong> for each period.',
        position: 'top',
      },
      //Management Fees
      {
        element: '#managementFeesWelcome',
        title: 'Management Fees',
        intro:
          'This section provides a structured view of <strong>management fees per investor</strong> across selected years.',
        position: 'top',
      },
      {
        element: '#managementFeesSimulationPerYear',
        title: 'Simulation per Year',
        intro: 'Click here to <strong>configure and simulate management fees</strong> by year.',
        position: 'left',
      },
      {
        element: '#managementFeesYear',
        title: 'Year Selection',
        intro: 'Select one or multiple <strong>years</strong> to display corresponding management fees.',
        position: 'top',
      },
      {
        element: '#managementFeesYearFilter',
        title: 'Year Filter',
        intro: 'Use this field to <strong>search and select years</strong> to include in the table.',
        position: 'top',
      },
      {
        element: '#managementFeesTable',
        title: 'Management Fees Table',
        intro: 'This table shows <strong>fees, rates, and amounts</strong> per investor and per year.',
        position: 'top',
      },
      {
        element: '#managementFeesTotalsRow',
        title: 'Totals',
        intro: 'This row summarizes the <strong>total fees</strong> across all investors and years.',
        position: 'top',
      },
      // valuations
      {
        element: '#valuationSection',
        title: 'Fund Valuations',
        intro:
          'This section displays the <strong>financial valuations of the fund</strong><br><br>' +
          'It allows you to track <strong>fund performance, value evolution and key financial indicators</strong>',
        position: 'top',
      },
      {
        element: '#addValuationBtn',
        title: 'Add Valuation',
        intro:
          'Click here to <strong>add a new valuation</strong> for the fund<br>' +
          'Each valuation represents the fund value at a <strong>specific date</strong>',
        position: 'left',
      },
      {
        element: '#valuationOptions',
        title: 'Options',
        intro:
          'Access <strong>additional actions</strong> related to valuations<br>' +
          'Switch views or explore more functionalities',
        position: 'left',
      },
      {
        element: '#valuationAiInsight',
        title: 'AI Insight',
        intro:
          'Generate <strong>AI insights</strong> based on fund valuation data<br>' +
          'Helps understand <strong>trends and performance</strong>',
        position: 'left',
      },
      {
        element: '#valuationTable',
        title: 'Valuation Data',
        intro:
          'View the <strong>fund valuation history</strong><br>' +
          'Includes key metrics such as <strong>committed capital, fair value, IRR and multiples</strong>',
        position: 'top',
      },
      {
        element: '#valuationActions',
        title: 'Actions',
        intro:
          'Manage each valuation entry<br>' +
          '<strong>Edit data or access history</strong> depending on your permissions',
        position: 'left',
      },
      //portfolio
      {
        element: '#portfolioWelcomeSection',
        title: 'Fund Portfolio ',
        intro:
          'Welcome to the <strong>Fund Portfolio module</strong><br><br>This page allows you to analyze <strong>portfolio companies, investments and performance indicators at fund level</strong>',
        position: 'top',
      },
      {
        element: '#portfolioExportBtn',
        title: 'Export',
        intro:
          'Click to <strong>export portfolio data</strong><br>The file will include <strong>portfolio companies and their financial indicators</strong>',
        position: 'left',
      },
      {
        element: '#portfolioList',
        title: 'Portfolio Table',
        intro:
          'View the <strong>portfolio companies</strong> and their <strong>investment and performance data</strong>',
        position: 'top',
      },
      {
        element: '#portfolioActionButton',
        title: 'Row Actions',
        intro:
          'Use these buttons to <strong>edit, view details or access more options</strong> for each portfolio entry',
        position: 'left',
      },
      // investments and cashflows

      {
        element: '#cashflowWelcome',
        title: 'Fund Transactions',
        intro:
          'This section allows you to manage <strong>fund transactions</strong><br>Includes <strong>capital calls, distributions and other cashflows</strong>',
        position: 'top',
      },
      {
        element: '#addCashflow',
        title: 'Add Transaction',
        intro:
          'Click to <strong>create a new fund transaction</strong><br>Used to record <strong>cash movements</strong> within the fund',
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
        title: 'Filter',
        intro:
          'Use filters to <strong>refine transactions</strong><br>Based on <strong>type, date or other criteria</strong>',
        position: 'top',
      },
      {
        element: '#aiInsightBtn',
        title: 'AI Insight',
        intro:
          'Generate <strong>AI insights</strong> based on fund transactions<br>Helps analyze <strong>cashflow trends</strong>',
        position: 'left',
      },
      {
        element: '#allCashflows',
        title: 'Transactions List',
        intro:
          'View all <strong>fund transactions</strong> and their details<br>Use the <strong>search</strong> to quickly find specific entries',
        position: 'top',
      },
      {
        element: '#cashflowActions',
        title: 'Actions',
        intro: 'Manage each transaction<br><strong>Edit, delete or view history</strong>',
        position: 'top',
      },
      // receivables
      {
        element: '#addReceivable',
        title: 'Add Entry',
        intro:
          'Create a new <strong>receivable or payable</strong><br>Used to track <strong>expected or due cashflows</strong>',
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
        title: 'Receivables List',
        intro:
          'This section allows you to manage <strong>fund receivables and payables</strong><br>View all entries with <strong>amounts, currency, status and dates</strong>',
        position: 'top',
      },
      {
        element: '#receivableActionButtons',
        title: 'Actions',
        intro: 'Manage each entry<br><strong>Edit, delete or view history</strong>',
        position: 'left',
      },
      {
        element: '#receivableCalendar',
        title: 'Calendar View',
        intro: 'View receivables over time<br>Based on <strong>payment and due dates</strong>',
        position: 'top',
      },

      // events
      {
        element: '#eventViewTabs',
        title: 'Event Views',
        intro:
          'Switch between different <strong>event views</strong><br>' +
          'Access the <strong>table</strong> or <strong>calendar</strong> to explore events',
        position: 'bottom',
      },
      {
        element: '#addFundRaisingEvent',
        title: 'Add Event',
        intro: 'Create a <strong>new event</strong>',
        position: 'left',
      },
      {
        element: '#eventListWelcome',
        title: 'Events',
        intro:
          'Welcome to the <strong> Fund Events</strong> section<br>' +
          'Here you can <strong>view, filter, and manage all events</strong><br>',
        position: 'top',
      },
      {
        element: '#eventFilterSection',
        title: 'Filter Events',
        intro: 'Easily navigate through your events<br>' + 'Switch between <strong>all, previous, or upcoming</strong>',
        position: 'bottom',
      },
      {
        element: '#eventTableOptions',
        title: 'More Options',
        intro: 'Access additional actions<br>' + 'Like <strong>exporting data</strong> or adjusting your view',
        position: 'left',
      },
      {
        element: '#eventListTable',
        title: 'Event List',
        intro:
          'View all your <strong>events in one place</strong><br>' +
          'Check key details like <strong>dates, location, and participants</strong>',
        position: 'top',
      },
      {
        element: '#eventActionButtons',
        title: 'Event Actions',
        intro:
          'Manage each <strong>event</strong> directly from here<br>' +
          'Use <strong>Edit</strong> or access additional options for further actions',
        position: 'left',
      },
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
      // loans
      {
        element: '#loansSectionWelcome',
        title: 'Fund Loans',
        intro:
          'Manage <strong>loans related to the fund</strong><br>Track <strong>financing, conditions and repayment over time</strong>',
        position: 'top',
      },
      {
        element: '#addInvestorLoan',
        title: 'Add Investor Loan',
        intro:
          'Create a <strong>loan from investors</strong><br>Define <strong>amount, rate, duration and repayment terms</strong>',
        position: 'left',
      },
      {
        element: '#addPortfolioLoan',
        title: 'Add Loan',
        intro: 'Create a <strong>loan linked to the fund</strong><br>Track <strong>fund financing activities</strong>',
        position: 'left',
      },
      {
        element: '#loansSpeedDial',
        title: 'Options',
        intro: 'Access <strong>advanced tools</strong><br>Includes <strong>import and table configuration</strong>',
        position: 'left',
      },
      {
        element: '#allLoans',
        title: 'Loans List',
        intro: 'View all <strong>fund loans</strong><br>Monitor <strong>amounts, rates and lifecycle</strong>',
        position: 'top',
      },
      {
        element: '#loansActionButtons',
        title: 'Actions',
        intro: 'Manage loans<br><strong>edit, delete or review history</strong>',
        position: 'left',
      },

      // documents
      {
        element: '#documentsWelcome',
        title: 'Fund Documents',
        intro:
          'Centralize <strong>all fund documents</strong><br>Store and access <strong>reports, legal files and key materials</strong>',
        position: 'left',
      },
      {
        element: '#addDocument',
        title: 'Add Document',
        intro:
          'Upload a <strong>new document</strong><br>Keep <strong>fund information organized and accessible</strong>',
        position: 'top',
      },
      {
        element: '#documentsFilterButton',
        title: 'Search & Filter',
        intro: 'Quickly <strong>find documents</strong><br>Filter by <strong>type, date or category</strong>',
        position: 'top',
      },
      {
        element: '#allDocuments',
        title: 'Documents List',
        intro: 'Browse all <strong>fund documents</strong><br>Locate files using <strong>search and filters</strong>',
        position: 'top',
      },
      {
        element: '#documentsActions',
        title: 'Actions',
        intro: 'Manage documents<br><strong>view, download, edit or delete</strong>',
        position: 'left',
      },

      // reminders & alerts
      {
        element: '#alertsRemindersWelcome',
        title: 'Fund Reminders & Alerts',
        intro:
          'Track <strong>tasks and notifications</strong><br><strong>Reminders</strong> follow actions, <strong>alerts</strong> signal important events',
        position: 'left',
      },
      {
        element: '#alertsRemindersTabs',
        title: 'Views',
        intro: 'Switch between <strong>reminders and alerts</strong><br>Choose the <strong>appropriate view</strong>',
        position: 'top',
      },
      {
        element: '#addAlert',
        title: 'Add Reminder',
        intro: 'Create a <strong>reminder</strong><br>Ensure <strong>important actions are tracked</strong>',
        position: 'top',
      },
      {
        element: '#TimeFilterButtons',
        title: 'Filter',
        intro: 'Filter by <strong>time period</strong><br>Focus on <strong>relevant reminders</strong>',
        position: 'top',
      },
      {
        element: '#alertsSpeedDial',
        title: 'Options',
        intro: 'Customize display<br>Switch between <strong>table and calendar</strong>',
        position: 'left',
      },
      {
        element: '#remindersTable',
        title: 'Reminders List',
        intro: 'View all <strong>fund reminders</strong><br>Track <strong>status and deadlines</strong>',
        position: 'top',
      },
      {
        element: '#reminderActions',
        title: 'Actions',
        intro: 'Manage reminders<br><strong>edit, delete or review history</strong>',
        position: 'top',
      },

      // compliance alerts
      {
        element: '#complianceAlertsWelcome',
        title: 'Compliance Alerts',
        intro:
          'Monitor <strong>fund compliance</strong><br>Alerts are generated based on <strong>rules and controls</strong>',
        position: 'left',
      },
      {
        element: '#addComplianceAlertBtn',
        title: 'Add Alert',
        intro: 'Create a <strong>manual compliance alert</strong>',
        position: 'top',
      },
      {
        element: '#complianceAlertsTable',
        title: 'Alerts List',
        intro: 'View all <strong>compliance alerts</strong><br>Identify <strong>issues and risks</strong>',
        position: 'top',
      },
      {
        element: '#complianceAlertActions',
        title: 'Actions',
        intro: 'Manage alerts<br><strong>activate, edit or delete</strong>',
        position: 'top',
      },

      // links
      {
        element: '#excel-table',
        title: 'Links',
        intro: 'Explore <strong>related data</strong><br>Understand <strong>connections within the fund</strong>',
        position: 'top',
      },

      // committees
      {
        element: '#committeeSection',
        title: 'Fund Committees',
        intro:
          'Manage <strong>fund committees</strong><br>Access <strong>members, roles, meetings and decisions</strong>',
        position: 'bottom',
      },
      {
        element: '#addCommitteeButton',
        title: 'Add Committee',
        intro: 'Create a <strong>new committee</strong><br>Organize <strong>governance activities</strong>',
        position: 'left',
      },
      {
        element: '#committeeFilterButton',
        title: 'Filter',
        intro: 'Filter <strong>committees</strong><br>Focus on <strong>relevant data</strong>',
        position: 'bottom',
      },
      {
        element: '#committeeListTable',
        title: 'Committees List',
        intro: 'View all <strong>fund committees</strong><br>Access <strong>key information and details</strong>',
        position: 'top',
      },
      {
        element: '#committeeActionsButtons',
        title: 'Actions',
        intro: 'Manage committees<br><strong>edit, delete or review history</strong>',
        position: 'left',
      },
      // follow-ups
      {
        element: '#followUpSection',
        title: 'Fund Follow-Ups',
        intro:
          'This section helps you <strong>track actions from fund activities</strong><br>Ensure <strong>tasks, decisions and commitments are followed and completed</strong>',
        position: 'top',
      },
      {
        element: '#addFollowUpBtn',
        title: 'Add Follow-Up',
        intro:
          'Create a <strong>new follow-up</strong><br>Define <strong>what needs to be done, who is responsible and the deadline</strong>',
        position: 'top',
      },
      {
        element: '#followUpTable',
        title: 'Follow-Ups List',
        intro:
          'View all <strong>follow-ups</strong><br>Monitor <strong>progress, status and upcoming deadlines</strong>',
        position: 'top',
      },
      {
        element: '#followUpActions',
        title: 'Actions',
        intro: 'Manage follow-ups<br><strong>update status, edit details or review history</strong>',
        position: 'top',
      },

      // relations
      {
        element: '#relationsWelcome',
        title: 'Fund Relations',
        intro:
          'This section allows you to <strong>structure relationships around the fund</strong><br>Link the fund with <strong>entities such as investors, partners or companies</strong>',
        position: 'top',
      },
      {
        element: '#addRelationBtn',
        title: 'Add Relation',
        intro:
          'Create a <strong>new relation</strong><br>Define <strong>how the fund is connected to another entity</strong>',
        position: 'left',
      },
      {
        element: '#relationsFilter',
        title: 'Search & Filter',
        intro:
          'Use filters to <strong>quickly find relations</strong><br>Refine by <strong>entity or relation type</strong>',
        position: 'top',
      },
      {
        element: '#relationsTable',
        title: 'Relations List',
        intro: 'View all <strong>fund relations</strong><br>Understand <strong>connections between entities</strong>',
        position: 'top',
      },
      {
        element: '#relationsActions',
        title: 'Actions',
        intro: 'Manage relations<br><strong>edit, delete or review history</strong>',
        position: 'left',
      },
      // forum
      {
        element: '#forumPostSection',
        title: 'Fund Discussions',
        intro:
          'This section allows you to <strong>collaborate around the fund</strong><br>Browse, create and follow <strong>discussions related to activities, decisions or updates</strong>',
        position: 'top',
      },
      {
        element: '#addForumPostBtn',
        title: 'Add Post',
        intro:
          'Create a <strong>new discussion</strong><br>Share <strong>information, questions or updates</strong> with other users',
        position: 'left',
      },
      {
        element: '#forumPostsList',
        title: 'Posts List',
        intro: 'View all <strong>fund discussions</strong><br>Track <strong>latest updates and conversations</strong>',
        position: 'top',
      },
      {
        element: '#openPostDiscussion',
        title: 'Open Discussion',
        intro:
          'Open a post to <strong>view details and comments</strong><br>Participate in the <strong>discussion</strong>',
        position: 'top',
      },

      // discussion
      {
        element: '#postContentSection',
        title: 'Discussion View',
        intro: 'View the <strong>full discussion</strong><br>Includes <strong>post content and all comments</strong>',
        position: 'top',
      },
      {
        element: '#followPostButton',
        title: 'Follow Discussion',
        intro:
          'Follow to receive <strong>updates on this discussion</strong><br>Stay informed on <strong>new comments and changes.</strong><br><br>Access <strong>options</strong> to edit or delete the post.',
        position: 'left',
      },
      {
        element: '#commentFooter',
        title: 'Write Comment',
        intro: 'Add a <strong>comment</strong><br>Contribute to the <strong>discussion</strong>',
        position: 'top',
      },
      {
        element: '#commentDocumentUpload',
        title: 'Attach Files',
        intro: 'Attach <strong>documents or media</strong><br>Support your <strong>comment with files</strong>',
        position: 'left',
      },
      {
        element: '#postCommentButton',
        title: 'Post Comment',
        intro: 'Publish your <strong>comment</strong><br>Make it visible to <strong>all users</strong>',
        position: 'top',
      },
      // fundRaising
      {
        element: '#fundraisingWelcomeSection',
        title: 'Fundraising',
        intro:
          'Welcome to <strong>Fundraising</strong><br>' +
          'Here you can <strong>track and manage fundraising opportunities</strong><br>' +
          'Follow <strong>investor interest and potential commitments</strong>',
        position: 'top',
      },
      {
        element: '#addFundRaising',
        title: 'Add Fundraising',
        intro:
          'Create a <strong>new fundraising opportunity</strong><br>' +
          'Select the <strong>fund, investor, status and amount</strong>',
        position: 'left',
      },
      {
        element: '#speedDialFundRaising',
        title: 'Fundraising Options',
        intro:
          'Access <strong>fundraising table options</strong><br>' +
          '<strong>Export data</strong> or <strong>customize columns</strong>',
        position: 'left',
      },
      {
        element: '#filterFundRaising',
        title: 'Filter Fundraising',
        intro:
          'Easily find fundraising opportunities<br>' +
          'Filter by <strong>fund, investor, status or temperature</strong>',
        position: 'left',
      },
      {
        element: '#allFundRaisings',
        title: 'Fundraising List',
        intro:
          'View all <strong>fundraising opportunities</strong><br>' +
          'See <strong>investors, amounts and status</strong> at a glance',
        position: 'top',
      },
      {
        element: '#CommandsbuttonsFR',
        title: 'Fundraising Actions',
        intro: 'Manage each fundraising opportunity<br>' + '<strong>Edit, delete or view history</strong>',
        position: 'left',
      },
      //activities
      {
        element: '#activitiesWelcomeSection',
        title: 'Fund Activities',
        intro:
          'Welcome to <strong>Fund Activities</strong><br>' +
          'Manage and track all <strong>activities related to your funds</strong>',
        position: 'top',
      },
      {
        element: '#addActivity',
        title: 'Add Activity',
        intro: 'Create a <strong>new activity</strong> related to your fund',
        position: 'top',
      },
      {
        element: '#allActivities',
        title: 'Activities List',
        intro:
          'View all <strong>activities linked to your funds</strong><br>' +
          'Access key information and monitor interactions',
        position: 'top',
      },
      {
        element: '#activitySpeedDial',
        title: 'Table Options',
        intro: 'Access additional options like <strong>exporting data</strong> or customizing the table',
        position: 'left',
      },
      {
        element: '#activityActionButtons',
        title: 'Activity Actions',
        intro: 'Manage each <strong>activity</strong><br>' + 'Edit or access more options as needed',
        position: 'left',
      },
      // statement
      {
        element: '#statementWelcome',
        title: 'Fund Statements',
        intro:
          'Welcome to <strong>Fund Statements</strong><br>' +
          'Manage and track all <strong>financial statements related to your fund</strong>',
        position: 'top',
      },
      {
        element: '#addStatement',
        title: 'Add Statement',
        intro: 'Create a <strong>new financial statement</strong><br>' + 'Add data related to your fund',
        position: 'left',
      },
      {
        element: '#statementTable',
        title: 'Financial Statements',
        intro: 'View all <strong>financial statements</strong><br>' + 'Monitor key financial data across your fund',
        position: 'top',
      },
      {
        element: '#statementActionButton',
        title: 'Statement Actions',
        intro: 'Manage each <strong>statement</strong><br>' + 'Edit, delete, or view history',
        position: 'left',
      },
    ],
  },

  addFundCashflow: {
    steps: [
      {
        title: 'Welcome to the Transaction Management tutorial.',
        intro: 'Here you can create or update a transaction and navigate the main sections of the form.',
        position: 'top',
      },
      {
        element: '#transactionPrincipalSection',
        title: 'Transaction Information',
        intro:
          'This section defines the <strong>context of the transaction</strong>.<br><br>' +
          'Select the <strong>Fund</strong>, <strong>Company</strong>, <strong>Instrument</strong>, and the <strong>Transaction Nature</strong>. ' +
          'These selections determine which financial information will be available in the next section.',
        position: 'top',
      },
      {
        element: '#formaddfundcashflow',
        title: 'Transaction Details',
        intro:
          'Here you can <strong>manage the financial information</strong> of the transaction such as amounts, shares, prices, and other related data.<br><br>' +
          'Some fields may change depending on the selected <strong>transaction type</strong>.',
        position: 'right',
      },
      {
        element: '#transactionPositionSection',
        title: 'Position Impact',
        intro:
          'This section helps you understand how the transaction will <strong>impact the investment position</strong>.<br><br>' +
          'It allows you to review the <strong>position evolution</strong> based on the entered information.',
        position: 'top',
      },
      {
        element: '#saveaddfundcashflow',
        title: 'Save Changes',
        intro:
          'Click here to <strong>save or update</strong> the transaction once all required information is completed.',
        position: 'top',
      },
    ],
  },

  capitalCallsAndDistributions: {
    steps: [
      {
        title: 'Welcome to Capital Calls & Distributions',
        intro:
          'This module allows you to <strong>manage all capital call and distribution operations</strong>.<br><br>' +
          'Track <strong>cash flows, investor operations, and financial movements</strong> in one place.',
        position: 'top',
      },
      {
        element: '#addCapitalCallBtn',
        title: 'Add Operation',
        intro:
          'Create a <strong>new capital call or distribution</strong>.<br><br>' +
          'Define the operation and assign it to the relevant investors.',
        position: 'left',
      },
      {
        element: '#capitalCallSpeedDial',
        title: 'Table Options',
        intro: 'Access additional actions like <strong>exporting data</strong> or customizing the table view.',
        position: 'left',
      },
      {
        element: '#capitalCallFilter',
        title: 'Filters',
        intro:
          'Use filters to <strong>refine your results</strong>.<br><br>' +
          'Search by <strong>fund, investor, date, or cash flow type</strong>.',
        position: 'left',
      },
      {
        element: '#capitalCallTable',
        title: 'Operations List',
        intro:
          'View all <strong>capital calls and distributions</strong>.<br><br>' +
          'Monitor <strong>amounts, dates, and related information</strong> for each operation.',
        position: 'top',
      },
      {
        element: '#capitalCallActions',
        title: 'Operation Actions',
        intro:
          'Manage each <strong>operation</strong>.<br><br>' + 'Edit, delete, or access additional options when needed.',
        position: 'left',
      },
    ],
  },
  manageCapitalCalls: {
    steps: [
      {
        title: 'Welcome To Capital Call Management',
        intro: 'Use this form to <strong>manage capital calls or distributions</strong> for investors.',
        position: 'top',
      },
      {
        element: '#capitalCallInvestor',
        title: 'Investor',
        intro: 'Select the <strong>investor</strong> related to this operation.',
        position: 'bottom',
      },
      {
        element: '#capitalCallType',
        title: 'Cash Flow Type',
        intro: 'Define the <strong>type of cash flow</strong>.',
        position: 'bottom',
      },
      {
        element: '#capitalCallAmount',
        title: 'Amount',
        intro: 'Enter the <strong>amount</strong> of this operation.',
        position: 'bottom',
      },
      {
        element: '#capitalCallDate',
        title: 'Date',
        intro: 'Specify the <strong>date</strong> of the operation.',
        position: 'bottom',
      },
      {
        element: '#capitalCallFooterActions',
        title: 'Actions',
        intro: 'Save or cancel your <strong>changes</strong>.',
        position: 'top',
      },
    ],
  },
  capitalCalls: {
    steps: [
      {
        title: 'Welcome to Capital Calls & Distributions',
        intro:
          'This module allows you to <strong>manage all capital call and distribution operations</strong>.<br><br>' +
          'Track <strong>cash flows, investor operations, and financial movements</strong> in one place.',
        position: 'top',
      },

      {
        element: '#addCapitalCallBtn',
        title: 'Add Operation',
        intro:
          'Create a <strong>new capital call or distribution</strong>.<br><br>' +
          'Define the operation and assign it to the relevant investors.',
        position: 'left',
      },

      {
        element: '#capitalCallFilter',
        title: 'Filters',
        intro:
          'Use filters to <strong>refine your results</strong>.<br><br>' +
          'Search by <strong>fund, investor, date, or cash flow type</strong>.',
        position: 'left',
      },

      {
        element: '#capitalCallSpeedDial',
        title: 'Table Options',
        intro: 'Access additional actions like <strong>exporting data</strong> or customizing the table view.',
        position: 'left',
      },

      {
        element: '#capitalCallTable',
        title: 'Operations List',
        intro:
          'View all <strong>capital calls and distributions</strong>.<br><br>' +
          'Monitor <strong>amounts, dates, and related information</strong> for each operation.',
        position: 'top',
      },

      {
        element: '#capitalCallActions',
        title: 'Operation Actions',
        intro:
          'Manage each <strong>operation</strong>.<br><br>' + 'Edit, delete, or access additional options when needed.',
        position: 'left',
      },
    ],
  },

  transactionList: {
    steps: [
      {
        title: 'Welcome To Fund Transactions',
        intro:
          'This section allows you to manage <strong>fund transactions</strong><br>Includes <strong>capital calls, distributions and other cashflows</strong>',
        position: 'top',
      },
      {
        element: '#addCashflow',
        title: 'Add Transaction',
        intro:
          'Click to <strong>create a new fund transaction</strong><br>Used to record <strong>cash movements</strong> within the fund',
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
        title: 'Filter',
        intro:
          'Use filters to <strong>refine transactions</strong><br>Based on <strong>type, date or other criteria</strong>',
        position: 'top',
      },
      {
        element: '#aiInsightBtn',
        title: 'AI Insight',
        intro:
          'Generate <strong>AI insights</strong> based on fund transactions<br>Helps analyze <strong>cashflow trends</strong>',
        position: 'left',
      },
      {
        element: '#allCashflows',
        title: 'Transactions List',
        intro:
          'View all <strong>fund transactions</strong> and their details<br>Use the <strong>search</strong> to quickly find specific entries',
        position: 'top',
      },
      {
        element: '#cashflowActions',
        title: 'Actions',
        intro: 'Manage each transaction<br><strong>Edit, delete or view history</strong>',
        position: 'top',
      },
    ],
  },
  releaseList: {
    steps: [
      {
        title: 'Welcome To Release',
        intro:
          'Manage and analyze <strong>investor release data</strong>.<br><br>Track values, apply filters, and monitor sub-fund indicators.',
        position: 'top',
      },
      {
        element: '#liberationOptions',
        title: 'Options',
        intro:
          'Access additional features such as <strong>column customization</strong> and <strong>exporting release data</strong>.',
        position: 'left',
      },
      {
        element: '#liberationControls',
        title: 'Release Controls',
        intro:
          'Use these controls to <strong>select a date</strong>, <strong>run calculations</strong>, and manage <strong>automatic release updates</strong>.',
        position: 'left',
      },

      {
        element: '#allLiberations',
        title: 'Release Table',
        intro: 'View <strong>all release data</strong> including totals and calculated indicators.',
        position: 'top',
      },
    ],
  },
  receivablesList: {
    steps: [
      // receivables
      {
        title: 'Welcome To recievables',
        intro:
          'Create a new <strong>receivable or payable</strong><br>Used to track <strong>expected or due cashflows</strong>',
        position: 'left',
      },
      {
        element: '#addReceivable',
        title: 'Add Entry',
        intro:
          'Create a new <strong>receivable or payable</strong><br>Used to track <strong>expected or due cashflows</strong>',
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
        title: 'Receivables List',
        intro:
          'This section allows you to manage <strong>fund receivables and payables</strong><br>View all entries with <strong>amounts, currency, status and dates</strong>',
        position: 'top',
      },
      {
        element: '#receivableActionButtons',
        title: 'Actions',
        intro: 'Manage each entry<br><strong>Edit, delete or view history</strong>',
        position: 'left',
      },
      {
        element: '#receivableCalendar',
        title: 'Calendar View',
        intro: 'View receivables over time<br>Based on <strong>payment and due dates</strong>',
        position: 'top',
      },

      // events
      {
        element: '#eventViewTabs',
        title: 'Event Views',
        intro:
          'Switch between different <strong>event views</strong><br>' +
          'Access the <strong>table</strong> or <strong>calendar</strong> to explore events',
        position: 'bottom',
      },
      {
        element: '#addFundRaisingEvent',
        title: 'Add Event',
        intro: 'Create a <strong>new event</strong>',
        position: 'left',
      },
      {
        element: '#eventListWelcome',
        title: 'Events',
        intro:
          'Welcome to the <strong> Fund Events</strong> section<br>' +
          'Here you can <strong>view, filter, and manage all events</strong><br>',
        position: 'top',
      },
      {
        element: '#eventFilterSection',
        title: 'Filter Events',
        intro: 'Easily navigate through your events<br>' + 'Switch between <strong>all, previous, or upcoming</strong>',
        position: 'bottom',
      },
      {
        element: '#eventTableOptions',
        title: 'More Options',
        intro: 'Access additional actions<br>' + 'Like <strong>exporting data</strong> or adjusting your view',
        position: 'left',
      },
      {
        element: '#eventListTable',
        title: 'Event List',
        intro:
          'View all your <strong>events in one place</strong><br>' +
          'Check key details like <strong>dates, location, and participants</strong>',
        position: 'top',
      },
      {
        element: '#eventActionButtons',
        title: 'Event Actions',
        intro:
          'Manage each <strong>event</strong> directly from here<br>' +
          'Use <strong>Edit</strong> or access additional options for further actions',
        position: 'left',
      },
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
  loansList: {
    steps: [
      {
        title: 'Welcome To Fund Loans',
        intro:
          'Manage <strong>loans related to the fund</strong><br>Track <strong>financing, conditions and repayment over time</strong>',
        position: 'top',
      },
      {
        element: '#addInvestorLoan',
        title: 'Add Investor Loan',
        intro:
          'Create a <strong>loan from investors</strong><br>Define <strong>amount, rate, duration and repayment terms</strong>',
        position: 'left',
      },
      {
        element: '#addPortfolioLoan',
        title: 'Add Loan',
        intro: 'Create a <strong>loan linked to the fund</strong><br>Track <strong>fund financing activities</strong>',
        position: 'left',
      },
      {
        element: '#loansSpeedDial',
        title: 'Options',
        intro: 'Access <strong>advanced tools</strong><br>Includes <strong>import and table configuration</strong>',
        position: 'left',
      },
      {
        element: '#allLoans',
        title: 'Loans List',
        intro: 'View all <strong>fund loans</strong><br>Monitor <strong>amounts, rates and lifecycle</strong>',
        position: 'top',
      },
      {
        element: '#loansActionButtons',
        title: 'Actions',
        intro: 'Manage loans<br><strong>edit, delete or review history</strong>',
        position: 'left',
      },
    ],
  },
  loansConfiguration: {
    steps: [
      {
        title: 'Welcome to Loan Configuration',
        intro:
          'This section allows you to <strong>manage loan configuration settings</strong>.<br><br>' +
          'Define default values used across loan operations to ensure consistency.',
        position: 'top',
      },
      {
        element: '#loanConfigActions',
        title: 'Configuration Actions',
        intro: 'Access additional actions such as <strong>viewing configuration history</strong> when available.',
        position: 'left',
      },
      {
        element: '#loanConfigurationForm',
        title: 'Configuration Form',
        intro:
          'Set the <strong>default types and cashflow parameters</strong>.<br><br>' +
          'These settings control how loans behave and how related operations are generated.',
        position: 'top',
      },
    ],
  },
  editLoan: {
    steps: [
      {
        title: 'Welcome To Loan Management',
        intro: 'Here you can <strong>create or update loan details</strong> and configure its parameters',
        position: 'top',
      },
      {
        element: '#loanMainInfoSection',
        title: 'General Information',
        intro: 'Define the <strong>main details</strong><br>' + 'Including name, amount, type, and participants',
        position: 'top',
      },
      {
        element: '#loanDatesSection',
        title: 'Periods & Dates',
        intro:
          'Configure <strong>duration, payment schedule, and key dates</strong><br>' +
          'These define how the loan evolves over time',
        position: 'top',
      },
      {
        element: '#loanAdvancedSettingsSection',
        title: 'Advanced Settings',
        intro:
          'Adjust <strong>advanced parameters</strong><br>' + 'Such as calculations, options, and additional behaviors',
        position: 'top',
      },
      {
        element: '#loanFormActions',
        title: 'Actions',
        intro: 'Save your <strong>changes</strong> or trigger actions like scheduling',
        position: 'top',
      },
    ],
  },
  valuationList: {
    steps: [
      {
        title: 'Welcome To Fund Valuations',
        intro:
          'This section displays the <strong>financial valuations of the fund</strong><br><br>' +
          'It allows you to track <strong>fund performance, value evolution and key financial indicators</strong>',
        position: 'top',
      },
      {
        element: '#addValuationBtn',
        title: 'Add Valuation',
        intro:
          'Click here to <strong>add a new valuation</strong> for the fund<br>' +
          'Each valuation represents the fund value at a <strong>specific date</strong>',
        position: 'left',
      },
      {
        element: '#valuationOptions',
        title: 'Options',
        intro:
          'Access <strong>additional actions</strong> related to valuations<br>' +
          'Switch views or explore more functionalities',
        position: 'left',
      },
      {
        element: '#valuationAiInsight',
        title: 'AI Insight',
        intro:
          'Generate <strong>AI insights</strong> based on fund valuation data<br>' +
          'Helps understand <strong>trends and performance</strong>',
        position: 'left',
      },
      {
        element: '#valuationTable',
        title: 'Valuation Data',
        intro:
          'View the <strong>fund valuation history</strong><br>' +
          'Includes key metrics such as <strong>committed capital, fair value, IRR and multiples</strong>',
        position: 'top',
      },
      {
        element: '#valuationActions',
        title: 'Actions',
        intro:
          'Manage each valuation entry<br>' +
          '<strong>Edit data or access history</strong> depending on your permissions',
        position: 'left',
      },
    ],
  },
  manageValuation: {
    steps: [
      {
        title: 'Welcome To Valuation Management ',
        intro:
          'Use this form to <strong>create or update a valuation</strong><br>' +
          'Define the valuation date and review the calculated amount',
        position: 'top',
      },
      {
        element: '#valuationDetailsSection',
        title: 'Valuation Details',
        intro:
          'Set the <strong>valuation date</strong> and review the <strong>amount</strong><br>' +
          'These values are used to prepare the valuation',
        position: 'top',
      },
      {
        element: '#valuationFooterActions',
        title: 'Actions',
        intro:
          'Choose the next step for this valuation<br>' +
          'You can <strong>generate cashflow</strong>, <strong>valuate</strong>, or cancel',
        position: 'top',
      },
    ],
  },
  valuationManagement: {
    steps: [
      {
        title: 'Welcome To Valuation Management',
        intro:
          'This section allows you to <strong>manage fund valuation data</strong><br>You can enter <strong>financial inputs</strong> and generate <strong>performance metrics</strong>',
        position: 'top',
      },
      {
        element: '#valuationForm',
        title: 'Valuation Form',
        intro:
          'This form contains all the <strong>data required</strong> to perform a valuation<br>Each input contributes to the <strong>overall calculation</strong>',
        position: 'top',
      },
      {
        element: '#valuationRunSection',
        title: 'Run Valuation',
        intro:
          'Click to <strong>run the valuation</strong><br>This computes the <strong>results</strong> based on the entered data',
        position: 'left',
      },
      {
        element: '#valuationLeftBlock',
        title: 'Financial Inputs',
        intro:
          'Enter the <strong>main financial values</strong><br>Includes <strong>capital, assets and liabilities</strong>',
        position: 'top',
      },
      {
        element: '#valuationRightBlock',
        title: 'Performance Metrics',
        intro:
          'View or enter <strong>performance indicators</strong><br>Includes <strong>IRR, DPI, TVPI and total value</strong>',
        position: 'top',
      },
      {
        element: '#valuationFooter',
        title: 'Actions',
        intro: 'Use these buttons to <strong>save</strong> or <strong>cancel</strong>',
        position: 'top',
      },
    ],
  },
  bankAccountList: {
    steps: [
      {
        title: 'Welcome to Fund Bank Accounts',
        intro:
          'This module allows you to <strong>manage all bank accounts related to the fund</strong>.<br><br>' +
          'Track and access the <strong>financial accounts used for fund operations</strong>.',
        position: 'top',
      },
      {
        element: '#allBankAccounts',
        title: 'Bank Accounts List',
        intro:
          'View all <strong>bank accounts</strong>.<br><br>' +
          'Monitor account details and manage fund-related transactions.',
        position: 'top',
      },
      {
        element: '#search',
        title: 'Search',
        intro:
          'Use this search to <strong>quickly find bank accounts</strong>.<br><br>' +
          'Enter any relevant detail to filter the list.',
        position: 'top',
      },
      {
        element: '#bankAccountActionButtons',
        title: 'Account Actions',
        intro:
          'Manage each <strong>bank account</strong> according to your <strong>permissions</strong><br>' +
          'Edit details, delete the account, or view its history.',
        position: 'left',
      },
    ],
  },
  documentList: {
    steps: [
      {
        title: 'Welcome To Fund Documents',
        intro:
          'Centralize <strong>all fund documents</strong><br>Store and access <strong>reports, legal files and key materials</strong>',
        position: 'left',
      },
      {
        element: '#addDocument',
        title: 'Add Document',
        intro:
          'Upload a <strong>new document</strong><br>Keep <strong>fund information organized and accessible</strong>',
        position: 'top',
      },
      {
        element: '#documentsFilterButton',
        title: 'Search & Filter',
        intro: 'Quickly <strong>find documents</strong><br>Filter by <strong>type, date or category</strong>',
        position: 'top',
      },
      {
        element: '#allDocuments',
        title: 'Documents List',
        intro: 'Browse all <strong>fund documents</strong><br>Locate files using <strong>search and filters</strong>',
        position: 'top',
      },
      {
        element: '#documentsActions',
        title: 'Actions',
        intro: 'Manage documents<br><strong>view, download, edit or delete</strong>',
        position: 'left',
      },
    ],
  },

  feesManagement: {
    steps: [
      {
        title: 'Welcome To Fees Configuration',
        intro:
          'This section allows you to configure <strong>management fees</strong> for a fund<br>You will define <strong>year</strong>, <strong>financial values</strong> and <strong>periods</strong> used in the calculation',
        position: 'top',
      },
      {
        element: '#managementFeesInfoFieldset',
        title: 'General Information',
        intro:
          'Provide the <strong>main inputs</strong> required to configure management fees<br>This includes <strong>financial values</strong> and <strong>periods</strong>',
        position: 'top',
      },
      {
        element: '#managementFeesYearField',
        title: 'Select a Year',
        intro:
          'Select the <strong>reference year</strong> of the fund<br>All <strong>calculations</strong> and <strong>fees</strong> will be based on this year',
        position: 'top',
      },
      {
        element: '#managementFeesCostField',
        title: 'Cost of Investment',
        intro:
          'Enter the <strong>base investment amount</strong><br>This value is used in the <strong>management fees calculation</strong>',
        position: 'top',
      },
      {
        element: '#managementFeesAnnualFeesField',
        title: 'Annual Fees',
        intro:
          'Enter the <strong>annual management fee (%)</strong><br>This <strong>percentage</strong> is used in the <strong>calculation of management fees</strong>',
        position: 'top',
      },
      {
        element: '#managementFeesDatesSection',
        title: 'Define Fund Periods',
        intro:
          'Define the lifecycle of the fund<br><strong>Investment period</strong>: when capital is deployed<br><strong>Divestment period</strong>: when investments are exited<br>These dates determine how fees are calculated over time',
        position: 'top',
      },
      {
        element: '#managementFeesInvestorsPickList',
        title: 'Investors',
        intro:
          'Select the <strong>investors</strong> to include in this configuration<br>Only <strong>selected investors</strong> will be considered in the <strong>calculation</strong>',
        position: 'top',
      },
      {
        element: '#managementFeesStatsBtn',
        title: 'Calculate',
        intro:
          'Launch the <strong>management fees calculation</strong><br>The <strong>results</strong> are generated based on the <strong>entered data</strong>',
        position: 'top',
      },
      {
        element: '#managementFeesActionsFooter',
        title: 'Actions',
        intro:
          'Use these buttons to <strong>calculate</strong>, <strong>save</strong> or <strong>cancel</strong> your configuration',
        position: 'top',
      },
    ],
  },
  addShareholder: {
    steps: [
      {
        title: 'Welcome To Add Investor',
        intro: 'Create a new <strong>investor subscription</strong> by filling the required information.',
        position: 'top',
      },
      {
        element: '#shareholderMainFields',
        title: 'Subscription Details',
        intro:
          'Enter the <strong>investor, subscription date, closing type, and commitment</strong>.<br><br>These fields define the investor participation.',
        position: 'top',
      },
      {
        element: '#shareholderActions',
        title: 'Actions',
        intro: 'Save the <strong>investor subscription</strong> or cancel the operation.',
        position: 'left',
      },
    ],
  },
  manageNotice: {
    steps: [
      {
        title: 'Welcome To Notice Management',
        intro:
          'Use this section to <strong>manage notices</strong>. You can create or update notice details and associated data.',
        position: 'top',
      },
      {
        element: '#noticeSubjectInput',
        title: 'Subject',
        intro: 'Define the <strong>notice subject</strong> to clearly identify it.',
        position: 'bottom',
      },
      {
        element: '#noticeFundSelect',
        title: 'Fund',
        intro: 'Select the <strong>fund</strong> associated with this notice.',
        position: 'bottom',
      },
      {
        element: '#noticeIssueDate',
        title: 'Issue Date',
        intro: 'Set the <strong>issue date</strong> of the notice.',
        position: 'bottom',
      },
      {
        element: '#noticeDueDate',
        title: 'Due Date',
        intro: 'Define the <strong>due date</strong> for this notice.',
        position: 'bottom',
      },
      {
        element: '#noticePurposeEditor',
        title: 'Purpose',
        intro: 'Provide additional <strong>details or purpose</strong> of the notice.',
        position: 'top',
      },
      {
        element: '#noticeDetailsSection',
        title: 'Drawdowns & Distributions',
        intro: 'Manage <strong>drawdowns and distributions</strong> linked to this notice.',
        position: 'top',
      },
      {
        element: '#noticeFooterActions',
        title: 'Actions',
        intro: 'Save or cancel your <strong>notice management</strong> changes.',
        position: 'top',
      },
    ],
  },
  manageDrawdown: {
    steps: [
      {
        title: 'Welcome To Drawdown / Distribution Management',
        intro:
          'Use this section to <strong>manage drawdown or distribution details</strong> associated with the notice.',
        position: 'top',
      },
      {
        element: '#drawdownInfoSection',
        title: 'Drawdown / Distribution Form ',
        intro:
          'Define the <strong>main information</strong> for this entry<br>' +
          'Set the <strong>type, label, and key details</strong> related to your fund',
        position: 'top',
      },
      {
        element: '#drawdownDateInput',
        title: 'Date',
        intro: 'This field shows the <strong>date associated</strong> with the entry.',
        position: 'bottom',
      },
      {
        element: '#drawdownFooterActions',
        title: 'Actions',
        intro: 'Save or cancel your <strong>changes</strong>.',
        position: 'top',
      },
    ],
  },
};
