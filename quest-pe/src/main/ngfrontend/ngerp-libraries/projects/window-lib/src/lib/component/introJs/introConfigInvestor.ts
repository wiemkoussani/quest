export const INTRO_CONFIG_INVESTOR = {
  listInvestors: {
    steps: [
      {
        title: 'Welcome to Investors',
        intro:
          'Welcome to <strong>Investors</strong><br>' +
          'Manage <strong>all investors</strong><br>' +
          'Track both <strong>current and prospective investors</strong>',
        position: 'top',
      },
      {
        element: '#addInvestor',
        title: 'Add Investor',
        intro: 'Create a new <strong>investor profile</strong><br>' + 'Add potential investors to the system',
        position: 'left',
      },
      {
        element: '#investorsSpeedDial',
        title: 'Options',
        intro:
          'Customize your table using <strong>column configuration</strong><br>' +
          'Access tools like <strong>import and export data</strong>',
        position: 'left',
      },
      {
        element: '#investorsFilter',
        title: 'Filter & Search',
        intro: 'Refine the list using <strong>filters</strong><br>' + 'By category, country or investor status',
        position: 'left',
      },
      {
        element: '#allInvestors',
        title: 'Investors List',
        intro: 'View all <strong>investors</strong><br>' + 'Access key details like category, country and status',
        position: 'top',
      },
      {
        element: '#investorsActionButtons',
        title: 'Actions',
        intro: 'Manage each investor<br>' + '<strong>Edit, delete or access more options</strong>',
        position: 'left',
      },
    ],
  },
  listCurrentInvestors: {
    steps: [
      {
        title: 'Welcome to Current Investors',
        intro:
          'Welcome to <strong>Current Investors</strong><br>' +
          'View and manage <strong>active investors</strong><br>' +
          'Track ongoing relationships and commitments',
        position: 'top',
      },
      {
        element: '#addInvestor',
        title: 'Add Investor',
        intro: 'Add a <strong>new investor</strong><br>' + 'who is currently active',
        position: 'left',
      },
      {
        element: '#investorsSpeedDial',
        title: 'Options',
        intro:
          'Customize your table using <strong>column configuration</strong><br>' +
          'Access tools like <strong>import and export data</strong>',
        position: 'left',
      },
      {
        element: '#investorsFilter',
        title: 'Filter & Search',
        intro: 'Filter <strong>current investors</strong><br>' + 'by category, country or status',
        position: 'left',
      },
      {
        element: '#allInvestors',
        title: 'Current Investors List',
        intro: 'View all <strong>active investors</strong><br>' + 'Monitor their details and status',
        position: 'top',
      },
      {
        element: '#investorsActionButtons',
        title: 'Actions',
        intro: 'Manage each investor<br>' + '<strong>Edit, delete or access more options</strong>',
        position: 'left',
      },
    ],
  },
  listProspectiveInvestors: {
    steps: [
      {
        title: 'Welcome to Prospective Investors',
        intro:
          'Welcome to <strong>Prospective Investors</strong><br>' +
          'Track <strong>potential investors</strong><br>' +
          'Follow opportunities and future commitments',
        position: 'top',
      },
      {
        element: '#addInvestor',
        title: 'Add Investor',
        intro: 'Add a <strong>new prospective investor</strong><br>' + 'Track future opportunities',
        position: 'left',
      },
      {
        element: '#investorsSpeedDial',
        title: 'Options',
        intro:
          'Customize your table using <strong>column configuration</strong><br>' +
          'Access tools like <strong>import and export data</strong>',
        position: 'left',
      },
      {
        element: '#investorsFilter',
        title: 'Filter & Search',
        intro: 'Filter <strong>prospective investors</strong><br>' + 'by category, country or status',
        position: 'left',
      },
      {
        element: '#allInvestors',
        title: 'Prospective Investors List',
        intro: 'View all <strong>potential investors</strong><br>' + 'Track interest and progress',
        position: 'top',
      },
      {
        element: '#investorsActionButtons',
        title: 'Actions',
        intro: 'Manage each investor<br>' + '<strong>Edit, delete or access more options</strong>',
        position: 'left',
      },
    ],
  },
  listInvestorVehicles: {
    steps: [
      {
        title: 'Welcome To Investor Vehicles',
        intro:
          'Manage <strong>all investment vehicles</strong><br>' +
          'Used to structure investments and organize ownership',
        position: 'top',
      },
      {
        element: '#addInvestorVehicle',
        title: 'Add Vehicle',
        intro: 'Create a <strong>new vehicle</strong><br>' + 'Define its name, type and structure',
        position: 'left',
      },
      {
        element: '#investorsVehiclesSpeedDial',
        title: 'Options',
        intro: 'Customize your table using the <strong>column modifier</strong>.',
        position: 'left',
      },
      {
        element: '#investorsVehiclesFilter',
        title: 'Filter',
        intro: 'Find vehicles easily<br>' + 'Filter by <strong>type, country or parent investor</strong>',
        position: 'left',
      },
      {
        element: '#allInvestorsVehicles',
        title: 'Vehicles List',
        intro: 'View all <strong>vehicles</strong><br>' + 'See key details like type, parent and location',
        position: 'top',
      },
      {
        element: '#investorVehiclesActions',
        title: 'Actions',
        intro: 'Manage each vehicle<br>' + '<strong>edit, delete or view history</strong>',
        position: 'left',
      },
    ],
  },
  addInvestor: {
    steps: [
      {
        title: 'Welcome to Investor Creation',
        intro:
          'Create a new <strong>investor profile</strong> and define all key information to track and manage relationships',
        position: 'top',
      },
      {
        element: '#investorProfileSection',
        title: 'General Information',
        intro:
          'Fill in the <strong>main details</strong><br>' +
          'Name, category, countries, owner, and key background information',
        position: 'top',
      },
      {
        element: '#investorAddressSection',
        title: 'Address Details',
        intro: 'Add the <strong>investor address</strong><br>' + 'You can manage multiple addresses if needed',
        position: 'top',
      },
      {
        element: '#addSecondaryAddressButton',
        title: 'Add More Addresses',
        intro: 'Add <strong>additional addresses</strong> if the investor has multiple locations',
        position: 'top',
      },
      {
        element: '#investorInterestsSection',
        title: 'Investment Profile',
        intro:
          'Define the investor <strong>interests and activity</strong><br>' +
          'Helps understand their investment strategy and focus',
        position: 'top',
      },
      {
        element: '#investorActionsSection',
        title: 'Save Investor',
        intro: 'Once everything is filled,<br>' + 'click <strong>Save</strong> to create the investor',
        position: 'top',
      },
    ],
  },
  editInvestor: {
    steps: [
      {
        title: 'Welcome To Investor Overview',
        intro:
          'View and manage all <strong>investor information</strong><br>' +
          'Organized into clear sections for easy navigation',
        position: 'top',
      },
      {
        element: '#investorSidebarNavigation',
        title: 'Navigation Menu',
        intro:
          'Use this menu to navigate between <strong>all investor sections</strong><br>' +
          'Profile, KYC, Funds, Contacts, Activities and more',
        position: 'right',
      },
      {
        element: '#investorProfileMainSection',
        title: 'Profile Information',
        intro:
          'This section contains the <strong>main investor details</strong><br>' +
          'Identity, category, ownership and general information',
        position: 'top',
      },
      {
        element: '#investorAddressSection',
        title: 'Address Management',
        intro: 'Manage the <strong>investor addresses</strong><br>' + 'Add and update different locations if needed',
        position: 'top',
      },
      {
        element: '#addSecondaryAddressButton',
        title: 'Add More Addresses',
        intro: 'Add <strong>additional addresses</strong> if the investor has multiple locations',
        position: 'top',
      },
      {
        element: '#investorInterestsSection',
        title: 'Investment Preferences',
        intro:
          'Define the investor <strong>investment profile</strong><br>' + 'Understand their activity and focus areas',
        position: 'top',
      },
      {
        element: '#investorEditActionsSection',
        title: 'Save Changes',
        intro: 'Click <strong>Save</strong> to apply your updates',
        position: 'top',
      },
      //main
      {
        element: '#investorDashboarsSection',
        title: 'Investor Dashboard',
        intro:
          'Get a <strong>quick overview of performance</strong><br>' +
          'Track investments, returns and portfolio evolution',
        position: 'top',
      },
      {
        element: '#investorDashboardOverviewSection',
        title: 'Key Metrics',
        intro:
          'See the <strong>main financial indicators</strong><br>' +
          'Committed, invested, distributed and number of companies',
        position: 'top',
      },
      {
        element: '#investorPerformanceMetricsSection',
        title: 'Performance Summary',
        intro: 'Analyze <strong>investment performance</strong><br>' + 'Returns, gains and overall multiples',
        position: 'top',
      },
      {
        element: '#investorFundsPerformanceSection',
        title: 'Funds & Portfolio',
        intro:
          'Explore <strong>fund performance</strong> and <strong>portfolio details</strong><br>' +
          'You can switch between both views to analyze investments',
        position: 'top',
      },
      {
        element: '.p-carousel-indicators button',
        title: 'Switch View',
        intro:
          'Click here to <strong>switch between Fund and Portfolio views</strong><br>' +
          'to explore different investment insights',
        position: 'top',
      },
      // kyc
      {
        element: '#kycSection',
        title: 'KYC & Compliance',
        intro:
          'This section helps you manage <strong>compliance and regulatory information</strong><br>' +
          'Including risk assessment, reporting status, documents and ownership structure',
        position: 'top',
      },
      {
        element: '#profileSection',
        title: 'KYC & Compliance Overview',
        intro:
          'This section captures <strong>regulatory and risk information</strong><br>' +
          'Used to ensure compliance and assess investor reliability',
        position: 'top',
      },
      {
        element: '#statusGroup',
        title: 'Compliance Status',
        intro:
          'Define the investor <strong>regulatory and risk status</strong><br>' +
          'Including FATCA and KYC/AML risk level',
        position: 'top',
      },
      {
        element: '#complianceGroup',
        title: 'Reporting & Notes',
        intro: 'Provide <strong>CRS status and additional comments</strong><br>' + 'to complete compliance information',
        position: 'top',
      },
      {
        element: '#documentsSection',
        title: 'Supporting Documents',
        intro: 'Upload <strong>documents for verification</strong><br>' + 'used for compliance and validation',
        position: 'top',
      },
      {
        element: '#beneficialOwnersSection',
        title: 'Beneficial Owners',
        intro: 'Manage <strong>ownership structure</strong><br>' + 'including ownership % and US status',
        position: 'top',
      },
      {
        element: '#addBeneficialOwnerButton',
        title: 'Add Owner',
        intro: 'Click to <strong>add a new beneficial owner</strong>',
        position: 'top',
      },
      {
        element: '#kycRevisionsSection',
        title: 'Revisions History',
        intro:
          'View <strong>previous changes</strong> made to this section<br>' +
          'to track updates and ensure transparency',
        position: 'top',
      },
      {
        element: '#kycActionsSection',
        title: 'Save Changes',
        intro: 'Click <strong>Save</strong> to apply changes<br>' + 'or <strong>Cancel</strong> to discard them',
        position: 'top',
      },
      //documents
      {
        element: '#kycDocumentSection',
        title: 'Manage Documents',
        intro:
          'Upload and manage <strong>compliance documents</strong><br>' +
          'Used for verification and regulatory requirements',
        position: 'top',
      },
      {
        element: '#kycDocumentUploadGroup',
        title: 'Upload Documents',
        intro:
          'Add or update <strong>supporting files</strong><br>' + 'You can manage both investor and related documents',
        position: 'top',
      },
      {
        element: '#kycDocumentActionsSection',
        title: 'Save Changes',
        intro: 'Click <strong>Save</strong> to confirm document updates',
        position: 'top',
      },
      // reminders & alerts
      {
        element: '#alertsRemindersWelcome',
        title: 'Investor Reminders & Alerts',
        intro:
          'Track <strong>tasks and notifications</strong><br><strong>reminders</strong> follow actions, <strong>alerts</strong> signal important events',
        position: 'left',
      },
      {
        element: '#alertsRemindersTabs',
        title: 'Views',
        intro: 'Switch between <strong>reminders and alerts</strong><br>choose the <strong>appropriate view</strong>',
        position: 'top',
      },
      {
        element: '#addAlert',
        title: 'Add Reminder',
        intro: 'Create a <strong>reminder</strong><br>ensure <strong>important actions are tracked</strong>',
        position: 'top',
      },
      {
        element: '#TimeFilterButtons',
        title: 'Filter',
        intro: 'Filter by <strong>time period</strong><br>focus on <strong>relevant reminders</strong>',
        position: 'top',
      },
      {
        element: '#alertsSpeedDial',
        title: 'Options',
        intro: 'Customize display<br>switch between <strong>table and calendar</strong>',
        position: 'left',
      },
      {
        element: '#remindersTable',
        title: 'Reminders List',
        intro: 'View all <strong>investor reminders</strong><br>track <strong>status and deadlines</strong>',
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
        title: 'Investor Compliance Alerts',
        intro:
          'Monitor <strong>investor compliance</strong><br>alerts are generated based on <strong>rules and controls</strong>',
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
        intro: 'View all <strong>compliance alerts</strong><br>identify <strong>issues and risks</strong>',
        position: 'top',
      },
      {
        element: '#complianceAlertActions',
        title: 'Actions',
        intro: 'Manage alerts<br><strong>activate, edit or delete</strong>',
        position: 'top',
      },
      //fund
      {
        element: '#fundsSummary',
        title: 'Funds Summary',
        intro:
          'View a <strong>summary of all funds</strong><br>' + 'including commitments, performance and key metrics',
        position: 'top',
      },
      {
        element: '#fundsSummaryCalendar',
        title: 'Filter by Date',
        intro: 'Select a <strong>reference date</strong> and click <strong>Run</strong><br>' + 'to refresh the data',
        position: 'top',
      },
      {
        element: '#fundsSummaryTable',
        title: 'Funds List',
        intro:
          'Explore <strong>fund performance and allocations</strong><br>' +
          'including commitment, distributions and returns',
        position: 'top',
      },
      // bank accounts
      {
        element: '#bankAccountSection',
        title: 'Bank Accounts',
        intro: 'Manage <strong>bank account information</strong><br>' + 'used for transactions and payments',
        position: 'top',
      },
      {
        element: '#addBankAccount',
        title: 'Add Account',
        intro:
          'Click to <strong>add a new bank account</strong><br>' + 'define beneficiary, bank details and identifiers',
        position: 'top',
      },
      {
        element: '#allBankAccounts',
        title: 'Accounts List',
        intro: 'View all <strong>bank accounts</strong><br>' + 'including beneficiary, IBAN and bank details',
        position: 'top',
      },
      {
        element: '#bankAccountActionButtons',
        title: 'Actions',
        intro: 'Manage each account<br>' + '<strong>edit, delete or view history</strong>',
        position: 'left',
      },
      // vehicles
      {
        element: '#vehiclesSection',
        title: 'Vehicles',
        intro: 'Manage <strong>investment vehicles</strong><br>' + 'used to structure and organize investments',
        position: 'top',
      },
      {
        element: '#addVehicle',
        title: 'Add Vehicle',
        intro: 'Click to <strong>add a new vehicle</strong><br>' + 'define its name and type',
        position: 'top',
      },
      {
        element: '#allVehicles',
        title: 'Vehicles List',
        intro: 'View all <strong>vehicles</strong><br>' + 'including their type and structure',
        position: 'top',
      },
      {
        element: '#vehiclesActionButtons',
        title: 'Actions',
        intro: 'Manage each vehicle<br>' + '<strong>edit, delete or view history</strong>',
        position: 'left',
      },
      // fundraising
      {
        element: '#fundraisingWelcomeSection',
        title: 'Investor Fundraising',
        intro:
          'Welcome to <strong>Fundraising</strong><br>' +
          'Track and manage <strong>investor commitments</strong><br>' +
          'Follow <strong>interest, status and potential investments</strong>',
        position: 'top',
      },
      {
        element: '#addFundRaising',
        title: 'Add Fundraising',
        intro:
          'Create a <strong>new fundraising entry</strong><br>' +
          'Define <strong>fund, investor, status and amount</strong>',
        position: 'left',
      },
      {
        element: '#speedDialFundRaising',
        title: 'Options',
        intro: 'Access <strong>table options</strong><br>' + '<strong>export data</strong> or customize display',
        position: 'left',
      },
      {
        element: '#filterFundRaising',
        title: 'Filter',
        intro:
          'Find fundraising entries easily<br>' + 'Filter by <strong>fund, investor, status or temperature</strong>',
        position: 'left',
      },
      {
        element: '#allFundRaisings',
        title: 'Fundraising List',
        intro:
          'View all <strong>fundraising entries</strong><br>' +
          'Track <strong>amounts, investors and progress</strong>',
        position: 'top',
      },
      {
        element: '#CommandsbuttonsFR',
        title: 'Actions',
        intro: 'Manage each entry<br>' + '<strong>edit, delete or view history</strong>',
        position: 'left',
      },
      // activities
      {
        element: '#investorActivitiesSection',
        title: 'Investor Activities',
        intro:
          'Manage <strong>all activities related to the investor</strong><br>' +
          'Track interactions, meetings and communications',
        position: 'top',
      },
      {
        element: '#addactivityInvestor',
        title: 'Add Activity',
        intro: 'Create a <strong>new activity</strong><br>' + 'log meetings, calls or important interactions',
        position: 'top',
      },
      {
        element: '#investorActivitiesFilterGroup',
        title: 'Activity Type',
        intro:
          'Switch between <strong>all activities</strong> or <strong>fundraising activities</strong><br>' +
          'focus on the relevant context',
        position: 'top',
      },
      {
        element: '#allActivitiesInvestor',
        title: 'Activities List',
        intro: 'View all <strong>investor activities</strong><br>' + 'track participants, type and notes',
        position: 'top',
      },
      {
        element: '#investorActivitiesActions',
        title: 'Actions',
        intro: 'Manage each activity<br>' + '<strong>edit, delete or view history</strong>',
        position: 'left',
      },
      // follow-ups
      {
        element: '#followUpSection',
        title: 'Investor Follow-Ups',
        intro:
          'Manage <strong>follow-ups related to the investor</strong><br>' +
          'Track <strong>tasks, decisions and next actions</strong>',
        position: 'top',
      },
      {
        element: '#addFollowUpBtn',
        title: 'Add Follow-Up',
        intro: 'Create a <strong>new follow-up</strong><br>' + 'define description, due date and status',
        position: 'top',
      },
      {
        element: '#followUpTable',
        title: 'Follow-Ups List',
        intro: 'View all <strong>follow-ups</strong><br>' + 'track progress and status',
        position: 'top',
      },
      {
        element: '#followUpActions',
        title: 'Actions',
        intro: 'Manage each follow-up<br>' + '<strong>edit, delete or view history</strong>',
        position: 'top',
      }, // relations
      {
        element: '#relationsWelcome',
        title: 'Investor Relations',
        intro:
          'Structure <strong>relationships around the investor</strong><br>' +
          'Link the investor with <strong>funds, partners or companies</strong>',
        position: 'top',
      },
      {
        element: '#addRelationBtn',
        title: 'Add Relation',
        intro: 'Create a <strong>new relation</strong><br>' + 'define how the investor is connected to another entity',
        position: 'left',
      },
      {
        element: '#relationsFilter',
        title: 'Search & Filter',
        intro: 'Find relations easily<br>' + 'filter by <strong>entity or relation type</strong>',
        position: 'top',
      },
      {
        element: '#relationsTable',
        title: 'Relations List',
        intro: 'View all <strong>investor relations</strong><br>' + 'understand connections between entities',
        position: 'top',
      },
      {
        element: '#relationsActions',
        title: 'Actions',
        intro: 'Manage each relation<br>' + '<strong>edit, delete or view history</strong>',
        position: 'left',
      }, // contacts
      {
        element: '#contactsWindow',
        title: 'Investor Contacts',
        intro:
          'Manage <strong>all contacts linked to the investor</strong><br>' +
          'track key individuals such as <strong>partners, advisors or operational contacts</strong>',
        position: 'top',
      },
      {
        element: '#addContact',
        title: 'Add Contact',
        intro: 'Create a <strong>new contact</strong><br>' + 'keep track of important stakeholders',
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
        title: 'Filter & Search',
        intro: 'Find contacts easily<br>' + 'filter by <strong>name, type, country or role</strong>',
        position: 'top',
      },
      {
        element: '#allContacts',
        title: 'Contacts List',
        intro: 'View all <strong>investor contacts</strong><br>' + 'understand roles and relationships at a glance',
        position: 'top',
      },
      {
        element: '#actionsContact',
        title: 'Actions',
        intro: 'Manage each contact<br>' + '<strong>edit, delete or view history</strong>',
        position: 'left',
      },
      //chat
      {
        element: '#chatSection',
        title: 'Conversation',
        intro:
          'Manage <strong>messages and interactions</strong><br>' + 'Communicate, share files and track conversations.',
        position: 'top',
      },
      {
        element: '#chatHeader',
        title: 'Conversation Header',
        intro:
          'View <strong>conversation details</strong><br>' + 'See participants, profile and access additional options',
        position: 'bottom',
      },
      {
        element: '#chatSearchSection',
        title: 'Search Messages',
        intro: 'Search within the conversation<br>' + 'Navigate between <strong>matching results</strong>',
        position: 'bottom',
      },
      {
        element: '#chatMessagesSection',
        title: 'Messages Area',
        intro:
          'View all <strong>messages and interactions</strong><br>' + 'Includes text, files, reactions and history',
        position: 'top',
      },
      {
        element: '#chatMessagesContainer',
        title: 'Conversation Flow',
        intro: 'Scroll through messages<br>' + 'Messages are grouped by <strong>date and sender</strong>',
        position: 'top',
      },
      {
        element: '#chatInputSection',
        title: 'Message Input',
        intro: 'Write and send messages<br>' + 'Attach <strong>documents or media</strong> and interact instantly',
        position: 'top',
      },
      {
        element: '#chatMuteDialog',
        title: 'Mute Conversation',
        intro: 'Control notifications<br>' + 'Mute the conversation for a <strong>specific duration</strong>',
        position: 'top',
      },
    ],
  },
  manageBeneficialOwner: {
    steps: [
      {
        title: 'Welcome To Owner Management',
        intro:
          'Add or update <strong>owner information</strong><br>' + 'Define identity, ownership and compliance details',
        position: 'top',
      },
      {
        element: '#beneficialOwnerIdentityGroup',
        title: 'Owner Identity',
        intro: 'Select the <strong>person or entity</strong><br>' + 'who owns or controls this record',
        position: 'top',
      },
      {
        element: '#beneficialOwnerDetailsGroup',
        title: 'Ownership Details',
        intro:
          'Define <strong>ownership percentage</strong><br>' +
          'and indicate if the owner is a <strong>US Person</strong>',
        position: 'top',
      },
      {
        element: '#beneficialOwnerActionsSection',
        title: 'Save Changes',
        intro: 'Click <strong>Save</strong> to confirm changes',
        position: 'top',
      },
    ],
  },
  addrelation: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for add relation investor module  in Quest',
        position: 'top',
      },
      {
        element: '#formrelation',
        title: 'Form Editor',
        intro: 'This is the form of edit investor',
        position: 'top',
      },
      {
        element: '#saverelation',
        title: 'Save Relation',
        intro: 'Click to save the new relation',
        position: 'top',
      },
    ],
  },
  addVehicle: {
    steps: [
      {
        title: 'Welcome To Add Vehicle',
        intro: 'Create a <strong>new vehicle</strong><br>' + 'Define its identity, ownership and structure',
        position: 'top',
      },
      {
        element: '#vehicleIdentityGroup',
        title: 'Vehicle Information',
        intro: 'Enter the <strong>name and type</strong><br>' + 'to identify and classify the vehicle',
        position: 'top',
      },
      {
        element: '#vehicleOwnershipGroup',
        title: 'Ownership',
        intro: 'Assign <strong>owners and parent entity</strong><br>' + 'to define responsibility and structure',
        position: 'top',
      },
      {
        element: '#vehicleAddressSection',
        title: 'Address',
        intro: 'Add <strong>address information</strong><br>' + 'linked to this vehicle',
        position: 'top',
      },
      {
        element: '#addressFormGroup',
        title: 'Address Details',
        intro: 'Enter <strong>address information</strong><br>' + 'including location, country and postal details',
        position: 'top',
      },
      {
        element: '#addSecondaryAddressButton',
        title: 'Add Another Address',
        intro: 'Click to <strong>add multiple addresses</strong><br>' + 'if needed',
        position: 'top',
      },
      {
        element: '#vehicleActionsSection',
        title: 'Create Vehicle',
        intro: 'Click <strong>Save</strong> to create the vehicle<br>' + 'or Cancel to discard',
        position: 'top',
      },
    ],
  },
  addBankAccount: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for add bank account  module  in Quest',
        position: 'top',
      },
      {
        element: '#formBankAccount',
        title: 'Form Editor',
        intro: 'This is the form of add bank account',
        position: 'top',
      },
      {
        element: '#adddocumentBank',
        title: 'Add Document File',
        intro: 'Click here to drag and add the document file',
        position: 'top',
      },
      {
        element: '#saveBankAccount',
        title: 'Save BankAccount',
        intro: 'Click to save the new bank account',
        position: 'top',
      },
    ],
  },
};
