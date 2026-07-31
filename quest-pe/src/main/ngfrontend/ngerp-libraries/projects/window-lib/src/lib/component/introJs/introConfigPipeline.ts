export const INTRO_CONFIG_PIPELINE = {
  listDeals: {
    steps: [
      {
        title: 'Welcome to the Deal Module',
        intro:
          'This section allows you to <strong>create, track and manage all investment deals</strong> in Quest.<br>From here you can <strong>add new opportunities, search and filter existing deals</strong>, and access actions to manage each deal throughout the pipeline.',
        position: 'top',
      },

      {
        element: '#addDealBtn',
        title: 'Add Deal',
        intro: 'Click here to <strong>create a new deal</strong> and start tracking a new investment opportunity.',
        position: 'bottom',
      },
      {
        element: '#searchDeals',
        title: 'Deal Search',
        intro:
          'Use this search bar to <strong>quickly find deals</strong> by entering any relevant information such as company name, sector, country or status.',
        position: 'top',
      },
      {
        element: '#dealSpeedDialMenu',
        title: 'Quick Actions',
        intro:
          'This menu provides <strong>quick actions for the deal list</strong>, such as exporting data, importing information or accessing additional contextual options.',
        position: 'left',
      },
      {
        element: '#dealFilter',
        title: 'Deal Filters',
        intro:
          'Use these filters to <strong>refine the deal list</strong> based on criteria such as sector, status, fund, country or office.',
        position: 'left',
      },

      {
        element: '#allDeals',
        title: 'Deals List',
        intro:
          'This table displays <strong>all existing deals</strong> along with their key information such as company, fund, status and investment details.',
        position: 'top',
      },
      {
        element: '#dealActionButtons',
        title: 'Deal Actions',
        intro:
          'Use these buttons to <strong>edit the deal, view detailed information or access additional options</strong>.',
        position: 'left',
      },
    ],
  },
  listActiveDeals: {
    steps: [
      {
        title: 'Welcome to Active Deals',
        intro:
          'This section allows you to view and manage <strong>all active deals currently in the pipeline</strong>.<br>You can create new deals, search, filter the list and perform actions on each deal.',
        position: 'top',
      },
      {
        element: '#addDealBtn',
        title: 'Add New Deal',
        intro: 'Click here to <strong>create a new deal</strong> and add it to the pipeline.',
        position: 'top',
      },
      {
        element: '#search1',
        title: 'Deal Search',
        intro:
          'Use this search bar to <strong>quickly find deals</strong> by entering any relevant information such as company name, sector or country.',
        position: 'top',
      },
      {
        element: '#dealSpeedDialMenu',
        title: 'Quick Actions',
        intro:
          'This menu provides <strong>additional quick actions</strong> for the deal list, such as export, import and other contextual options.',
        position: 'left',
      },
      {
        element: '#dealFilter',
        title: 'Filter Deals',
        intro: 'Click here to <strong>open the filter panel</strong> and refine the deals displayed in the list.',
        position: 'top',
      },
      {
        element: '#allDeals',
        title: 'Deals Table',
        intro: 'This table displays the <strong>list of all active deals</strong> with their key information.',
        position: 'top',
      },
      {
        element: '#dealActionButtons',
        title: 'Deal Actions',
        intro: 'Use these buttons to <strong>edit the deal, view details or access more options</strong>.',
        position: 'top',
      },
    ],
  },
  snapshotsByStatus: {
    steps: [
      {
        title: 'Welcome to Snapshots',
        intro:
          'View your <strong>deal snapshots</strong> in a visual board.<br><br>' +
          'Use <strong>filters</strong> to quickly focus on relevant data.',
        position: 'top',
      },
      {
        element: '#snapShotFilter',
        title: 'Deal Filter',
        intro:
          'Use filters to <strong>refine snapshots</strong> by fund, office, workflow or status.<br><br>' +
          'Click <strong>Filter</strong> to apply or <strong>Reset</strong> to clear.',
        position: 'bottom',
      },
      {
        element: '#dashboards',
        title: 'Snapshot Board',
        intro: 'Snapshots are grouped by <strong>status</strong> for easy tracking.',
        position: 'top',
      },
      {
        element: '#snapshotsCardsContainer',
        title: 'Snapshot Cards',
        intro:
          'Each card shows key information.<br><br>' + '<strong>Click or double-click</strong> to view more details.',
        position: 'top',
      },
    ],
  },
  addFeeHistoryList: {
    steps: [
      {
        title: 'Welcome To Fee History',
        intro: 'This section allows you to manage the historical records of the selected fee.',
        position: 'top',
      },
      {
        element: '#feesHistoryExportBtn',
        title: 'Export History',
        intro: 'Export all fee history records into a CSV file.',
        position: 'left',
      },
      {
        element: '#feesHistoryAddBtn',
        title: 'Add History',
        intro: 'Click here to add a new history record related to this fee.',
        position: 'left',
      },

      {
        element: '#feesHistoryTable',
        title: 'History List',
        intro: 'This table displays all historical records associated with the fee.',
        position: 'top',
      },
      {
        element: '#feesHistoryActionButtons',
        title: 'Action Buttons',
        intro: 'Use these buttons to edit the record, delete it, or view its revision history (audit trail).',
        position: 'left',
      },
      {
        element: '#feesHistoryFooter',
        title: 'Finalize',
        intro: 'Click Save to confirm your changes or Cancel to close without saving.',
        position: 'top',
      },
    ],
  },
  addFeeHistory: {
    steps: [
      {
        title: 'Welcome To Add Fee History ',
        intro: 'Use this form to register a new historical record related to the selected fee.',
        position: 'top',
      },
      {
        element: '#feesHistoryDateSection',
        title: 'Date',
        intro: 'Select the date associated with this history record.',
        position: 'top',
      },
      {
        element: '#feesHistoryInvoicedSection',
        title: 'Invoiced Amount',
        intro: 'Enter the invoiced amount in local currency.',
        position: 'top',
      },
      {
        element: '#feesHistoryPaidSection',
        title: 'Payment Information',
        intro: 'Record the paid amounts in local or Fund Currency if applicable.',
        position: 'top',
      },
      {
        element: '#feesHistoryDescriptionSection',
        title: 'Description',
        intro: 'Provide a short description explaining this history entry.',
        position: 'top',
      },
      {
        element: '#feesHistoryDocumentsSection',
        title: 'Documents',
        intro: 'Upload any supporting documents related to this history record.',
        position: 'top',
      },
      {
        element: '#feesHistoryFooterSection',
        title: 'Finalize',
        intro: 'Click Save to confirm the new history record or Cancel to discard changes.',
        position: 'top',
      },
    ],
  },
  editFeeHistory: {
    steps: [
      {
        title: 'Welcome To Edit Fee History',
        intro: 'Use this form to update the selected historical record related to the fee.',
        position: 'top',
      },
      {
        element: '#feesHistoryDateSection',
        title: 'Date',
        intro: 'Modify the date associated with this history record if needed.',
        position: 'top',
      },
      {
        element: '#feesHistoryInvoicedSection',
        title: 'Invoiced Amount',
        intro: 'Update the invoiced amount in local currency.',
        position: 'top',
      },
      {
        element: '#feesHistoryPaidSection',
        title: 'Payment Information',
        intro: 'Adjust the paid amounts in local or Fund Currency if applicable.',
        position: 'top',
      },
      {
        element: '#feesHistoryDescriptionSection',
        title: 'Description',
        intro: 'Edit the description to reflect updated information.',
        position: 'top',
      },
      {
        element: '#feesHistoryDocumentsSection',
        title: 'Documents',
        intro: 'Add or manage supporting documents related to this history record.',
        position: 'top',
      },
      {
        element: '#feesHistoryFooterSection',
        title: 'Finalize',
        intro: 'Click Save to confirm your changes or Cancel to exit without saving.',
        position: 'top',
      },
    ],
  },
  addDeal: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'This window allows you to <strong>create a new deal</strong> in the pipeline.<br>Fill in the required information to register the deal and start tracking it in Quest.',
        position: 'top',
      },
      {
        element: '#dealCompanyField',
        title: 'Company',
        intro:
          'Select the <strong>company involved in the deal</strong>.<br>If the company does not exist yet, you can quickly create it directly from this field.',
        position: 'top',
      },
      {
        element: '#dealTypeField',
        title: 'Deal Type',
        intro: 'Choose the <strong>type of the deal</strong> such as Initial Investment, Co-Investment, or Follow-On.',
        position: 'top',
      },
      {
        element: '#dealOwnerField',
        title: 'Deal Owner',
        intro:
          'This field indicates the <strong>person responsible for managing the deal</strong>.<br>By default it is the creator of the deal, but additional users can be added.',
        position: 'top',
      },
      {
        element: '#investmentAmountsSection',
        title: 'Investment Details',
        intro:
          'Enter the <strong>financial details of the opportunity</strong> including ticket size and total transaction size in both FCY and LCY.',
        position: 'top',
      },
      {
        element: '#dealSourcesSection',
        title: 'Deal Source',
        intro:
          'Specify the <strong>origin of the deal opportunity</strong>, including the source type and the source name.',
        position: 'top',
      },
      {
        element: '#dealTeamSection',
        title: 'Team Assignment',
        intro:
          'Assign the <strong>team members responsible for the deal</strong>, such as investment officers, ESG team, finance team and other collaborators.',
        position: 'top',
      },
      {
        element: '#ChangeWorkflowdeal',
        title: 'Workflow',
        intro: 'Verify that the correct <strong>investment workflow</strong> is selected before saving the deal.',
        position: 'top',
      },
      {
        element: '#submit',
        title: 'Save Deal',
        intro: 'Click here to <strong>save the deal and add it to the pipeline</strong>.',
        position: 'top',
      },
    ],
  },
  deadDeals: {
    steps: [
      {
        title: 'Welcome to Dead Deals',
        intro:
          'This section allows you to view and manage <strong>all deals marked as Dead</strong> in the pipeline.<br>You can search, filter and review deals that are no longer active.',
        position: 'top',
      },
      {
        element: '#search1',
        title: 'Deal Search',
        intro:
          'Use this search bar to <strong>quickly find dead deals</strong> by entering any relevant information such as company name, sector or country.',
        position: 'top',
      },
      {
        element: '#dealSpeedDialMenu',
        title: 'Quick Actions',
        intro:
          'This menu provides <strong>additional quick actions</strong> for the dead deals list, such as export, import and other contextual options.',
        position: 'left',
      },
      {
        element: '#dealFilter',
        title: 'Filter Dead Deals',
        intro: 'Click here to <strong>open the filter panel</strong> and refine the dead deals displayed in the list.',
        position: 'top',
      },
      {
        element: '#allDeals',
        title: 'Dead Deals Table',
        intro: 'This table displays the <strong>list of all deals marked as Dead</strong> with their key information.',
        position: 'top',
      },
      {
        element: '#dealActionButtons',
        title: 'Deal Actions',
        intro: 'Use these buttons to <strong>view details or access more options</strong> for each dead deal.',
        position: 'top',
      },
    ],
  },
  editDeal: {
    steps: [
      {
        title: 'Welcome to Pipeline Overview',
        intro:
          'This section allows you to manage the <strong>deal pipeline</strong>.<br>You can track potential investment opportunities, monitor their <strong>evaluation and progress</strong>, and manage the information related to each deal.',
        position: 'top',
      },
      {
        element: '#workflowSection',
        title: 'Deal Workflow',
        intro:
          'This section shows the current deal stage. You can track progress and update the deal status based on workflow permissions.',
        position: 'bottom',
      },

      {
        element: '#overviewIndicators',
        title: 'Key Indicators',
        intro:
          'These cards display key financial and operational indicators such as currency, ticket size, exchange rate, owners, and office in charge.',
        position: 'top',
      },
      {
        element: '#showworkflow',
        title: 'Show / Hide Workflow',
        intro: 'Use this button to toggle the workflow banner visibility.',
        position: 'left',
      },
      {
        element: '#dealNavigationMenu',
        title: 'Deal Navigation',
        intro:
          'Use this menu to navigate between different sections of the deal such as Overview, Activities, Contacts, Documents, and Governance.',
        position: 'right',
      },
      {
        element: '#sticky-icons',
        title: 'Quick Shortcuts',
        intro: 'Access important deal-related documents directly from here, such as the Screening Memo.',
        position: 'left',
      },
      //company-profile
      {
        element: '#dealOverviewTabs',
        title: 'Overview Tabs',
        intro:
          'Use these tabs to switch between Overview, Deal Profile, Investment Parameters, Main Terms, Financial Structure, and Timeline.',
        position: 'bottom',
      },
      {
        element: '#aiInsightButton',
        title: 'AI Insight',
        intro: 'Click here to access AI-powered insights related to this deal.',
        position: 'left',
      },
      {
        element: '#companyProfileOverview',

        title: 'Deal Overview',
        intro:
          'This section provides a complete overview of the <strong>deal</strong>, including key details, sectors, status, performance indicators, financial structure, and valuation metrics. ',
        position: 'top',
      },
      {
        element: '#companyProfileCard',
        title: 'Company Profile',
        intro: 'Displays company information including logo, status, sectors, and description.',
        position: 'right',
      },
      {
        element: '#viewCompanyDashboardBtn',
        title: 'Company Dashboard',
        intro: 'Click here to access the <strong>full company dashboard</strong> with detailed company information.',
        position: 'left',
      },
      {
        element: '#indicatorsSection',
        title: 'Indicators',
        intro: 'Shows key performance and financial indicators related to the company.',
        position: 'left',
      },
      {
        element: '#indicatorSpeedDeal',
        title: 'View Options',
        intro:
          'Use this button to switch the indicators display between <strong>Chart View</strong> and <strong>Column (Table) View</strong>.',
        position: 'left',
      },

      {
        element: '#keyParametersSection',
        title: 'Key Parameters',
        intro: 'Contains detailed financial figures such as cash in/out, valuation metrics, and multiples at entry.',
        position: 'top',
      },
      {
        element: '#financialStructureSection',
        title: 'Deal Financial Structure',
        intro: 'Provides a breakdown of the deal’s financial structure and investment allocation.',
        position: 'left',
      },
      //side bar
      {
        element: '#overviewTab',
        title: 'Overview Tab',
        intro:
          'The Overview tab provides comprehensive information about the company with which the deal is created. \n' +
          'It includes essential details about the company, along with key performance indicators (KPIs) and financial information related to the deal. \n' +
          "It serves as high-level summary of the deal's status.",
        position: 'top',
      },
      //edit deal profile
      {
        element: '#editDealProfileForm',
        title: 'Deal Profile',
        intro:
          'This section defines the <strong>development phase</strong>, <strong>investment scope (single/multi country)</strong>, <strong>countries of intervention</strong>, <strong>currency & exchange rate</strong>, <strong>investment amounts</strong>, and the <strong>deal ownership structure</strong>.',
        position: 'top',
      },
      {
        element: '#developmentStageInput',
        title: 'Development Stage',
        intro:
          'Select the <strong>development stage</strong> of the deal. This defines where the opportunity stands in the pipeline and impacts reporting and monitoring.',
        position: 'right',
      },
      {
        element: '#singleMultiCountrySection',
        title: 'Investment Scope',
        intro:
          'Define whether the investment is <strong>single-country</strong> or <strong>multi-country</strong>. This determines how countries of operation are configured.',
        position: 'top',
      },
      {
        element: '#countriesOfOperationSection',
        title: 'Countries of Operation',
        intro:
          'Select the <strong>country or countries</strong> where the investment will operate. If single-country is selected, only one country is allowed.',
        position: 'top',
      },

      {
        element: '#CurrencyInput',
        title: 'Deal Currency',
        intro:
          'Select the <strong>deal currency</strong>. All financial amounts will be expressed and calculated based on this currency.',
        position: 'right',
      },
      {
        element: '#ExchangeRateInput',
        title: 'Exchange Rate',
        intro:
          'Define the <strong>exchange rate</strong> used to convert between Fund Currency (FCY) and Local Currency (LCY). This impacts all converted financial amounts.',
        position: 'right',
      },
      {
        element: '#companyCurrencyInput',
        title: 'Currency',
        intro: 'Select the company reporting currency.',
        position: 'right',
      },
      {
        element: '#ticketSizeFCY',
        title: 'Fund Investment Size',
        intro: '<strong>Ticket Size (FCY)</strong> represents the amount invested by your fund in Fund Currency.',
        position: 'right',
      },

      {
        element: '#ticketSizeLCY',
        title: 'Ticket Size (LCY)',
        intro: 'This is the <strong>converted amount</strong> in Local Currency based on the exchange rate.',
        position: 'right',
      },
      {
        element: '#totalTransactionSizeFCY',
        title: 'Total Transaction Size',
        intro: 'This represents the <strong>full deal value</strong>, including co-investors.',
        position: 'right',
      },
      {
        element: '#totalSizeLCY',
        title: 'Total Transaction Size (LCY)',
        intro: 'This represents the <strong>total transaction value</strong> converted into Local Currency.',
        position: 'right',
      },
      {
        element: '#investmentRangeSection',
        title: 'Investment Range',
        intro:
          'Select the <strong>investment size interval</strong> of the deal (e.g. <strong>X < 1M€</strong>, <strong>1M€ < X < 2M€</strong>, <strong>X > 2M€</strong>).',
        position: 'right',
      },
      {
        element: '#dealOwnersInput',
        title: 'Deal Owner',
        intro: 'The <strong>Deal Owner</strong> is the creator of the deal. Multiple owners can be assigned.',
        position: 'left',
      },
      {
        element: '#dealOverviewIndicatorsForm',
        title: 'Deal Indicators',
        intro:
          'This section allows you to configure the main deal indicators such as investment entity, temperature, status, sector classification, and key financial parameters.',
        position: 'top',
      }, // main terms
      {
        element: '#mainTermsSection',
        title: 'Main Terms',
        intro:
          'Define the <strong>Investment Thesis</strong>, <strong>Impact Thesis</strong>, <strong>Use of Funds</strong>, and the key <strong>Identified Risks</strong> of the deal.',
        position: 'top',
      },
      //financialStructureSection
      {
        element: '#icApprovalSection',
        title: 'IC Approval & Investment Allocation',
        intro:
          'This section captures the <strong>Investment Committee approval status</strong> and details how the <strong>total investment amount</strong> is allocated across instrument types (Shares, Bonds, Loans, etc.) in both <strong>LCY and FCY</strong>.',
        position: 'top',
      },
      {
        element: '#icApprovalToggleButton',
        title: 'IC Decision',
        intro: 'Indicate whether the <strong>Investment Committee has formally approved</strong> this investment.',
        position: 'right',
      },
      //dealtimeline
      {
        element: '#InvestmentTimeline',
        title: 'Key Company Dates',
        intro:
          'This section defines the <strong>key company dates</strong>: <strong>Year of Identification</strong>, <strong>Incorporation Date</strong>, <strong>Date of Entry into Relationship</strong>, and <strong>Investment Date</strong>.',
        position: 'top',
      },
      {
        element: '#closingDateSection',
        title: 'Fiscal Year Closing Date',
        intro:
          'Define the <strong>company fiscal year closing date</strong>. This date is used to calculate <strong>financial reporting periods</strong>, <strong>fiscal year intervals</strong>.',
        position: 'top',
      },
      //activities
      {
        element: '#activitiesSection',
        title: 'Activities and Meetings Tab',
        intro:
          'The <strong>Activities and Meetings</strong> tab centralizes all relevant interactions related to the deal.<br>' +
          'It records <strong>events, negotiations, governance meetings, and pre-transaction discussions</strong> to ensure full traceability of the deal lifecycle.',
        position: 'top',
      },
      /*

      {
        element: '#phasehistoryTab',
        title: 'Phase History Tab',
        intro: 'The Phase History tab records the completion dates of each step in the workflow.',
        position: 'top',
      },
      {
        element: '#DocumentsTab',
        title: 'Documents Tab',
        intro:
          'The Documents tab serves as a repository for all relevant documents related to the deal. It includes contracts, legal agreements, Due Diligence Reports, and any other pertinent documentation.',
        position: 'top',
      },*/
      //contacts clés
      {
        element: '#contactsWindow',
        title: 'Contacts Tab',
        intro:
          'This section contains the <strong> contact management area</strong>, including filters, list, and actions.',
        position: 'top',
      },
      {
        element: '#addContact',
        title: 'Add Contact',
        intro: 'Click here to <strong>add a new contact</strong> to the list.',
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
          'Use <strong>filter criteria</strong> such as First Name, Last Name, Type, Country, Employer, and Tags to refine results. You can also <strong>apply, reset, or save</strong> your search.',
        position: 'top',
      },
      {
        element: '#allContacts',
        title: 'Contact List',
        intro: 'This section displays the <strong>contacts related</strong> to this deal.',
        position: 'top',
      },
      {
        element: '#actionsContact',
        title: 'Available Actions',
        intro:
          'Use these <strong>action buttons</strong> to edit, delete, or audit contacts based on your access rights.',
        position: 'top',
      },
      //Stakeholders
      {
        element: '#stakeholdersWindow',
        title: 'Stakeholders Tab',
        intro:
          'The <strong>Stakeholders</strong> section displays all external parties involved in the deal, such as consultants, legal advisors, auditors, and other relevant entities.',
        position: 'top',
      },
      {
        element: '#addStakeholderBtn',
        title: 'Add Stakeholder',
        intro: 'Click here to <strong>add a new stakeholder</strong> to this deal.',
        position: 'left',
      },
      // Related Deals
      {
        element: '#relatedDealTab',
        title: 'Related Deals Tab',
        intro:
          'The <strong>Related Deals</strong> tab displays other deals associated with the same company, including follow-on investments.',
        position: 'top',
      },
      {
        element: '#RelatedDeals',
        title: 'Related Deals',
        intro: 'This section lists all deals previously created with the same company.',
        position: 'top',
      },
      {
        element: '#Followon',
        title: 'Follow-on Investments',
        intro: 'Follow-on investments refer to additional deals made with a company in which we have already invested.',
        position: 'top',
      },
      //shareholder
      {
        element: '#shareholderSection',
        title: 'Shareholders and Governance Section',
        intro: 'Here you can manage the capitalization structure, shareholder history, and related parameters.',
        position: 'top',
      },
      {
        element: '#shareholderModeToggle',
        title: 'View Mode Switch',
        intro:
          'Use these buttons to switch between <strong>Shareholders View</strong> and <strong>Documents View</strong>. This allows you to manage capitalization data and supporting documents separately.',
        position: 'bottom',
      },
      {
        element: '#shareholdingStatsSection',
        title: 'Shareholding Overview',
        intro:
          'This section displays key capitalization indicators such as <strong>share capital</strong>, <strong>total number of shares</strong>, <strong>nominal value</strong>, and <strong>remaining shares</strong>.',
        position: 'top',
      },
      {
        element: '#editStatsButton',
        title: 'Edit Shareholding Statistics',
        intro:
          'Click here to update capitalization parameters such as total shares or board seats. Changes will automatically recalculate shareholder percentages.',
        position: 'left',
      },
      {
        element: '#addShareholderButton',
        title: 'Add Shareholder',
        intro: 'Use this button to add a new shareholder.',
        position: 'left',
      },
      {
        element: '#historyFilterButton',
        title: 'Shareholder History',
        intro:
          'Click here to activate the historical filter. You can view shareholder structure at any past date to track capitalization evolution over time.',
        position: 'bottom',
      },
      {
        element: '#exportShareholders',
        title: 'Export Capitalization',
        intro: 'Click here to export the capitalization table into an Excel file.',
        position: 'left',
      },
      {
        element: '#dateSelector',
        title: 'Historical Date Selector',
        intro:
          'Select a specific date to display the shareholder structure as it existed at that time. The system automatically calculates the latest valid record before the selected date.',
        position: 'top',
      },
      {
        element: '#shareholderTreeTable',
        title: 'Shareholders Table',
        intro: 'This table displays the shareholder structure with key information.',
        position: 'top',
      },
      {
        element: '#shareholderActions',
        title: 'Row Actions',
        intro:
          'Use these action buttons to <strong>edit</strong>, <strong>delete</strong>, or <strong>view revision history</strong> for each shareholder, depending on your access rights.',
        position: 'left',
      },

      //Affiliates
      {
        element: '#affiliatesSection',
        title: 'Affiliates Section',
        intro: 'Manage company affiliates and group legal structure.',
        position: 'top',
      },
      {
        element: '#affiliateToolbar',
        title: 'Actions',
        intro: 'Use these controls to switch between affiliates and related documents.',
        position: 'bottom',
      },
      {
        element: '#addAffiliateButton',
        title: 'Manage Affiliates',
        intro: 'Click here to add affiliate information.',
        position: 'top',
      },
      {
        element: '#affiliatesTable',
        title: 'Affiliates Table',
        intro: 'This table displays affiliate entities and related information.',
        position: 'top',
      },
      {
        element: '#affiliateActionButtons',
        title: 'Affiliate Actions',
        intro: 'Use these actions to edit, remove, or view the history of an affiliate.',
        position: 'left',
      },
      //governance
      {
        element: '#Governance',
        title: 'Governance',
        intro:
          ' Here, you can add auditors, whether they are individuals or audit firms, either from your contacts existing comapnies or by adding a new company.',
        position: 'top',
      },
      {
        element: '#governanceHistoryButton',
        title: 'Governance History',
        intro: 'View historical changes to the governance structure.',
        position: 'bottom',
      },
      {
        element: '#governanceCommitteeSection',
        title: 'Committees',
        intro: 'Each section represents a governance committee.',
        position: 'top',
      },
      {
        element: '#addCommitteeMemberButton',
        title: 'Add Member',
        intro: 'Add a new member to this committee.',
        position: 'left',
      },

      {
        element: '#governanceSaveButton',
        title: 'Save Changes',
        intro: 'Click Save to apply governance updates.',
        position: 'top',
      },
      // Documents
      {
        element: '#documentsWelcome',
        title: 'Documents',
        intro:
          'In the Documents view, you can <strong>upload and manage supporting files</strong> related to this entity, such as agreements, capitalization tables, or official records. ',
        position: 'left',
      },
      {
        element: '#addDocument',
        title: 'Add Document',
        intro: 'Click here to <strong>upload</strong> a new document.',
        position: 'top',
      },
      {
        element: '#documentsFilterButton',
        title: 'Search & Filter',
        intro: 'Use filters to <strong>quickly find documents</strong> by category, date, type, or relation.',
        position: 'top',
      },
      {
        element: '#allDocuments',
        title: 'Documents List',
        intro:
          'Here you can <strong>view all documents</strong> and use the <strong>search bar</strong> to find specific documents using relevant details.',
        position: 'top',
      },
      {
        element: '#documentsActions',
        title: 'Document Actions',
        intro:
          'From here you can <strong>view, edit, check history, audit, or delete</strong> documents, depending on your access rights.',
        position: 'left',
      },
      //coInvestors
      {
        element: '#coInvestorsWelcome',
        title: 'Co-Investors',
        intro: 'This section allows you to manage <strong>co-investors</strong> linked to the deal or company.',
        position: 'top',
      },
      {
        element: '#addCoInvestorButton',
        title: 'Add Co-Investor',
        intro: 'Click here to <strong>add a new co-investor</strong> and define their investment details.',
        position: 'bottom',
      },
      {
        element: '#coInvestorsSearch',
        title: 'Search',
        intro: 'Use the search bar to <strong>quickly find co-investors</strong> using relevant details.',
        position: 'bottom',
      },
      {
        element: '#coInvestorsTable',
        title: 'Co-Investors List',
        intro: 'Here you can <strong>view all co-investors</strong> and their investment information.',
        position: 'top',
      },
      {
        element: '#coInvestorActions',
        title: 'Actions',
        intro: 'From here you can <strong>edit, delete, or view history</strong> depending on your permissions.',
        position: 'left',
      },

      //phasehistory
      {
        element: '#phaseHistorySection',
        title: 'Phase History',
        intro: 'This section shows the <strong>progression of the deal</strong> through its different phases.',
        position: 'top',
      },
      {
        element: '#ongoingRequestsSection',
        title: 'Ongoing Requests',
        intro: 'Here you can track <strong>pending workflow requests</strong> related to the deal.',
        position: 'top',
      },
      {
        element: '#workflowDetailsTable',
        title: 'Requests Table',
        intro: 'This table lists request details including <strong>status, date, and applicant</strong>.',
        position: 'top',
      },
      {
        element: '#workflowDetailsInfoBtn',
        title: 'Request Details',
        intro: 'Click here to view <strong>validation history and additional details</strong>.',
        position: 'left',
      },
      {
        element: '#validatedRequestsSection',
        title: 'Validated Requests',
        intro: 'This section displays <strong>approved and completed requests</strong>.',
        position: 'top',
      },
      {
        element: '#CapitlizationTable',
        title: 'Capitlization Table',
        intro: 'By clicking Add button, you can create multiple cap tables customized for each company subsidiary.',
        position: 'top',
      },

      {
        element: '#FilterMetrics',
        title: 'Filter Metrics',
        intro:
          'Here, you can filter the displayed metrics. You have the option to view all metrics, only financial metricsonly operating metrics, or impact data',
        position: 'top',
      },
      {
        element: '#ClosingDate',
        title: 'Closing Date',
        intro: 'Here you can define the closing date which corresponds to the fiscal year-end.',
        position: 'top',
      },
      {
        element: '#Currencyexchange',
        title: 'Currency exchange',
        intro:
          "Here we can convert monetary indicators into the fund's or local currency using the last forex rate applicable for the fiscal year.",
        position: 'top',
      },
      //Team
      {
        element: '#Team',
        title: 'Team',
        intro: 'Here, you can assign users to the deal team according to their roles and responsibilities.',
        position: 'top',
      },
      {
        element: '#teamGroupSection',
        title: 'Team Groups',
        intro: 'Each section represents a team group. Inside each group, you can manage specific role assignments.',
        position: 'top',
      },
      {
        element: '#teamRevision',
        title: 'Team Revisions',
        intro: 'Here, you can review the historical changes made to the team allocation.',
        position: 'top',
      },
      {
        element: '#saveTeamBtn',
        title: 'Save Team',
        intro: 'Click here to save all modifications made to the team allocation.',
        position: 'top',
      },
      {
        element: '#checklistList',
        title: 'Deal Checklists',
        intro:
          'Here you can see the <strong>checklists associated with the deal</strong>.<br>Select one to review or complete it.',
        position: 'top',
      },
      {
        element: '#editChecklistBtn',
        title: 'Edit Checklist',
        intro: 'Click this button to <strong>open and complete the checklist</strong>.',
        position: 'top',
      },
      //exit
      //exit outlook
      {
        element: '#exitOutlookSection',
        title: 'Exit Outlook',
        intro: 'This section defines the <strong>exit strategy of the deal</strong> during the investment lifecycle.',
        position: 'top',
      },
      {
        element: '#exitScenarioSection',
        title: 'Exit Scenarios',
        intro:
          'Define the <strong>exit scenarios</strong> including the rationale, probability and projected IRR of the expected exit.',
        position: 'top',
      },
      {
        element: '#exitAddButtonSection',
        title: 'Add Exit Entry',
        intro: 'Use this button to <strong>add a new exit instrument scenario</strong> to the exit table.',
        position: 'left',
      },
      {
        element: '#exitStrategySection',
        title: 'Exit Preparation',
        intro:
          'Define the <strong>exit types, potential acquirers, completed actions and next steps</strong> to prepare the deal exit.',
        position: 'left',
      },
      {
        element: '#exitFooterSection',
        title: 'Save Exit Outlook',
        intro:
          'Click <strong>Save</strong> to store the exit outlook information or <strong>Cancel</strong> to discard changes.',
        position: 'top',
      },
      //exitTerms
      {
        element: '#exitTermsSection',
        title: 'Exit Terms',
        intro:
          'This section defines the <strong>exit terms of the deal</strong>. Here you can specify the exit type, tax conditions, exit characteristics, and financial multiples at exit.',
        position: 'top',
      },
      {
        element: '#exitTermSection',
        title: 'Exit Terms',
        intro:
          'Define the <strong>exit type, withholding taxes and exit characteristics</strong> describing how the deal exit will occur.',
        position: 'top',
      },
      {
        element: '#exitMultiplesSection',
        title: 'Multiples at Exit',
        intro:
          'Specify the <strong>financial multiples expected at exit</strong> to evaluate the performance of the investment.',
        position: 'top',
      },

      {
        element: '#metricsSummaryWelcome',
        title: 'Metrics Summary',
        intro:
          'This section provides a <strong>summary of key deal metrics</strong>, allowing quick comparison between entry values and current performance.',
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
          'This table displays <strong>metrics at entry, current values, and growth</strong> to help assess investment performance.',
        position: 'top',
      },
      {
        element: '#exitRevisionSection',
        title: 'Revision History',
        intro: 'View the <strong>history of modifications</strong> applied to the exit terms.',
        position: 'top',
      },
      {
        element: '#exitTermFooter',
        title: 'Save Exit Terms',
        intro: 'Click <strong>Save</strong> to store the exit terms or <strong>Cancel</strong> to discard changes.',
        position: 'top',
      },
      {
        element: '#allCashflows',
        title: ' Exit Terms',
        intro: ' Here, you can find the details of the company at the exit stage.',
        position: 'top',
      },
      // Workflow
      //planned process
      {
        element: '#plannedProcessesWelcome',
        title: 'Planned Processes',
        intro:
          'Welcome to the <strong>Planned Processes</strong> section.<br>These workflows follow a <strong>predefined sequence of steps</strong> that guide the deal through its normal lifecycle. Here you can <strong>track the progress of tasks and transitions</strong> within the workflow.',
        position: 'top',
      },
      {
        element: '#allstandworkflow',
        title: 'Workflow List',
        intro:
          'This table lists <strong>all launched workflow instances</strong> associated with the deal.<br>It shows their <strong>status and current active steps</strong>.',
        position: 'top',
      },
      {
        element: '#pauseProcess',
        title: 'Pause Process',
        intro:
          'Use this action to <strong>temporarily pause</strong> an active workflow instance.<br>You can resume it later if needed.',
        position: 'top',
      },
      {
        element: '#stopProcess',
        title: 'Stop Process',
        intro:
          'Use this option to <strong>permanently stop</strong> the workflow instance.<br>This action cannot be undone.',
        position: 'top',
      },
      {
        element: '#workflowmanagementPlannedProcess',
        title: 'Workflow Details',
        intro:
          'Click here to open the <strong>workflow overview</strong>.<br>You can access detailed information about the <strong>process and its steps</strong>.',
        position: 'top',
      },
      {
        element: '#summary',
        title: 'Workflow Summary',
        intro:
          'Click here to preview the <strong>workflow steps</strong>, required <strong>documents</strong>, and their <strong>validation status</strong>.',
        position: 'top',
      },
      // Extra Workflow
      {
        element: '#exceptionalProcessWelcome',
        title: 'Exceptional Processes',
        intro:
          'Welcome to the <strong>Exceptional Processes</strong> section.<br>This area allows you to <strong>manually launch additional workflows</strong> to handle specific or unexpected situations that are not covered by the planned process.',
        position: 'top',
      },
      {
        element: '#launchProcessBtn',
        title: 'Launch Process',
        intro: 'Click here to launch a new workflow process for this deal.',
        position: 'top',
      },
      {
        element: '#extraWorkflowTable',
        title: 'Workflow List',
        intro: 'This table displays all workflow instances and their current status.',
        position: 'top',
      },
      {
        element: '#extraPauseProcess',
        title: 'Pause Process',
        intro: 'Click here to temporarily pause an active workflow instance.',
        position: 'top',
      },
      {
        element: '#extraStopProcess',
        title: 'Stop Process',
        intro: 'Click here to permanently stop the selected workflow instance.',
        position: 'top',
      },
      {
        element: '#extraWorkflowOverview',
        title: 'Workflow Details',
        intro: 'Click here to open the workflow details and manage its steps.',
        position: 'top',
      },
      {
        element: '#extraWorkflowSummary',
        title: 'Workflow Summary',
        intro: 'Click here to preview workflow steps and document validation status.',
        position: 'top',
      },
      {
        element: '#workflowmanagement',
        title: 'Workflow Management Button',
        intro: 'Click here to view the workflow management   ',
        position: 'top',
      },
      // Fees
      {
        element: '#feesWelcome',
        title: 'Fees Management',
        intro:
          'This section allows you to manage all <strong>fees related to the deal</strong>.<br>You can record <strong>estimated and approved budgets</strong>, and track <strong>invoices and payments</strong>.',
        position: 'top',
      },
      {
        element: '#addFeeBtn',
        title: 'Add Fee',
        intro: 'Click here to create a new fee entry linked to this deal or portfolio.',
        position: 'top',
      },
      {
        element: '#feesTable',
        title: 'Fees List',
        intro: 'This table displays all existing fees along with their key information and status.',
        position: 'top',
      },
      {
        element: '#feesSpeedDial',
        title: 'Advanced Options',
        intro:
          'Access <strong>extra actions</strong>.<br>' +
          'Use the <strong>column modifier</strong> or <strong>export fees and registers</strong>.',
        position: 'left',
      },
      {
        element: '#feesFilterBtn',
        title: 'Filter Fees',
        intro: 'Use filters to refine the list based on funds, companies, advisors, or classifications.',
        position: 'top',
      },
      {
        element: '#feesActionButtons',
        title: 'Action Buttons',
        intro:
          'Use these buttons to edit, delete, or view the revision history of a fee, depending on your access rights.',
        position: 'top',
      },
      //instruments
      {
        element: '#instrumentWelcome',
        title: 'Instrument List',
        intro: 'This section allows you to manage financial instruments ',
        position: 'top',
      },
      {
        element: '#instrumentAddBtn',
        title: 'Add Instrument',
        intro: 'Click here to create a new financial instrument.',
        position: 'left',
      },
      {
        element: '#instrumentTable',
        title: 'Instrument Table',
        intro: 'This table displays all created instruments with their key information.',
        position: 'top',
      },
      {
        element: '#instrumentActionButtons',
        title: 'Action Buttons',
        intro:
          'Use these buttons to edit the instrument, access additional options, delete it, or view its audit history.',
        position: 'left',
      },
      //committee
      {
        element: '#committeeSection',
        title: 'Committees',
        intro:
          'This section allows you to <strong>track and manage committees related to the Deal</strong>.<br>' +
          'Committees help monitor decisions, meetings, and key discussions linked to the investment.',
        position: 'bottom',
      },
      {
        element: '#addCommitteeButton',
        title: 'Add Committee',
        intro: 'Click here to create and link a new committee to this deal.',
        position: 'left',
      },
      {
        element: '#committeeFilterButton',
        title: 'Filter Committees',
        intro: 'Use this menu to filter committees and refine the displayed results.',
        position: 'bottom',
      },
      {
        element: '#committeeListTable',
        title: 'Committees List',
        intro:
          'This table displays all committees linked to the deal.<br>' +
          'You can view their <strong>type, date, fund, location, and related deals</strong>.',
        position: 'top',
      },
      {
        element: '#committeeActionsButtons',
        title: 'Committee Actions',
        intro:
          'Use these actions to <strong>edit</strong>, <strong>delete</strong>, or <strong>view the audit history</strong> of a committee.',
        position: 'left',
      },
      {
        element: '#followUpSection',
        title: 'Follow-Ups',
        intro:
          'This section allows you to <strong>manage follow-ups</strong> associated with the current record. ' +
          'Follow-ups help track tasks, decisions, and actions that need to be completed.',
      },
      {
        element: '#addFollowUpBtn',
        title: 'Add Follow-Up',
        intro:
          'Use this button to <strong>add a new follow-up</strong>. ' +
          'Each follow-up can include a description, due date, and status.',
      },
      {
        element: '#followUpTable',
        title: 'Follow-Ups List',
        intro:
          'This table displays all <strong>existing follow-ups</strong>. ' +
          'You can review their details, due dates, and current status.',
      },
      {
        element: '#followUpActions',
        title: 'Manage Follow-Ups',
        intro: 'Use these actions to <strong>edit, delete, or review the history</strong> of a follow-up.',
      },
      // Financial Metrics
      {
        element: '#financialMetricsSection',
        title: 'Financial Metrics',
        intro:
          'Here you can manage, review and analyze the company’s financial indicators such as revenue, profitability and other key metrics.',
        position: 'bottom',
      },
      {
        element: '#importReviewsButton',
        title: 'Import Reviews',
        intro: 'Import review data related to financial metrics.',
        position: 'bottom',
      },

      {
        element: '#importExportMetrics',
        title: 'Import / Export Metrics',
        intro: 'Import financial metrics from external files or export the current metrics data.',
        position: 'bottom',
      },
      {
        element: '#metricsCategorySelector',
        title: 'Metric Category',
        intro:
          'Select the financial metric category you want to display. This allows you to switch between different groups of financial indicators.',
        position: 'bottom',
      },
      {
        element: '#closingDateMetrics',
        title: 'Closing Date',
        intro:
          'Define the fiscal closing date for the company. Use the lock icon to prevent modifications or the unlock icon to allow editing of the closing date.',
        position: 'top',
      },
      {
        element: '#reviewDateSelectorMetrics',
        title: 'Review Date',
        intro: 'Select the review date corresponding to the reporting period you want to analyze.',
        position: 'bottom',
      },

      {
        element: '#speedDialButtonMetrics',
        title: 'Additional Options',
        intro: 'Access additional actions and utilities related to financial metrics.',
        position: 'left',
      },
      {
        element: '#aiInsightButtonMertics',
        title: 'AI Insight',
        intro: 'Generate automated insights using AI based on the current financial metrics displayed.',
        position: 'left',
      },

      {
        element: '#filterButtonMetrics',
        title: 'Filter Metrics',
        intro: 'Open the filter panel to refine the financial metrics displayed.',
        position: 'left',
      },
      {
        element: '#currencySelector',
        title: 'Currency',
        intro: 'Change the currency used to display financial values in the table.',
        position: 'top',
      },
      {
        element: '#metricsAnalysisContentWrapper',
        title: 'AI Analysis Results',
        intro: 'View the insights and analysis generated by the AI based on the selected financial metrics.',
        position: 'left',
      },
      {
        element: '#financialMetricsTable',
        title: 'Financial Metrics Table',
        intro:
          'This table displays all financial metrics and allows you to edit or review values for each reporting period.',
        position: 'top',
      },
      {
        element: '#metricPeriodHeader',
        title: 'Metric Period Columns',
        intro:
          'Each column represents a reporting period. Use the icons to review metrics history, hide the column or access additional options.',
        position: 'bottom',
      },
      {
        element: '#identifierInputSection',
        title: 'Add Period Identifier',
        intro:
          'Use this section to create a new period identifier that will add a new reporting column in the metrics table.',
        position: 'bottom',
      },
      {
        element: '#identifierAdderColumn',
        title: 'Add Reporting Period',
        intro:
          'Use this column to create a new reporting period. Select the date, configure the period identifier and click the add icon to insert a new column into the financial metrics table.',
        position: 'left',
      },
      // ESG SNAPSHOT
      {
        element: '#esgSnapshotSection',
        title: 'ESG Snapshot',
        intro:
          'This section centralizes the <strong>Environmental, Social and Governance (ESG)</strong> information of the deal.<br>' +
          'Review the company ESG context, sustainability indicators and risk monitoring.',
        position: 'bottom',
      },
      {
        element: '#projectCompanyField',
        title: 'ESG Project Information',
        intro:
          'Review the <strong>main ESG context of the project</strong>.<br>' +
          'This includes the <strong>company profile, sector, country, investment details and ESG responsible contact</strong>.',
        position: 'bottom',
      },

      {
        element: '#sectorField',
        title: 'Sector',
        intro:
          'Shows the <strong>company sector</strong> used to contextualize ESG evaluation.<br>' +
          'This value is <strong>automatically retrieved</strong> from the company profile.',
        position: 'bottom',
      },
      {
        element: '#countryField',
        title: 'Country',
        intro:
          'Indicates the <strong>country where the company operates</strong>, helping define the ESG regulatory and environmental context.',
        position: 'bottom',
      },
      {
        element: '#investmentAmountField',
        title: 'Investment Amount',
        intro:
          'Displays the <strong>investment value of the deal</strong>, automatically retrieved from deal information.',
        position: 'bottom',
      },
      {
        element: '#hseDirectorSelector',
        title: 'HSE Director',
        intro:
          'Select the <strong>Health, Safety and Environment responsible person</strong> from the contacts module.',
        position: 'bottom',
      },
      {
        element: '#performanceStandardsSection',
        title: 'Performance Standards',
        intro:
          'Select the <strong>ESG performance standards</strong> applicable to the project such as labor conditions, pollution prevention or biodiversity.',
        position: 'top',
      },
      {
        element: '#sdgSection',
        title: 'Sustainable Development Goals',
        intro: 'Identify which <strong>UN Sustainable Development Goals (SDGs)</strong> the project contributes to.',
        position: 'top',
      },
      {
        element: '#enhancementsSection',
        title: 'Enhancements / Improvements',
        intro: 'Track <strong>ESG improvements and initiatives</strong> implemented during the project lifecycle.',
        position: 'left',
      },
      {
        element: '#visitHistorySection',
        title: 'ESG Visit History',
        intro: 'Record <strong>ESG monitoring activities</strong> such as visits, due diligence or questionnaires.',
        position: 'left',
      },
      {
        element: '#certificationsSection',
        title: 'Certifications',
        intro: 'Manage <strong>ESG certifications</strong> obtained or planned for the company.',
        position: 'left',
      },
      {
        element: '#riskRatingSection',
        title: 'ESG Risk Rating',
        intro:
          'This section evaluates the <strong>ESG risk profile</strong> of the company.<br>' +
          'It includes the <strong>risk category</strong> and scores for <strong>Environment, Social and Governance</strong>, combined into a <strong>Total Score</strong>.',
        position: 'top',
      },
      {
        element: '#incidentsAccidentsSection',
        title: 'Incidents / Accidents',
        intro: 'Record <strong>incidents and accidents</strong> to ensure proper ESG monitoring and traceability.',
        position: 'top',
      },
      {
        element: '#esgFooter',
        title: 'Save Changes',
        intro:
          'Once you finish updating the ESG information, click <strong>Save</strong> to store the changes or <strong>Cancel</strong> to discard them.',
        position: 'top',
      },
      //esg action
      {
        element: '#esgActionWelcome',
        title: 'Action Plan',
        intro:
          'This section allows you to <strong>manage action plans</strong> designed to improve company performance and create value.',
        position: 'top',
      },

      {
        element: '#addESGActionPlan',
        title: 'Add Action Plan',
        intro:
          'Click here to <strong>create a new action plan</strong> to track initiatives, improvements, or strategic actions.',
        position: 'bottom',
      },

      {
        element: '#allESGActionPlan',
        title: 'Action Plan Table',
        intro: 'This table displays all <strong>action plans</strong> associated with the company or operation.',
        position: 'top',
      },

      {
        element: '#esgActionPlan',
        title: 'Action Buttons',
        intro:
          'Use these buttons to <strong>edit</strong>, <strong>delete</strong>, or <strong>view the audit history</strong> of an action plan.',
        position: 'left',
      },
      //impact data
      {
        element: '#impactSectionWelcome',
        title: 'Impact Data',
        intro:
          'This section presents the <strong>Impact Data</strong> used to evaluate the environmental, social and governance performance of a company.',
        position: 'top',
      },

      {
        element: '#addImpactButton',
        title: 'Add Impact',
        intro: 'Click <strong>Add Impact</strong> to create a new impact data entry.',
        position: 'bottom',
      },
      {
        element: '#impactSortParam',
        title: 'Sort Parameter',
        intro: 'Select a parameter to <strong>sort the impact data</strong>.',
        position: 'bottom',
      },

      {
        element: '#impactFilterBtn',
        title: 'Filter Data',
        intro: 'Open filters to refine the displayed impact data.',
        position: 'bottom',
      },

      {
        element: '#impactImportBtn',
        title: 'Import Data',
        intro: 'Import impact data using a file.',
        position: 'bottom',
      },

      {
        element: '#impactDataTable',
        title: 'Impact Data Table',
        intro: 'This table displays all recorded impact data.',
        position: 'top',
      },
      {
        element: '#actionButtonsImpactData',
        title: 'Action Buttons',
        intro:
          'Use these buttons to <strong>edit</strong>, <strong>delete</strong>, or <strong>view the audit history</strong> of the impact data.',
        position: 'top',
      },
      //forum
      {
        element: '#forumPostSection',
        title: 'Forum Posts',
        intro:
          'This section displays <strong>all posts related to the deal</strong>.<br>Browse posts, open discussions by clicking a title, or create a new post using the <strong>Add Post</strong> button.',
        position: 'top',
      },
      {
        element: '#addForumPostBtn',
        title: 'Add a Post',
        intro: 'Use this button to <strong>create a new post</strong>.',
        position: 'left',
      },
      {
        element: '#forumPostsList',
        title: 'Forum Posts',
        intro: 'Browse the <strong>latest posts shared by users</strong>.',
        position: 'top',
      },
      {
        element: '#openPostDiscussion',
        title: 'Open a Discussion',
        intro: 'Click the <strong>post title</strong> to view comments and join the discussion.',
        position: 'top',
      },
      //comments posts
      {
        element: '#postContentSection',
        title: 'Discussion view',
        intro:
          'Welcome to the <strong>discussion view</strong>.<br>Here you can read the post, explore comments, and interact with the community.',
        position: 'top',
      },
      {
        element: '#followPostButton',
        title: 'Post Actions',
        intro:
          'Use the <strong>star</strong> to follow or unfollow this discussion.<br>If you are the owner, you can also manage the post using the <strong>options menu</strong>.',
        position: 'left',
      },
      {
        element: '#commentFooter',
        title: 'Write a Comment',
        intro: 'Use this section to <strong>write and post your comment</strong>.',
        position: 'top',
      },
      {
        element: '#commentDocumentUpload',
        title: 'Attach Files',
        intro: 'You can upload <strong>files or media</strong> to support your comment.',
        position: 'left',
      },
      {
        element: '#postCommentButton',
        title: 'Post Comment',
        intro: 'Click here to <strong>publish your comment</strong> and join the discussion.',
        position: 'top',
      },
      {
        element: '#generalFooter',
        title: 'Finalize',
        intro: 'Click <strong>Save</strong> to apply your changes or <strong>Cancel</strong> to discard them.',
        position: 'top',
      },
    ],
  },
  nominalValue: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to the <strong>Nominal Value</strong> section.<br>Here you can define the <strong>nominal value characteristics</strong> of the instrument.',
        position: 'top',
      },
      {
        element: '#nominalValueSection',
        title: 'Nominal Value',
        intro: 'This section allows you to manage the <strong>nominal value information</strong> of the instrument.',
        position: 'top',
      },
      {
        element: '#nominalValuePeriod',
        title: 'Nominal Value Period',
        intro:
          'Define the <strong>period of validity</strong> of the nominal value by selecting the start and end dates.',
        position: 'top',
      },
      {
        element: '#nominalValueAmount',
        title: 'Nominal Value',
        intro: 'Enter the <strong>nominal value of the instrument</strong>.',
        position: 'top',
      },
      {
        element: '#saveNominalValue',
        title: 'Save',
        intro: 'Click here to <strong>save the nominal value information</strong>.',
        position: 'top',
      },
    ],
  },
  votingRights: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to the <strong>Voting Rights</strong> section.<br>Here you can define the <strong>voting rights associated with the instrument</strong>.',
        position: 'top',
      },
      {
        element: '#votingRightsSection',
        title: 'Voting Rights',
        intro:
          'This section allows you to manage the <strong>voting rights characteristics</strong> of the instrument.',
        position: 'top',
      },
      {
        element: '#votingRightsFromDate',
        title: 'Validity Period',
        intro:
          'Define the <strong>period during which the voting rights apply</strong> by selecting the start and end dates.',
        position: 'top',
      },
      {
        element: '#votingRightsPerShare',
        title: 'Voting Rights per Share',
        intro: 'Enter the <strong>number of voting rights attached to each share</strong>.',
        position: 'top',
      },
      {
        element: '#saveVotingRights',
        title: 'Save',
        intro: 'Click here to <strong>save the voting rights information</strong>.',
        position: 'top',
      },
    ],
  },
  review: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to the <strong>Review</strong> section.<br>Here you can record and manage review information related to the deal.',
        position: 'top',
      },
      {
        element: '#reviewDate',
        title: 'Review Date',
        intro: 'Select the <strong>date of the review</strong>.',
        position: 'top',
      },
      {
        element: '#reviewDescription',
        title: 'Review Description',
        intro: 'Provide additional <strong>details or comments</strong> about the review.',
        position: 'top',
      },
      {
        element: '#addReviewSection',
        title: 'Add Review',
        intro: 'Use this option to <strong>add multiple review entries</strong> when needed.',
        position: 'top',
      },
      {
        element: '#saveList',
        title: 'Save',
        intro: 'Click here to <strong>save the review information</strong>.',
        position: 'top',
      },
    ],
  },
  optionCharacteristics: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to the <strong>Option Characteristics</strong> section.<br>Here you can define the key parameters of the option instrument.',
        position: 'top',
      },
      {
        element: '#optionSection',
        title: 'Option Information',
        intro: 'This section allows you to configure the <strong>main characteristics of the option</strong>.',
        position: 'top',
      },
      {
        element: '#optionType',
        title: 'Option Type',
        intro: 'Select the <strong>type of option</strong> applicable to the instrument.',
        position: 'top',
      },
      {
        element: '#optionFromDate',
        title: 'Validity Period',
        intro: 'Define the <strong>period during which the option is valid</strong>.',
        position: 'top',
      },
      {
        element: '#saveOption',
        title: 'Save',
        intro: 'Click here to <strong>save the option characteristics</strong>.',
        position: 'top',
      },
    ],
  },
  manageShareholding: {
    steps: [
      {
        title: 'Welcome to Shareholding Management',
        intro: 'This guide will help you define the <strong>shareholding structure</strong> and save the information.',
        position: 'top',
      },
      {
        element: '#shareholdingMainSection',
        title: 'Shareholding Information',
        intro:
          'Define the <strong>main shareholding details</strong> including share capital, number of shares, board seats and equity percentage.',
        position: 'top',
      },
      {
        element: '#saveShareholding',
        title: 'Save Changes',
        intro: 'Click <strong>Save</strong> to store the shareholding information.',
        position: 'top',
      },
    ],
  },
  expectedExitOutlook: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'This form allows you to define a <strong>specific exit scenario</strong> for the deal.<br>You can specify the <strong>start date of the exit process</strong>, the <strong>expected exit type</strong>, and the <strong>projected exit multiple</strong>.',
        position: 'top',
      },

      {
        element: '#expectedExitDateSection',
        title: 'Start Process Date',
        intro: 'Select the <strong>date when the exit preparation process starts</strong>.',
        position: 'top',
      },
      {
        element: '#expectedExitTypesSection',
        title: 'Expected Exit Type',
        intro: 'Choose one or several <strong>exit types</strong> describing the planned exit strategy.',
        position: 'top',
      },
      {
        element: '#expectedExitMultipleSection',
        title: 'Exit Multiple',
        intro: 'Provide the <strong>expected exit multiple</strong> for this scenario.',
        position: 'top',
      },
      {
        element: '#expectedExitFooter',
        title: 'Save Exit Entry',
        intro: 'Click <strong>Save</strong> to store the exit entry or <strong>Cancel</strong> to close the form.',
        position: 'top',
      },
    ],
  },
  apsRiskOpportunity: {
    steps: [
      {
        element: '#apsRiskOpportunityTable',
        title: 'Risks and Opportunities',
        intro: 'Define the <strong>ESG risks and opportunities</strong> associated with each performance standard.',
        position: 'top',
      },
      {
        element: '#apsAiAutofillButton',
        title: 'AI Autofill',
        intro:
          'Automatically generate <strong>risks and opportunities</strong> using AI based on the selected standards.',
        position: 'left',
      },
      {
        element: '#apsFooter',
        title: 'Save Changes',
        intro:
          'Click <strong>Save</strong> to store the information or <strong>Cancel</strong> to discard the changes.',
        position: 'top',
      },
    ],
  },
  addCommittee: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to the <strong>Add Committee</strong> tutorial.<br>' +
          'Here you can create a new committee and link it to the relevant investment entities.',
        position: 'top',
      },
      {
        element: '#committeeForm',
        title: 'Committee Form',
        intro: 'Fill in the <strong>committee meeting information</strong> to define the meeting context.',
        position: 'top',
      },
      {
        element: '#committeeMeetingType',
        title: 'Meeting Type',
        intro: 'Select the <strong>type of committee meeting</strong> such as COD, COPRO, or Investment Committee.',
        position: 'bottom',
      },
      {
        element: '#committeeDate',
        title: 'Meeting Date',
        intro: 'Choose the <strong>date of the committee meeting</strong>.',
        position: 'bottom',
      },
      {
        element: '#committeeEntities',
        title: 'Committee Details',
        intro: 'Specify the <strong>location, participants, fund, deal, or company</strong> related to this committee.',
        position: 'top',
      },
      {
        element: '#committeeDocuments',
        title: 'Documents',
        intro: 'Upload the <strong>documents related to this committee meeting</strong>.',
        position: 'top',
      },
      {
        element: '#committeeFooterSection',
        title: 'Finalize',
        intro: 'Click <strong>Save</strong> to create the committee or <strong>Cancel</strong> to exit without saving.',
        position: 'top',
      },
    ],
  },
  managePeriodIdentifier: {
    steps: [
      {
        title: 'Welcome to Period Identifier Configuration',
        intro:
          'Create and manage <strong>period identifiers</strong><br>' +
          'These identifiers are used to <strong>structure financial metrics</strong><br>' +
          'by <strong>scenario</strong> and <strong>reporting period</strong>',
        position: 'top',
      },

      {
        element: '#identifierAutoComplete',
        title: 'Identifier',
        intro:
          'Define the <strong> identifier</strong><br>' +
          'representing the reporting period<br>' +
          'You can <strong>search</strong> or <strong>enter a new value</strong>',
        position: 'bottom',
      },

      {
        element: '#datePeriodSelector',
        title: 'Date or Period',
        intro:
          'Choose how the identifier is structured<br>' +
          '<strong>Date</strong> → specific day<br>' +
          '<strong>Period</strong> → month, quarter, or year',
        position: 'bottom',
      },

      {
        element: '#periodTypeSelector',
        title: 'Period Structure',
        intro:
          'Define the <strong>period structure</strong><br>' +
          'Select the type: <strong>Month, Quarter, Half-Year or Annual</strong><br>' +
          'Then provide <strong>value and year</strong> to build the identifier',
        position: 'top',
      },

      {
        element: '#scenarioSelector',
        title: 'Scenario',
        intro: 'Assign a <strong>financial scenario</strong><br>' + 'This links the identifier to a business context',
        position: 'bottom',
      },

      {
        element: '#footerIdentifier',
        title: 'Save Identifier',
        intro: 'Click <strong>Save</strong> to confirm<br>' + 'or <strong>Cancel</strong> to discard changes',
        position: 'top',
      },
    ],
  },
  addOtherCommitteeLocation: {
    steps: [
      {
        title: 'Welcome To Add New Location',
        intro:
          'If the location you need is not available, you can create a <strong>new committee location</strong> here.',
        position: 'top',
      },
      {
        element: '#newCommitteeLocationValue',
        title: 'Location Name',
        intro: 'Enter the <strong>name of the new committee location</strong> you want to add.',
        position: 'bottom',
      },
      {
        element: '#newCommitteeLocationFooter',
        title: 'Finalize',
        intro:
          'Click <strong>Save</strong> to create the new location or <strong>Cancel</strong> to exit without saving.',
        position: 'top',
      },
    ],
  },
  manageParticipant: {
    steps: [
      {
        element: '#participantForm',
        title: 'Manage Participant',
        intro: 'Use this form to <strong>manage a participant</strong> associated with the record.',
      },
      {
        element: '#participantSelector',
        title: 'Participant',
        intro: 'Select the <strong>participant to associate</strong> from the available list.',
      },
      {
        element: '#participantFooter',
        title: 'Finalize',
        intro: 'Click <strong>Save</strong> to apply the changes or <strong>Cancel</strong> to exit without saving.',
      },
    ],
  },
  manageFollowUp: {
    steps: [
      {
        element: '#followUpForm',
        title: 'Manage Follow-Up',
        intro:
          'Use this form to <strong>manage a follow-up record</strong>, including related topics, decisions, actions, and supporting documents.',
      },
      {
        element: '#followUpTopic',
        title: 'Topic',
        intro: 'Select or manage the <strong>topic associated with this follow-up</strong>.',
      },
      {
        element: '#followUpDeal',
        title: 'Deal',
        intro: 'Select the <strong>related item or deal</strong> linked to this follow-up.',
      },
      {
        element: '#followUpDecision',
        title: 'Decision',
        intro: 'Choose the <strong>decision associated with this follow-up</strong>.',
      },
      {
        element: '#followUpDiscussion',
        title: 'Discussion',
        intro: 'Provide additional <strong>details, notes, or discussion points</strong> related to this follow-up.',
      },
      {
        element: '#followUpActionsSection',
        title: 'Recommendations',
        intro:
          'Use this section to manage recommendations related to this follow-up.</br>Click the <strong>Add</strong> button to add a new recommendation.',
      },
      {
        element: '#followUpConditionsSection',
        title: 'Conditions',
        intro:
          'Manage <strong>conditions or requirements</strong> associated with this follow-up.</br>Click the <strong>Add</strong> button to add a new condition.',
      },
      {
        element: '#followUpDocuments',
        title: 'Documents',
        intro: 'Upload or manage <strong>supporting documents</strong> related to this follow-up.',
      },
      {
        element: '#followUpFooter',
        title: 'Finalize',
        intro: 'Click <strong>Save</strong> to apply the changes or <strong>Cancel</strong> to exit without saving.',
      },
    ],
  },
  manageContact: {
    steps: [
      {
        title: 'Welcome to Add Contact',
        intro: 'This guide will help you <strong>add contacts to the entity</strong> and define their category.',
        position: 'top',
      },
      {
        element: '#contactSelector',
        title: 'Select Contacts',
        intro:
          'Search and select the <strong>contacts to associate</strong>. You can also create a <strong>new contact</strong> using the add button.',
        position: 'top',
      },
      {
        element: '#contactCategory',
        title: 'Contact Category',
        intro: 'Choose a <strong>category</strong> to define the role of the selected contacts.',
        position: 'top',
      },
      {
        element: '#savecontact',
        title: 'Save',
        intro: 'Click <strong>Save</strong> to store the contact association.',
        position: 'top',
      },
    ],
  },
  manageDealSource: {
    steps: [
      {
        title: 'Welcome to Deal Source',
        intro: 'This guide will help you define the <strong>source of the deal</strong> and categorize it.',
        position: 'top',
      },
      {
        element: '#dealSourceSelector',
        title: 'Deal Source',
        intro:
          'Search and select the <strong>entity that introduced the deal</strong>, such as a fund, investor, company, or contact.',
        position: 'top',
      },
      {
        element: '#dealSourceType',
        title: 'Source Type',
        intro: 'Choose the <strong>type of source</strong> to better classify how the deal was originated.',
        position: 'top',
      },
      {
        element: '#saveDealSource',
        title: 'Save',
        intro: 'Click <strong>Save</strong> to store the deal source information.',
        position: 'top',
      },
    ],
  },
  presenceForm: {
    steps: [
      {
        element: '#presenceForm',
        title: 'Manage Presence',
        intro:
          'Use this form to <strong>manage participant presence</strong> and define signature or approval decisions.',
      },
      {
        element: '#presenceMember',
        title: 'Participant',
        intro: 'Select the <strong>participant concerned by this presence record</strong>.',
      },
      {
        element: '#presenceTitle',
        title: 'Title',
        intro: 'This field displays the <strong>role or title of the selected participant</strong>.',
      },
      {
        element: '#presenceGroupTitle',
        title: 'Group Title',
        intro: 'Shows the <strong>participant title within the related group or committee</strong>.',
      },
      {
        element: '#presenceSubjects',
        title: 'Subjects',
        intro: 'Use this section to <strong>manage signature and approval decisions</strong> for the listed subjects.',
      },
      {
        element: '#presenceFooter',
        title: 'Finalize',
        intro: 'Click <strong>Save</strong> to apply the changes or <strong>Cancel</strong> to exit without saving.',
      },
    ],
  },
  addInstrument: {
    steps: [
      {
        title: 'Welcome To Add Instrument',
        intro: 'Create a new financial instrument by defining its profile and related information.',
        position: 'top',
      },
      {
        element: '#instrumentProfileSection',
        title: 'Instrument Profile',
        intro: 'Enter the instrument name, select its type, and define its currency.',
        position: 'top',
      },
      {
        element: '#instrumentCompanySection',
        title: 'Company Information',
        intro: 'Select the related company, confirm the company currency, and define the short code.',
        position: 'top',
      },
      {
        element: '#instrumentFooterSection',
        title: 'Finalize',
        intro: 'Click Save to create the instrument or Cancel to exit without saving.',
        position: 'top',
      },
    ],
  },
  addInstrumentDueDate: {
    steps: [
      {
        element: '#addDueDateWelcomeSection',

        title: 'Welcome To Interest Due Date',
        intro: 'Define how interest is calculated, over which period it applies, and how frequently it is paid.',
        position: 'top',
      },
      {
        element: '#interestRateGroup',
        title: 'Rate Definition',
        intro: 'Define the rate type and the percentage applied.',
        position: 'top',
      },
      {
        element: '#interestScheduleGroup',
        title: 'Interest Period',
        intro: 'Define the start and end dates of the interest application.',
        position: 'top',
      },
      {
        element: '#interestPeriodicityField',
        title: 'Interest Periodicity',
        intro: 'Select how often the interest is paid (Monthly, Quarterly, Semi-Annual, Annual…).',
        position: 'top',
      },
      {
        element: '#interestCommentsSection',
        title: 'Additional Notes',
        intro: 'Add optional comments if needed.',
        position: 'top',
      },
      {
        element: '#interestFooterSection',
        title: 'Finalize',
        intro: 'Save to confirm or Cancel to exit.',
        position: 'top',
      },
    ],
  },
  addRepaymentDateInstrument: {
    steps: [
      {
        title: 'Welcome To Repayment Schedule',
        intro: 'Define how the instrument will be repaid over time.',
        position: 'top',
      },
      {
        element: '#repaymentStructureGroup',
        title: 'Repayment Structure',
        intro: 'Select the amortization type and repayment periodicity.',
        position: 'top',
      },
      {
        element: '#repaymentPeriodGroup',
        title: 'Repayment Period',
        intro: 'Define the start and end dates of the repayment.',
        position: 'top',
      },
      {
        element: '#gracePeriodGroup',
        title: 'Grace Period',
        intro: 'Set an optional grace period before repayments begin.',
        position: 'top',
      },
      {
        element: '#repaymentKpiSection',
        title: 'KPI Milestones',
        intro: 'Define milestones if amortization type is set to Other.',
        position: 'top',
      },
      {
        element: '#repaymentCommentsSection',
        title: 'Additional Notes',
        intro: 'Add optional comments related to the repayment plan.',
        position: 'top',
      },
      {
        element: '#repaymentFooterSection',
        title: 'Finalize',
        intro: 'Save to confirm or Cancel to exit.',
        position: 'top',
      },
    ],
  },
  editInstrument: {
    steps: [
      {
        title: 'Welcome To Instrument Edit',
        intro: 'Here you can edit the selected financial instrument.',
        position: 'top',
      },
      {
        element: '#instrumentEditFormat',
        title: 'Instrument Sections',
        intro: 'The instrument is organized into Profile, Standard Characteristics, and Specific Characteristics tabs.',
        position: 'bottom',
      },
      // profile tab
      {
        element: '#instrumentProfileTab',
        title: 'Profile',
        intro: 'The Profile tab contains the main information of the instrument.',
        position: 'bottom',
      },
      {
        element: '#addocument',
        title: 'Documents',
        intro: 'You can upload or manage documents related to this instrument here.',
        position: 'top',
      },
      // standard tab
      {
        element: '#instrumentStandardTab',
        title: 'Standard Characteristics',
        intro: 'This tab contains standard characteristics depending on the instrument type.',
        position: 'bottom',
      },
      {
        element: '#interestDueDate',
        title: 'Interest Due Dates',
        intro: 'Manage the interest due dates for this instrument.',
        position: 'bottom',
      },
      {
        element: '#addInterestDueDate',
        title: 'Add Entry',
        intro: 'Use this button to add a new interest due date.',
        position: 'left',
      },
      {
        element: '#repaymentDates',
        title: 'Repayment Dates',
        intro: 'Manage the repayment dates for this instrument and add new one using the add button.',
        position: 'bottom',
      },
      //specific tab
      {
        element: '#instrumentSpecificTab',
        title: 'Specific Characteristics',
        intro: 'This section contains advanced or specific characteristics based on the instrument type.',
        position: 'bottom',
      },
      {
        element: '#instrumentEditFooter',
        title: 'Finalize',
        intro: 'Click Save to apply changes or Cancel to exit without saving.',
        position: 'top',
      },
    ],
  },
  detailsnapshot: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for the detail snapshot  module in Quest',
        position: 'top',
      },
      {
        element: '#indicators',
        title: 'indicators Section ',
        intro: 'This is the indicators section',
        position: 'top',
      },
      {
        element: '#showworkflow',
        title: 'Show workflow',
        intro: 'Click here to show a workflow',
        position: 'top',
      },
      {
        element: '#overviewTab',
        title: 'Overview Tab',
        intro:
          'The Overview tab provides comprehensive information about the company with which the deal is created. \n' +
          'It includes essential details about the company, along with key performance indicators (KPIs) and financial information related to the deal. \n' +
          "It serves as high-level summary of the deal's status.",
        position: 'top',
      },
      {
        element: '#activitieSTAB',
        title: 'Activities and Meetings Tab',
        intro:
          'The Activities and Meetings tab tracks all the relevant activities and meetings associated with the deal.\n' +
          ' It includes a record of events, negotiations, and Pre transaction meetings held in the context of the deal.',
        position: 'top',
      },
      {
        element: '#ContactSTab',
        title: 'Contacts Tab',
        intro: 'Here is the list of employees working in the company with which the deal is created.',
        position: 'top',
      },
      {
        element: '#stakeholdersTab',
        title: 'Stakeholders Tab',
        intro:
          'The Stakeholders tab outlines external parties and entities involved in the deal. It includes consultants, legal advisors, auditors or any other stakeholders relevant to the deal.\n',
        position: 'top',
      },
      {
        element: '#reltaedDealTab',
        title: 'Related Deals Tab',
        intro: 'The Related Deals tab displays other deals created with the same company and follow on investments.',
        position: 'top',
      },
      {
        element: '#sharholdersTab',
        title: 'Shareholders And Governance Tab',
        intro:
          '  The Shareholders and Governance tab details information about the shareholders involved in the deal and the governance structure.\n',
        position: 'top',
      },
      {
        element: '#CoInvestorTab',
        title: 'Co-Investors Tab',
        intro:
          'The Co-Investors tab lists individuals or companies that are co-investors in the deal. It includes details about their investment contributions.',
        position: 'top',
      },
      {
        element: '#phasehistoryTab',
        title: 'Phase History Tab',
        intro: 'The Phase History tab records the completion dates of each step in the workflow.',
        position: 'top',
      },
      {
        element: '#DocumentsTab',
        title: 'Documents Tab',
        intro:
          'The Documents tab serves as a repository for all relevant documents related to the deal. It includes contracts, legal agreements, Due Diligence Reports, and any other pertinent documentation.',
        position: 'top',
      },

      //contacts
      {
        element: '#allContacts',
        title: 'Contact List',
        intro: 'Here you can find the list of associated with Deal flow companies.',
        position: 'top',
      },
      {
        element: '#addContact',
        title: 'Add Contact.',
        intro: 'Click here to add a contact',
        position: 'top',
      },
      {
        element: '#editcontact',
        title: 'Edit Contact',
        intro: "Here's an easy way to edit a contact",
        position: 'top',
      },
      {
        element: '#deletecontact',
        title: 'Delete Contact',
        intro: ' Click here to delete a contact.',
        position: 'top',
      },
      {
        element: '#auditContact',
        title: 'Audit',
        intro: 'Click here to see the list of audits. ',
        position: 'top',
      },

      //stakeholders
      {
        element: '#allstakeholders',
        title: 'stakeholders List',
        intro: '  Here you can find the list of  all stakeholder',
        position: 'top',
      },
      {
        element: '#addstakeholder',
        title: 'Add stakeholder',
        intro: 'Click here to add stakeholder',
        position: 'top',
      },
      {
        element: '#editstakeholder',
        title: 'Edit stakeholder',
        intro: " Here's an easy way to edit a stakeholder",
        position: 'top',
      },
      {
        element: '#deletestakeholder',
        title: 'Delete stakeholder',
        intro: 'Click here to delete stakeholder',
        position: 'top',
      },
      {
        element: '#auditstakeholder',
        title: 'Audit',
        intro: 'Click here to see the list of audits. ',
        position: 'top',
      },
      //fee
      {
        element: '#allFees',
        title: ' Fees List',
        intro: ' Here you can find the list of fees ',
        position: 'top',
      },
      {
        element: '#addFee',
        title: 'Add Fee',
        intro: 'Click here to add fee',
        position: 'top',
      },
      {
        element: '#editFee',
        title: 'edit Fee.',
        intro: " Here's an easy way to edit a fee",
        position: 'top',
      },
      {
        element: '#removeFee',
        title: 'Delete Fee',
        intro: 'Click here to delete a fee',
        position: 'top',
      },
      {
        element: '#auditFee',
        title: 'Audit',
        intro: 'Click here to see the list of audits. ',
        position: 'top',
      },
      //
      {
        element: '#addContact2',
        title: 'Add Contact',
        intro: " If the contact isn't registered, you can add it quickly from here.",
        position: 'top',
      },
      {
        element: '#addcompany',
        title: 'Add Company',
        intro: " If the company isn't registered, you can add it quickly from here.",
        position: 'top',
      },
      {
        element: '#nextstepfundraising',
        title: ' Next sSep FundRaising Fieldset  ',
        intro: 'This is the fieldset of next step fundRaising',
        position: 'top',
      },
      {
        element: '#addaction',
        title: 'Add Action',
        intro: 'Click here to add a new action ',
        position: 'top',
      },
      {
        element: '#addFundRaisingActivity',
        title: 'Add FundRaising Activity',
        intro: ' Click here to add a new fundRaising activity ',
        position: 'top',
      },
      {
        element: '#fundRaisingActivitiesTable',
        title: ' FundRaising Activities List',
        intro: ' Here you can find the list of fundRaising activities ',
        position: 'top',
      },
      {
        element: '#filtre',
        title: 'Filter Search',
        intro: 'Click here to filter your results.',
        position: 'top',
      },
      {
        element: '#editfundRaisingActivity',
        title: 'Edit FundRaisingActivity.',
        intro: " Here's an easy way to edit a fundRaising activity",
        position: 'top',
      },
      {
        element: '#removefundRaisingActivity',
        title: 'Delete FundRaising Activity.',
        intro: 'Click here to delete a fundRaising activity',
        position: 'top',
      },
      {
        element: '#auditfundRaisingActivity',
        title: 'Audit',
        intro: 'Click here to see the list of audits. ',
        position: 'top',
      },
    ],
  },
  editCustomChecklist: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This tutorial explains how to complete the <strong>Checklist section</strong>.',
        position: 'top',
      },
      {
        element: '#checklistContainer',
        title: 'Checklist Section',
        intro:
          'Use this section to <strong>progressively complete the investment checklists</strong>.<br>Each checklist item ensures key elements of the deal are verified.',
        position: 'top',
      },
      {
        element: '#checklistDropdowns',
        title: 'Checklist Questions',
        intro:
          'Answer the checklist questions using the dropdowns.<br>This includes <strong>Eligibility, Call, ESG and Disbursement</strong> checks.',
        position: 'top',
      },
      {
        element: '#footerChecklist',
        title: 'Checklist Actions',
        intro:
          'Use these buttons to <strong>save or submit your checklist</strong>.<br>You can save partially and return later to complete missing information.',
        position: 'top',
      },
    ],
  },
  viewChecklist: {
    steps: [],
  },
  openObserver: {
    steps: [],
  },
  addStakeholder: {
    steps: [
      {
        title: 'Welcome to Stakeholder Management',
        intro:
          'This guide will help you <strong>add or edit a stakeholder</strong> by selecting the entity, defining its role, and saving the information.',
        position: 'top',
      },
      {
        element: '#formstakeholder',
        title: 'Stakeholder Form',
        intro: 'Use this form to <strong>manage stakeholder information</strong> associated with the deal.',
        position: 'top',
      },
      {
        element: '#stakeholderSelector',
        title: 'Select Stakeholder',
        intro:
          'Search and select the <strong>entity acting as stakeholder</strong> (company, contact, or other entity). If the entity does not exist, you can <strong>add a new company or contact directly</strong> from here.',
        position: 'top',
      },
      {
        element: '#stakeholderRole',
        title: 'Stakeholder Role',
        intro: 'Assign the <strong>role of the stakeholder</strong> in the deal.',
        position: 'top',
      },
      {
        element: '#stakeholderCustomFields',
        title: 'Additional Information',
        intro: 'Complete any <strong>additional or custom fields</strong> related to the stakeholder.',
        position: 'top',
      },
      {
        element: '#saveStakeholder',
        title: 'Save Changes',
        intro: 'Click <strong>Save</strong> to apply the stakeholder changes.',
        position: 'top',
      },
    ],
  },
  addShareholder: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This tutorial guides you through the shareholder management form.',
        position: 'top',
      },
      {
        element: '#formShareholder',
        title: 'Shareholder Form',
        intro: 'Use this form to manage shareholder information and ownership details.',
        position: 'top',
      },
      {
        element: '#shareholderNameField',
        title: 'Name',
        intro: 'Search and select an existing contact or company, or add a new one.',
        position: 'top',
      },
      {
        element: '#shareholderTypeField',
        title: 'Shareholder Type',
        intro: 'Select the shareholder type.',
        position: 'top',
      },
      {
        element: '#shareholderSharesField',
        title: 'Number of Shares',
        intro: 'Enter the number of shares. Ownership percentage is calculated automatically.',
        position: 'top',
      },
      {
        element: '#shareholderVotingSection',
        title: 'Voting Rights',
        intro: 'Define whether this shareholder has voting rights and specify the number if applicable.',
        position: 'top',
      },
      {
        element: '#shareholderUboSection',
        title: 'Ultimate Beneficial Owner',
        intro: 'Indicate whether this shareholder is the ultimate beneficial owner of the shares.',
        position: 'top',
      },
      {
        element: '#shareholderDocumentsSection',
        title: 'Documents',
        intro: 'Upload and manage supporting documents related to this shareholder.',
        position: 'top',
      },
      {
        element: '#shareholderHistorySection',
        title: 'Shares History',
        intro: 'View historical share records associated with this shareholder.',
        position: 'top',
      },
      {
        element: '#saveShareholderButton',
        title: 'Save Changes',
        intro: 'Click here to confirm and save the information.',
        position: 'top',
      },
    ],
  },
  AddOperation: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for the add operation module in Quest',
        position: 'top',
      },
      {
        element: '#formevent',
        title: ' Add Event Form',
        intro: 'This is the form of event',
        position: 'top',
      },
      {
        element: '#saveevent ',
        title: 'Save New Event',
        intro: ' Click to save the new event ',
        position: 'top',
      },
    ],
  },
  addStructure: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for the add capTable module in Quest',
        position: 'top',
      },
      {
        element: '#formcaptable',
        title: ' Add Stakeholder Form',
        intro: 'This is the form of stakeholder',
        position: 'top',
      },
      {
        element: '#savecaptable ',
        title: 'Save New Stakeholder',
        intro: ' Click to save the new stakeholder ',
        position: 'top',
      },
    ],
  },
  addAffiliate: {
    steps: [
      {
        title: 'Welcome to Affiliate Management',
        intro:
          'This guide will help you manage affiliate information.<br>' +
          'You can create a new affiliate or update an existing one by defining the company, hold percentage, activity and board representatives.',
        position: 'top',
      },
      {
        element: '#formaffiliate',
        title: 'Affiliate Form',
        intro:
          'Use this form to define the <strong>affiliate entity</strong> and its related information.<br>' +
          'You can select the company, specify the hold percentage, define the activity and manage board representatives.',
        position: 'top',
      },
      {
        element: '#addcontactAffiliate2',
        title: 'Board Representatives',
        intro:
          'Add <strong>board representatives</strong> associated with this affiliate.<br>' +
          'If the contact does not exist, you can create it directly from here.',
        position: 'top',
      },
      {
        element: '#saveaffiliate',
        title: 'Save Changes',
        intro: 'Click <strong>Save</strong> to apply and store the affiliate information.',
        position: 'top',
      },
    ],
  },
  addGovernance: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for the add  board of directors module in Quest',
        position: 'top',
      },
      {
        element: '#formGovernance',
        title: ' Board Of Directors Form',
        intro: 'this is the form of board of directors',
        position: 'top',
      },
      {
        element: '#addcontactGovernance',
        title: 'Add Contact',
        intro: " If the contact isn't registered, you can add it quickly from here. ",
        position: 'top',
      },
      {
        element: '#addcompanyGovernance',
        title: 'Add Company',
        intro: " If the company isn't registered, you can add it quickly from here. ",
        position: 'top',
      },
      {
        element: '#addcompanyGovernance2',
        title: 'Add Company',
        intro: " If the company isn't registered, you can add it quickly from here. ",
        position: 'top',
      },
      {
        element: '#addcontactGovernance2',
        title: 'Add Contact',
        intro: " If the contact isn't registered, you can add it quickly from here. ",
        position: 'top',
      },
      {
        element: '#saveGovernance',
        title: 'Save New Affiliate',
        intro: ' Click to save the new affiliate ',
        position: 'top',
      },
    ],
  },
  addcoinvestor: {
    steps: [
      {
        title: 'Welcome to Co-Investor Management',
        intro: 'This guide will help you <strong>add or update a co-investor</strong> associated with the deal.',
        position: 'top',
      },
      {
        element: '#formco-investor',
        title: 'Co-Investor Form',
        intro:
          'Use this form to manage co-investor information.<br>' +
          'You can select the co-investor entity, define participation status, currency, amount and additional details.',
        position: 'top',
      },
      {
        element: '#saveco-investor',
        title: 'Save Co-Investor',
        intro: 'Click <strong>Save</strong> to store the co-investor information and associate it with the deal.',
        position: 'top',
      },
    ],
  },
  addMeeting: {
    steps: [
      {
        title: 'Welcome to Meeting Management',
        intro:
          'This guide will help you <strong>create or update a meeting</strong> by defining the meeting details, associated entities, related documents, and saving the information.',
        position: 'top',
      },
      {
        element: '#formMeeting',
        title: 'Meeting Information',
        intro:
          'Provide the <strong>meeting details</strong> such as the date, type, participants, and subject to describe the purpose and context of the meeting.',
        position: 'top',
      },
      {
        element: '#addcontactMeeting',
        title: 'Associated Entities',
        intro:
          'Add the <strong>entities associated with the meeting</strong>. If an entity is not yet registered, it can be created directly from here.',
        position: 'top',
      },
      {
        element: '#adddocumentMeeting',
        title: 'Supporting Documents',
        intro:
          'Attach <strong>documents related to the meeting</strong>, such as agendas, reports, or supporting materials.',
        position: 'top',
      },
      {
        element: '#saveMeeting',
        title: 'Save Changes',
        intro: 'Click <strong>Save</strong> to store the meeting and apply the changes.',
        position: 'top',
      },
    ],
  },
  addAction: {
    steps: [
      {
        title: 'Welcome to Action Management',
        intro:
          'This guide helps you <strong>create or update an action</strong> to manage tasks, responsibilities, and follow-up items associated with activities or meetings.',
        position: 'top',
      },
      {
        element: '#formAction',
        title: 'Action Information',
        intro:
          'Provide the <strong>action details</strong>, including the date, note, and comment describing the objective and context of the action.',
        position: 'top',
      },
      {
        element: '#actionOwners',
        title: 'Responsible Entities',
        intro:
          'Assign the <strong>entities responsible for this action</strong>. These entities will be associated with the execution and follow-up of the task.',
        position: 'top',
      },
      {
        element: '#actionProgress',
        title: 'Progress Tracking',
        intro:
          'Update the <strong>progress level</strong> to reflect the current status of the action and monitor its completion.',
        position: 'top',
      },
      {
        element: '#saveAction',
        title: 'Save Changes',
        intro: 'Click <strong>Save</strong> to store the action and apply the changes.',
        position: 'top',
      },
    ],
  },
  editProcess: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'This tutorial presents the <strong>Edit Process module</strong> in Quest.<br>You will see how to monitor and manage the workflow execution.',
        position: 'top',
      },
      {
        element: '#Information',
        title: 'Process Information',
        intro:
          'This section displays the <strong>main information</strong> of the workflow.<br>It includes the <strong>process name, status and related deal</strong>.',
        position: 'top',
      },
      {
        element: '#pauseProcessLaunchedProcess',
        title: 'Pause Process',
        intro: 'Click here to <strong>temporarily pause</strong> the running workflow process.',
        position: 'top',
      },
      {
        element: '#stopProcessLaunchedProcess',
        title: 'Stop Process',
        intro: 'Click here to <strong>permanently stop</strong> the workflow process.',
        position: 'top',
      },
      {
        element: '#steps',
        title: 'Workflow Steps',
        intro:
          'This section displays the <strong>ordered list of workflow steps</strong>.<br>Select a step to view its <strong>documents, validation tasks or comments</strong>.',
        position: 'top',
      },
      {
        element: '#stepDetails',
        title: 'Step Details',
        intro:
          'This section contains <strong>mandatory information</strong> required to proceed about the <strong>deal and the company</strong>.',
        position: 'top',
      },
    ],
  },
  launchExceptionalProcess: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to the <strong>Launch Exceptional Process</strong> module.<br>This guide will help you <strong>select, review, and launch</strong> the appropriate workflow process.',
        position: 'top',
      },
      {
        element: '#processSelectionTable',
        title: 'Process List',
        intro: 'This table displays the <strong>available workflow processes</strong> that can be launched.',
        position: 'top',
      },
      {
        element: '#processSelectionRadio',
        title: 'Select Process',
        intro: 'Use this option to <strong>select the workflow process</strong> you want to launch.',
        position: 'top',
      },

      {
        element: '#launchProcessButton',
        title: 'Launch Process',
        intro: 'Click here to <strong>launch the selected workflow process</strong>.',
        position: 'top',
      },
    ],
  },
  editCertification: {
    steps: [
      {
        title: 'Welcome To Certification',
        intro:
          'Use this form to <strong>add or update an ESG certification</strong> obtained or planned for the company.',
        position: 'top',
      },
      {
        element: '#formCertification',
        title: 'Certification Information',
        intro:
          'Enter the <strong>certification name</strong> and the <strong>year it was obtained</strong>. If the certification is planned, enable <strong>Planned</strong> and specify the expected future year.',
        position: 'top',
      },
      {
        element: '#saveCertification',
        title: 'Save Certification',
        intro:
          'Click <strong>Save</strong> to store the certification or <strong>Cancel</strong> to close without saving.',
        position: 'top',
      },
    ],
  },
  editIncident: {
    steps: [
      {
        title: 'Welcome To Incident Form',
        intro:
          'Use this form to <strong>add or update an incident or accident</strong> and ensure proper traceability.',
      },

      {
        element: '#incidentDateTime',
        title: 'Incident Date and Time',
        intro: 'Specify <strong>when the incident occurred</strong> by selecting the date and time.',
        position: 'bottom',
      },

      {
        element: '#incidentClassification',
        title: 'Incident Classification',
        intro: 'Define the <strong>type and severity</strong> of the incident.',
        position: 'bottom',
      },

      {
        element: '#incidentDetails',
        title: 'Incident Details',
        intro:
          'Provide additional information such as the <strong>person involved, narrative description, cause and actions taken</strong>.',
        position: 'top',
      },

      {
        element: '#incidentWorkRelated',
        title: 'Work Related',
        intro: 'Indicate whether the incident is <strong>related to work activities</strong>.',
        position: 'top',
      },

      {
        element: '#footerIncident',
        title: 'Save Changes',
        intro:
          'Click <strong>Save</strong> to store the incident information or <strong>Cancel</strong> to close without saving.',
        position: 'top',
      },
    ],
  },
  editEnhancement: {
    steps: [
      {
        title: 'Welcome To Enhancement Form',
        intro:
          'Use this form to <strong>add or update an ESG enhancement</strong> implemented during the project lifecycle.',
        position: 'top',
      },

      {
        element: '#formEnhancement',
        title: 'Enhancement Information',
        intro:
          'Select the <strong>enhancement type</strong>, specify the <strong>year of implementation</strong>, and describe the improvement made.',
        position: 'top',
      },

      {
        element: '#saveEnhancement',
        title: 'Save Changes',
        intro:
          'Click <strong>Save</strong> to store the enhancement or <strong>Cancel</strong> to close without saving.',
        position: 'top',
      },
    ],
  },
  editVisitHistory: {
    steps: [
      {
        title: 'Welcome To Visit History',
        intro:
          'Use this form to <strong>add or update a visit record</strong> related to ESG monitoring, due diligence or questionnaires.',
        position: 'top',
      },

      {
        element: '#formVisitHistory',
        title: 'Visit Information',
        intro:
          'Enter the <strong>visit date</strong>, select the <strong>person(s) who conducted the visit</strong>, and specify the visit type and monitoring context.',
        position: 'top',
      },

      {
        element: '#addcontactVisitHistory',
        title: 'Add Contact',
        intro: 'If the contact is not listed, you can quickly <strong>create a new contact</strong> from here.',
        position: 'top',
      },

      {
        element: '#saveVisitHistory',
        title: 'Save Visit Record',
        intro:
          'Click <strong>Add</strong> to save the visit record or <strong>Cancel</strong> to close without saving.',
        position: 'top',
      },
    ],
  },
  editRiskRating: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for the edit risk rating in Quest',
        position: 'top',
      },
      {
        element: '#formRiskRating',
        title: ' Add Risk Rating Form',
        intro: 'This is the form of risk rating',
        position: 'top',
      },
      {
        element: '#saveRiskRating',
        title: 'Save New Risk Rating',
        intro: 'Click to save the new risk rating ',
        position: 'top',
      },
    ],
  },
  sectorDistribution: {
    steps: [
      {
        title: 'Welcome To Sector Distribution',
        intro: 'Manage how the investment is <strong>distributed across sectors</strong>.<br>',
        position: 'top',
      },
      {
        element: '#sectorDistributionTable',
        title: 'Distribution Table',
        intro:
          'View and update percentages for each <strong>sector</strong>.<br>' +
          'Parent sectors are <strong>calculated automatically</strong>.',
        position: 'top',
      },
      {
        element: '#equalDistribution',
        title: 'Equal Distribution',
        intro: 'Automatically distribute percentages <strong>equally</strong> across sectors.',
        position: 'top',
      },
      {
        element: '#sectorDistributionFooter',
        title: 'Save Changes',
        intro: 'Click <strong>Save</strong> to apply changes or <strong>Cancel</strong> to discard.',
        position: 'top',
      },
    ],
  },
};
