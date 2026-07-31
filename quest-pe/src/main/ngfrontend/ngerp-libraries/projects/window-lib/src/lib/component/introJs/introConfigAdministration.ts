export const INTRO_CONFIG_ADMINISTRATION = {
  userProfile: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for the user profile module in Quest',
        position: 'top',
      },
      {
        element: '#alluserProfiles',
        title: 'User Profile List',
        intro: ' Here you can find the list of  all user profiles',
        position: 'top',
      },
      {
        element: '#search',
        title: 'User Profile Search ',
        intro: 'Use this search bar to find user profiles by entering any relevant detail about them.',
        position: 'top',
      },
      {
        element: '#adduserProfile',
        title: 'Add User Profile',
        intro: 'Click here to add user profile',
        position: 'top',
      },

      {
        element: '#edituserProfile',
        title: 'Edit user profile',
        intro: " Here's an easy way to edit a userProfile",
        position: 'top',
      },
      {
        element: '#deleteuserProfile',
        title: 'Delete User Profile',
        intro: 'Click here to delete a userProfile',
        position: 'top',
      },
      {
        element: '#audituserProfile',
        title: 'Audit',
        intro: 'Click here to see the list of audits. ',
        position: 'top',
      },
    ],
  },
  formBuilder: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for the formBuilder module in Quest',
        position: 'top',
      },
      {
        element: '#listItems',
        title: ' Items List',
        intro: ' Here you can find the list of all items',
        position: 'top',
      },
      {
        element: '#form-items-section',
        title: ' Form Items Section',
        intro: ' Here you can find the list of form items section',
        position: 'top',
      },
      {
        element: '#addSection',
        title: 'Add Section',
        intro: 'Click here to add section',
        position: 'top',
      },
      {
        element: '#field-details',
        title: ' Field Details ',
        intro: 'This is the section for the field details ',
        position: 'top',
      },
      {
        element: '#openSettingWindow',
        title: ' Open Setting Window',
        intro: 'This is button to open the setting window',
        position: 'top',
      },
      {
        element: '#deleteField',
        title: 'Delete Field',
        intro: 'Click here to delete a field',
        position: 'top',
      },
      {
        element: '#openRuleVisbilityWindow',
        title: 'Open Rule Visibility Window',
        intro: 'Click here to open the rule visibility window',
        position: 'top',
      },
      {
        element: '#Reset',
        title: 'Reset',
        intro: 'Click here to reset changes ',
        position: 'top',
      },
    ],
  },
  columnConfiguration: {
    steps: [
      {
        title: 'Welcome To Column Configuration',
        intro:
          'Manage how data is <strong>displayed</strong> in the table.<br>' +
          'Customize visible columns and create <strong>personalized views</strong>.',
        position: 'top',
      },
      {
        element: '#columnHeadersSection',
        title: 'Select Columns',
        intro: 'Choose which <strong>columns</strong> to display.',
        position: 'top',
      },
      {
        element: '#saveConfigSection',
        title: 'Save Configuration',
        intro:
          'Save or update your <strong>custom configuration</strong>.<br>' +
          'Reuse your setup anytime to <strong>gain efficiency</strong>.',
        position: 'top',
      },
      {
        element: '#savedConfigurationsSection',
        title: 'Saved Configurations',
        intro:
          'Access and manage your <strong>saved views</strong>.<br>' +
          'Quickly <strong>apply, edit or delete</strong> configurations.',
        position: 'top',
      },
      {
        element: '#addConfigurationBtn',
        title: 'Add Configuration',
        intro:
          'Create a new <strong>custom view</strong> based on your current selection.<br>' +
          'Adapt the table to your <strong>workflow and needs</strong>.',
        position: 'top',
      },
    ],
  },
  importData: {
    steps: [
      {
        title: 'Welcome To Data Import',
        intro:
          'Import data into the system using files or external sources.<br>' +
          'Ensure a fast and structured <strong>data integration</strong>.',
        position: 'top',
      },
      {
        element: '#fileUploadSection',
        title: 'Upload File',
        intro:
          'Add a <strong>templated</strong> or <strong>non-formatted file</strong>.<br>' +
          'Drag & drop or click to upload.',
        position: 'top',
      },
      {
        element: '#fileProgressSection',
        title: 'File Status',
        intro: 'Track the <strong>upload progress</strong> and remove the file if needed.',
        position: 'top',
      },
      {
        element: '#externalImportSection',
        title: 'External Import',
        intro: 'Import data directly from <strong>Google</strong> or <strong>Outlook</strong> if available.',
        position: 'top',
      },
      {
        element: '#import',
        title: 'Import',
        intro: 'Click <strong>Import</strong> to process and integrate the data.',
        position: 'top',
      },
    ],
  },
  googleContactsImport: {
    steps: [
      {
        title: 'Welcome To Google Contacts Import',
        intro:
          'Import contacts directly from your <strong>Google account</strong>.<br>' +
          'Select and manage which contacts to add to the system.',
        position: 'top',
      },
      {
        element: '#googleContactsToolbar',
        title: 'Account & Selection',
        intro:
          'Select your <strong>Google account</strong> and use <strong>Select All</strong> to quickly manage contacts.',
        position: 'top',
      },
      {
        element: '#googleContactsTable',
        title: 'Contact List',
        intro:
          'View available contacts and choose which ones to <strong>import</strong>.<br>' +
          'Select individually or in bulk.',
        position: 'top',
      },
      {
        element: '#googleContactsFooter',
        title: 'Confirm Import',
        intro: 'Click <strong>Save</strong> to import selected contacts or <strong>Cancel</strong> to discard.',
        position: 'top',
      },
    ],
  },
  outlookContactsImport: {
    steps: [
      {
        title: 'Welcome To outlook Contacts Import',
        intro:
          'Import contacts directly from your <strong>outlook account</strong>.<br>' +
          'Select and manage which contacts to add to the system.',
        position: 'top',
      },
      {
        element: '#outlookContactsToolbar',
        title: 'Account & Selection',
        intro:
          'Select your <strong>outlook account</strong> and use <strong>Select All</strong> to quickly manage contacts.',
        position: 'top',
      },
      {
        element: '#outlookContactsTable',
        title: 'Contact List',
        intro:
          'View available contacts and choose which ones to <strong>import</strong>.<br>' +
          'Select individually or in bulk.',
        position: 'top',
      },
      {
        element: '#outlookContactsFooter',
        title: 'Confirm Import',
        intro: 'Click <strong>Save</strong> to import selected contacts or <strong>Cancel</strong> to discard.',
        position: 'top',
      },
    ],
  },
  contactMailingList: {
    steps: [
      {
        title: 'Welcome to Mass Mailing',
        intro:
          'Follow the steps to <strong>select your mailing list</strong>, choose a <strong>template</strong>, and configure your email before sending.',
        position: 'top',
      },
      //step1
      {
        element: '#contactMailingListContainer',
        title: 'Contact Selection',
        intro:
          'Choose the <strong>contacts</strong> you want to include in your mailing.<br>' +
          'Use actions and filters to <strong>build your target audience</strong> efficiently.',
        position: 'top',
      },
      {
        element: '#contactMailingActions',
        title: 'Selection & Filters',
        intro:
          'Use <strong>Select All</strong> to quickly select contacts.<br>' +
          'Use <strong>Filter</strong> to refine the list based on specific criteria.',
        position: 'top',
      },
      {
        element: '#contactMailingList',
        title: 'Contact List',
        intro: 'Browse and select contacts individually.<br>' + 'Only selected contacts will receive the email.',
        position: 'top',
      },
      //step2
      {
        element: '#templateListContainer',
        title: 'Template Selection',
        intro:
          'Browse and select an <strong>email template</strong> for your campaign.<br>' +
          'Templates define the <strong>content and structure</strong> of your email.',
        position: 'top',
      },
      {
        element: '#editTemplateListBtn',
        title: 'Edit Templates',
        intro: 'Switch to <strong>edit mode</strong> to manage existing templates.',
        position: 'bottom',
      },

      {
        element: '#templateList',
        title: 'Template List',
        intro: 'View available templates and <strong>select one</strong> for your email.<br>',
        position: 'top',
      },
      //step3
      {
        element: '#mailConfigContainer',
        title: 'Email Configuration',
        intro:
          'Review and configure your <strong>email before sending</strong>.<br>' +
          'Verify recipients, template and define how the email will be sent.',
        position: 'top',
      },
      {
        element: '#mailSubject',
        title: 'Subject',
        intro:
          'Define the <strong>email subject</strong>.<br>' + 'This field is <strong>required</strong> before sending.',
        position: 'top',
      },
      {
        element: '#sendOptionsSection',
        title: 'Send Options',
        intro:
          'Choose to <strong>send immediately</strong> or <strong>schedule the email</strong>.<br>' +
          'Set date and time if scheduling.',
        position: 'top',
      },
      //footer
      {
        element: '#massMailingFooter',
        title: 'Navigation',
        intro:
          'Use these buttons to navigate through the steps.<br>' +
          'Click <strong>Next</strong> or <strong>Previous</strong>, and <strong>Send</strong> when ready.',
        position: 'top',
      },
    ],
  },
  templateList: {
    steps: [
      {
        title: 'Welcome To Template Selection',
        intro:
          'Select an <strong>email template</strong> for your campaign.<br>' +
          'You can also <strong>create or manage</strong> templates.',
        position: 'top',
      },
      {
        element: '#templateListContainer',
        title: 'Templates',
        intro: 'Browse and <strong>select a template</strong>.<br>' + 'It defines your email <strong>content</strong>.',
        position: 'top',
      },

      {
        element: '#templateList',
        title: 'Template List',
        intro: '<strong>Select, preview, edit or delete</strong> templates.',
        position: 'top',
      },
    ],
  },
  templateGallery: {
    steps: [
      {
        title: 'Welcome To Template Gallery',
        intro:
          'Welcome to the <strong>Template Gallery</strong>.<br>' +
          'Browse and <strong>select a template</strong> to start building your email.',
        position: 'top',
      },
      {
        element: '#templateGalleryModels',
        title: 'Gallery',
        intro: 'Explore available <strong>templates</strong>.',
        position: 'top',
      },
      {
        element: '#templateGalleryList',
        title: 'Templates',
        intro: 'Click <strong>Select</strong> to use a template or start from a <strong>blank</strong> one.',
        position: 'top',
      },
    ],
  },

  Restrictions: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for the IP restrictions module in Quest',
        position: 'top',
      },
      {
        element: '#strategy',
        title: ' Strategy ',
        intro: 'This is the dropdown of strategy',
        position: 'top',
      },
      {
        element: '#save',
        title: 'Save Button',
        intro: 'Click to save the IP restriction ',
        position: 'top',
      },
    ],
  },
  dashbord: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for the IP restrictions module in Quest',
        position: 'top',
      },
      {
        element: '#DashboardInformations',
        title: ' Dashboard Information ',
        intro: 'this is the Fieldset to add name and description for the dashboard',
        position: 'top',
      },
      {
        element: '#addWidget',
        title: 'Add Widget ',
        intro: 'Click here to add widget ',
        position: 'top',
      },
      {
        element: '#clearAll',
        title: 'Clear All ',
        intro: 'Click here to clear all templates  ',
        position: 'top',
      },
      {
        element: '#generate',
        title: 'Generate Dashboard ',
        intro: 'Click here to generate  dashboard  ',
        position: 'top',
      },
      {
        element: '#show',
        title: 'Show Button  ',
        intro: 'Click here to show all templates  ',
        position: 'top',
      },
      {
        element: '#template-container',
        title: 'Choose Template  ',
        intro: 'You can choose the template by clicking on the template  ',
        position: 'top',
      },
      {
        element: '#components-container-Components',
        title: 'Choose Component   ',
        intro: 'You can choose the component by sliding on the template already chosen ',
        position: 'top',
      },
      {
        element: '#template-container-filter',
        title: 'Filter Search   ',
        intro: '  Click here to filter your results.',
        position: 'top',
      },
    ],
  },
  releaseNote: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to the <strong>Release Notes</strong> module.<br>' +
          'Here you can quickly review versions and open their details.',
        position: 'top',
      },
      {
        element: '#Listversion',
        title: 'Version List',
        intro: 'This area displays all available <strong>release note versions</strong>.',
        position: 'top',
      },
      {
        element: '#VersionCard',
        title: 'Version Card',
        intro:
          'Each card shows the <strong>build date</strong>, <strong>version title</strong>, and a short <strong>description</strong>.' +
          'Double-click a card to open the full version details.',
        position: 'bottom',
      },
      {
        element: '#ReleaseNotesInternal',
        title: 'Internal Release Notes',
        intro: 'Use this button to open the <strong>internal release notes</strong> view when needed.',
        position: 'top',
      },
    ],
  },
  releaseNoteDetail: {
    steps: [
      {
        title: 'Welcome',
        intro: 'Explore the <strong>version details</strong> including updates and changes.',
        position: 'top',
      },
      {
        element: '#versionHeader',
        title: 'Version',
        intro: 'This shows the <strong>version title</strong> you are currently viewing.',
        position: 'bottom',
      },
      {
        element: '#Whatsnew',
        title: 'What’s New',
        intro: 'Overview of the <strong>latest updates</strong> introduced in this version.',
        position: 'top',
      },
      {
        element: '#bugfixes',
        title: 'Bug Fixes',
        intro: 'List of <strong>resolved issues</strong> included in this version.',
        position: 'top',
      },
      {
        element: '#features',
        title: 'Features',
        intro: 'Discover the <strong>new features</strong> added in this version.',
        position: 'top',
      },
      {
        element: '#others',
        title: 'Others',
        intro: 'Additional <strong>changes and improvements</strong>.',
        position: 'top',
      },
    ],
  },
  releaseNoteInternal: {
    steps: [
      {
        title: 'Welcome',
        intro: 'Manage <strong>internal release notes</strong> including builds, commits, and details.',
        position: 'top',
      },
      {
        element: '#Overview',
        title: 'Overview',
        intro: 'Filter and select <strong>builds</strong> by date or tags, then choose one to explore.',
        position: 'right',
      },
      {
        element: '#Commits',
        title: 'Commits',
        intro: 'View commits grouped by <strong>type</strong> and select one to see more details.',
        position: 'left',
      },
      {
        element: '#CommitsDetails',
        title: 'Commit Details',
        intro: 'Displays detailed information for the <strong>selected commit</strong>.',
        position: 'left',
      },
    ],
  },
  buildDetails: {
    steps: [
      {
        title: 'Welcome',
        intro: 'Edit the <strong>build information</strong> and save your changes.',
        position: 'top',
      },
      {
        element: '#buildForm',
        title: 'Build Information',
        intro:
          'Update the <strong>title</strong> and <strong>description</strong>.<br>The build time is displayed for reference.',
        position: 'top',
      },
      {
        element: '#buildDescription',
        title: 'Description Editor',
        intro: 'Use this editor to write and format the <strong>build description</strong>.',
        position: 'top',
      },
      {
        element: '#buildActions',
        title: 'Actions',
        intro: 'Use <strong>Save</strong> to apply changes or <strong>Cancel</strong> to discard them.',
        position: 'top',
      },
    ],
  },
  Alert: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for alert module in Quest',
        position: 'top',
      },
      {
        element: '#addnewalert',
        title: 'Add Alert ',
        intro: 'Click here to add new alert ',
        position: 'top',
      },
      {
        element: '#Listofalerts',
        title: '  Alerts List  ',
        intro: '  Here you can find the list of alerts',
        position: 'top',
      },
    ],
  },
  Receivable: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for receivable module in Quest',
        position: 'top',
      },
      {
        element: '#formReceivable',
        title: '  Alerts List  ',
        intro: '  Here you can find the list of alerts',
        position: 'top',
      },
      {
        element: '#generateReceivable',
        title: 'Generate CashFlow Button ',
        intro: 'Click here to generate cashFlow ',
        position: 'top',
      },
      {
        element: '#saveReceivable',
        title: 'Save Receivable',
        intro: 'Click to save the  new receivable ',
        position: 'top',
      },
    ],
  },
  dashbordList: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for dashboard List  module in Quest',
        position: 'top',
      },
      {
        element: '#dashbordList',
        title: '  Dashboard List  ',
        intro: '  Here you can find the list of dashboard',
        position: 'top',
      },
      {
        element: '#viewdashbord',
        title: 'View Dashboard Button ',
        intro: 'Click here to view a dashboard ',
        position: 'top',
      },
      {
        element: '#deletedashbord',
        title: 'Delete Dashboard',
        intro: 'Click here to delete the a dashboard ',
        position: 'top',
      },
    ],
  },
  users: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to <strong>User Account Management</strong> in Quest.<br><br>' +
          'Here you can manage <strong>user accounts and their access permissions</strong>.<br><br>' +
          'This section provides an overview of all <strong>registered users</strong> in the system.',
        position: 'top',
      },
      {
        element: '#adduser',
        title: 'Add User',
        intro: 'Click here to <strong>create and manage a new user</strong>.',
        position: 'bottom',
      },
      {
        element: '.active-sessions-icon',
        title: 'Active Sessions',
        intro: 'View all <strong>active sessions</strong> across users.',
        position: 'left',
      },
      {
        element: '#usersList',
        title: 'Users List',
        intro:
          'This table displays all <strong>users</strong>.<br><br>' +
          'You can review their <strong>details, status, and activity</strong>.',
        position: 'top',
      },
      {
        element: '#userEnabledToggle',
        title: 'Enabled',
        intro: 'Indicates if the account is <strong>enabled or disabled</strong>.',
        position: 'left',
      },
      {
        element: '#userListActions',
        title: 'User Actions',
        intro: 'Manage each user with <strong>edit, view history, sessions, or more options</strong>.',
        position: 'left',
      },
    ],
  },
  activeSessions: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This section displays the <strong>active sessions</strong> currently opened in Quest.',
        position: 'top',
      },
      {
        element: '#activeSessionsList',
        title: 'Active Sessions List',
        intro: 'Here you can review all <strong>active sessions</strong> and identify connected users.',
        position: 'top',
      },
      {
        element: '#activeSessionCard',
        title: 'Session Information',
        intro:
          'Each card shows the <strong>user</strong>, <strong>browser</strong>, <strong>IP address</strong>, and <strong>session creation date</strong>.',
        position: 'top',
      },
      {
        element: '#signOutSession',
        title: 'Sign Out',
        intro: 'Click here to <strong>log out this active session</strong>.',
        position: 'left',
      },
    ],
  },
  roles: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for roles list  module in Quest',
        position: 'top',
      },
      {
        element: '#rolesList',
        title: '  Roles List  ',
        intro: '  Here you can find the list of roles',
        position: 'top',
      },
      {
        element: '#addrole',
        title: 'Add Role Button ',
        intro: 'Click here to add  a new role',
        position: 'top',
      },
      {
        element: '#editrole',
        title: 'Edit Role Button ',
        intro: "Here's an easy way to edit role information ",
        position: 'top',
      },
      {
        element: '#deleterole',
        title: 'Delete Role',
        intro: 'tClick here to delete the  role ',
        position: 'top',
      },
      {
        element: '#auditrole',
        title: 'Audit',
        intro: 'Click here to see the list of audits. ',
        position: 'top',
      },
    ],
  },
  userRole: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for  user roles list  module in Quest ',
        position: 'top',
      },

      {
        element: '#userrolesList',
        title: '  UserRoles List  ',
        intro: '  Here you can find the list of user roles',
        position: 'top',
      },
      {
        element: '#filtreuserrole',
        title: 'Filter User Role  ',
        intro: 'Click here to filter your results. ',
        position: 'top',
      },
      {
        element: '#audituserrole',
        title: 'Audit',
        intro: 'Click here to see the list of audits. ',
        position: 'top',
      },
      {
        element: '#saveuserrole',
        title: 'Save  User Role Button ',
        intro: 'Click to save the user role information ',
        position: 'top',
      },
    ],
  },
  investorPortal: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Manage <strong>investor portal users</strong> and review their <strong>account information, status, and access</strong> in <strong>Quest</strong>.',
        position: 'top',
      },
      {
        element: '#addInvestorProtal',
        title: 'Add Investor Portal User',
        intro: 'Click here to <strong>create a new investor portal user</strong>.',
        position: 'bottom',
      },
      {
        element: '#investorPortalList',
        title: 'Investor Portal Users List',
        intro:
          'Displays <strong>users</strong> with their <strong>information, account status, and password status</strong>.<br>',
        position: 'top',
      },
      {
        element: '#investorPortalEnabled',
        title: 'Enabled',
        intro: 'Indicates whether the account is <strong>enabled or disabled</strong>.',
        position: 'left',
      },
      {
        element: '#investorPortalActions',
        title: 'Actions',
        intro: 'Manage each user with <strong>Edit</strong> or <strong>More options</strong> (Audit, Delete).',
        position: 'left',
      },
    ],
  },
  companyPortal: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Manage <strong>company portal users</strong> and review their <strong>account information, status, and access</strong> in <strong>Quest</strong>.',
        position: 'top',
      },
      {
        element: '#addUserCompanyPortal',
        title: 'Add Company Portal User',
        intro: 'Click here to <strong>create a new company portal user</strong>.',
        position: 'bottom',
      },
      {
        element: '#companyPortalList',
        title: 'Company Portal Users List',
        intro:
          'Displays <strong>users</strong> with their <strong>information, linked companies, account status, and activity</strong>.<br>',
        position: 'top',
      },
      {
        element: '#companyPortalEnabled',
        title: 'Enabled',
        intro: 'Indicates whether the account is <strong>enabled or disabled</strong>.',
        position: 'left',
      },
      {
        element: '#companyPortalActions',
        title: 'Actions',
        intro: 'Manage each user with <strong>Edit</strong> or <strong>More options</strong> (Audit, Delete).',
        position: 'left',
      },
    ],
  },
  CompanyProfile: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Manage <strong>company profiles</strong> and review their <strong>main information and related details</strong> in <strong>Quest</strong>.',
        position: 'top',
      },
      {
        element: '#addcompanyProfile',
        title: 'Add Company Profile',
        intro: 'Click here to <strong>create a new company profile</strong>.',
        position: 'bottom',
      },
      {
        element: '#companyProfileList',
        title: 'Company Profiles List',
        intro:
          'Displays <strong>company profiles</strong> with key information such as <strong>name and sectors</strong>, along with other relevant details.',
        position: 'top',
      },
      {
        element: '#companyProfileActions',
        title: 'Actions',
        intro: 'Manage each profile with <strong>Edit</strong> or <strong>More options</strong> (Audit, Delete).',
        position: 'left',
      },
    ],
  },
  Configuration: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for configuration module in Quest',
        position: 'top',
      },
      {
        element: '#formconfiguration',
        title: 'Add Activity Form',
        intro: 'This is the form  of add activity',
        position: 'top',
      },
      {
        element: '#viewconfiguration',
        title: 'View Configuration',
        intro: 'Click here  to view a configuration',
        position: 'top',
      },
      {
        element: '#saveconfiguration',
        title: 'Save Configuration',
        intro: 'Click  to save the configuration',
        position: 'top',
      },
    ],
  },
  parameter: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for parameter module in Quest',
        position: 'top',
      },
      {
        element: '#formparameter',
        title: 'Parameter Form',
        intro: 'Tis is the form of parameter',
        position: 'top',
      },
      {
        element: '#namefeilset',
        title: 'List of Name',
        intro: 'This is the list to name parameter',
        position: 'top',
      },
      {
        element: '#Parameteridentifierfeildset',
        title: 'List of Parameter Identifier',
        intro: 'This is the list to parameter identifier ',
        position: 'top',
      },
      {
        element: '#addidentifier',
        title: 'Add identifier',
        intro: 'Click here to add identifier',
        position: 'top',
      },
      {
        element: '#Parametersfeildset',
        title: 'List of Parameters',
        intro: 'This is the list to Parameters',
        position: 'top',
      },
      {
        element: '#addParameters',
        title: 'Add Parameters',
        intro: 'Click here to add parameters',
        position: 'top',
      },
      {
        element: '#editParameters',
        title: 'Edit Parameters',
        intro: "Here's an easy way to edit a parameters",
        position: 'top',
      },
      {
        element: '#deleteParameters',
        title: 'Delete Parameters',
        intro: 'Click here to delete Parameters',
        position: 'top',
      },
      {
        element: '#saveParameter',
        title: 'Save Parameter',
        intro: 'Click to save the new parameter',
        position: 'top',
      },
    ],
  },
  parametersConfiguration: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for parameter configuration module in Quest',
        position: 'top',
      },
      {
        element: '#formparameterConfiguration',
        title: 'Parameter Configuration form',
        intro: 'This is the form  of parameter configuration',
        position: 'top',
      },
      {
        element: '#viewhistory',
        title: 'View History',
        intro: 'Click here to view a history',
        position: 'top',
      },
      {
        element: '#Visibleicon',
        title: 'Icon Visible ',
        intro: 'Click here to add the field visible',
        position: 'top',
      },
      {
        element: '#obligatoryicon',
        title: 'Icon Obligatory  ',
        intro: 'Click here to add the field obligatory',
        position: 'top',
      },
      {
        element: '#saveparametersConfiguration',
        title: 'Save Parameters Configuration',
        intro: 'Click to save parameters Configuration ',
        position: 'top',
      },
    ],
  },
  mainPageConfiguration: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for display configuration role module in Quest',
        position: 'top',
      },
      {
        element: '#formdisplay',
        title: 'Display Configuration',
        intro: 'this is the form of display configuration',
        position: 'top',
      },
      {
        element: '#savedisplay',
        title: 'Save  Display Configuration',
        intro: 'Click to save the new display configuration',
        position: 'top',
      },
    ],
  },
  DeletedEntity: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for deleted entity module in Quest',
        position: 'top',
      },
      {
        element: '#sidemenudeleted',
        title: 'Side Menu For Deleted Entity',
        intro: 'This is the side menu for deleted entity ',
        position: 'top',
      },
      {
        element: '#listhistory',
        title: 'List of deleted entities ',
        intro: 'This is the list  of deleted entities ',
        position: 'top',
      },
      {
        element: '#search',
        title: 'History Search ',
        intro: 'Click here to filter your results.',
        position: 'top',
      },
    ],
  },
  outlook: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for outlook module in Quest',
        position: 'top',
      },
    ],
  },
  affinity: {
    steps: [],
  },
  workflowConfig: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for edit workflow config module in Quest',
        position: 'top',
      },
      {
        element: '#listworkflowConfig',
        title: 'List of Workflow Config ',
        intro: 'this is the list  of workflow config',
        position: 'top',
      },
      {
        element: '#addworkflowconfig',
        title: 'Add Workflow Config',
        intro: 'Click here to add workflow config',
        position: 'top',
      },
      {
        element: '#editworkflowConfig',
        title: 'Edit Workflow Config',
        intro: "tHere's an easy way to edit a workflow config",
        position: 'top',
      },
      {
        element: '#viewworkflowConfig',
        title: 'View Workflow Config ',
        intro: 'Click here to view workflow config',
        position: 'top',
      },
    ],
  },
  addworkflowConfig: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for add workflow config module in Quest',
        position: 'top',
      },
      {
        element: '#formaddworkflowConfig',
        title: 'Form Of Add Workflow Config ',
        intro: 'This is the form  of add workflow config',
        position: 'top',
      },
      {
        element: '#saveaddworkflowConfig',
        title: 'Save Add Workflow Config',
        intro: 'CLick to save the new workflow config',
        position: 'top',
      },
    ],
  },
  editworkflowConfig: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for edit workflow config module in Quest',
        position: 'top',
      },
      {
        element: '#sidemenueditworkflowConfig',
        title: 'Side Menu For Edit Workflow Config',
        intro: 'This is the side menu for edit workflow config ',
        position: 'top',
      },
      {
        element: '#listeditworkflowConfig',
        title: 'List Of  Edit Workflow Config ',
        intro: 'This is the list  of edit workflow config',
        position: 'top',
      },
      {
        element: '#editofeditworkflowConfig',
        title: 'Edit Workflow Config',
        intro: "Here's an easy way to edit a workflow config",
        position: 'top',
      },
      {
        element: '#auditeditworkflowConfig',
        title: 'Audit',
        intro: 'Click here to see the list of audits. ',
        position: 'top',
      },
    ],
  },
  workflowRules: {
    steps: [],
  },
  CheckListBuilder: {
    steps: [],
  },
  ProcessBuilder: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for edit workflow process builder module in Quest',
        position: 'top',
      },
      {
        element: '#listProcessBuilder',
        title: 'List of Process Builder  ',
        intro: 'this is the list of process builder',
        position: 'top',
      },
      {
        element: '#search',
        title: 'Process Builder Search ',
        intro: ' Use this search bar to find process builder by entering any relevant detail about them.',
        position: 'top',
      },
      {
        element: '#addProcessBuilder',
        title: 'Add Process Builder',
        intro: 'Click here to add process builder',
        position: 'top',
      },
      {
        element: '#editworkflowConfig',
        title: 'Edit Workflow Config',
        intro: " Here's an easy way to edit a workflow config",
        position: 'top',
      },
      {
        element: '#deleteworkflowConfig',
        title: 'Delete Workflow Config',
        intro: 'Click here to delete workflow config',
        position: 'top',
      },
      {
        element: '#auditworkflowConfig',
        title: 'Audit',
        intro: 'Click here to see the list of audits. ',
        position: 'top',
      },
    ],
  },
  FundTeam: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for fund team module in Quest',
        position: 'top',
      },
      {
        element: '#listFundTeam',
        title: 'List of Fund Team  ',
        intro: 'This is the list of fund team',
        position: 'top',
      },
      {
        element: '#addFundTeam',
        title: 'Add Fund Team',
        intro: 'Click here to add fund team',
        position: 'top',
      },
      {
        element: '#editFundTeam',
        title: 'Edit Fund Team ',
        intro: " Here's an easy way to edit a fund team ",
        position: 'top',
      },
      {
        element: '#deleteFundTeam',
        title: 'Delete Fund Team ',
        intro: 'Click here to delete fund team ',
        position: 'top',
      },
      {
        element: '#saveFundTeam',
        title: 'Save Fund Team ',
        intro: 'Click to save the new fund team ',
        position: 'top',
      },
    ],
  },
  otherTeam: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for other team module in Quest',
        position: 'top',
      },
      {
        element: '#listotherTeam',
        title: 'List Of Other Team  ',
        intro: 'This is the list  of other team',
        position: 'top',
      },
      {
        element: '#addotherTeam',
        title: 'Add Other Team',
        intro: 'Click here to add other team',
        position: 'top',
      },
      {
        element: '#editotherTeam',
        title: 'Edit Other Team ',
        intro: " Here's an easy way to edit a  other team ",
        position: 'top',
      },
      {
        element: '#deleteotherTeam',
        title: 'Delete Other Team ',
        intro: 'Click here to delete other team ',
        position: 'top',
      },
      {
        element: '#auditotherTeam',
        title: 'Audit',
        intro: 'Click here to see the list of audits. ',
        position: 'top',
      },
    ],
  },
  Profile: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for profile  module in Quest',
        position: 'top',
      },
      {
        element: '#listinfoProfile',
        title: 'List Of Information  Profile  ',
        intro: 'This is the list : information of profile',
        position: 'top',
      },
      {
        element: '#saveProfile',
        title: 'Save Profile',
        intro: 'Click to save the new profile ',
        position: 'top',
      },
      {
        element: '#editProfile',
        title: 'edit Profile',
        intro: " Here's an easy way to edit a profile ",
        position: 'top',
      },
    ],
  },
  timesheetReporting: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for timesheet reporting  module in Quest',
        position: 'top',
      },
    ],
  },
  timesheet: {
    steps: [],
  },
  calendar: {
    steps: [
      {
        title: 'Welcome To Quest Calendar',
        intro:
          'Manage <strong>events and schedules</strong><br>' +
          'Visualize activities across different time views and track important dates',
        position: 'top',
      },
      {
        element: '#calendarNavigation',
        title: 'Navigation',
        intro: 'Navigate through time<br>' + 'Move between <strong>previous, current and next periods</strong>',
        position: 'bottom',
      },
      {
        element: '#calendarDateTitle',
        title: 'Current Period',
        intro: 'Displays the <strong>current date range</strong><br>' + 'Based on the selected calendar view',
        position: 'bottom',
      },
      {
        element: '#calendarViewSelector',
        title: 'View Selection',
        intro: 'Switch between <strong>Month, Week or Day views</strong><br>' + 'Choose the level of detail you need',
        position: 'left',
      },
      {
        element: '#calendarView',
        title: 'Calendar View',
        intro:
          'Visual representation of <strong>events and activities</strong><br>' +
          'Interact with dates to explore more details',
        position: 'top',
      },
    ],
  },
  taskprocess: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for task process  module in Quest',
        position: 'top',
      },
      {
        element: '#Stepinfo',
        title: 'Step Information Fieldset  ',
        intro: 'This is the fieldset  of step information',
        position: 'top',
      },
      {
        element: '#processsteps',
        title: 'Process Steps fieldset  ',
        intro: 'This is the fieldset  of process  steps',
        position: 'top',
      },
      {
        element: '#documentprocess',
        title: 'Document Fieldset  ',
        intro: 'This is the fieldset to add document ',
        position: 'top',
      },
      {
        element: '#saveprocess',
        title: 'Save Task ',
        intro: 'Click to save the new task',
        position: 'top',
      },
    ],
  },
  configuration: {
    steps: [],
  },
  configurationList: {
    steps: [],
  },
  matcher: {
    steps: [],
  },
  addAlert: {
    steps: [
      {
        title: 'Welcome To Alerts & Reminders',
        intro:
          'This section allows you to create a new <strong>alert</strong>. ' +
          'Alerts are generated automatically based on defined rules and notify selected users when conditions are met.',
        position: 'top',
      },

      {
        element: '#formalert',
        title: 'Reminder form',
        intro:
          'Use this form to define the reminder details, including its type, related entities, recipients, dates, and description.',
        position: 'top',
      },

      {
        element: '#alertType',
        title: 'Reminder type',
        intro: 'Select the <strong>reminder type</strong>.',
        position: 'top',
      },

      {
        element: '#alertRelatedTo',
        title: 'Related to',
        intro:
          'Select the <strong>entities related to this reminder</strong>. ' +
          'Reminders are applied only to contacts that match these selected entities.',
        position: 'top',
      },

      {
        element: '#alertRecepient',
        title: 'Recipients',
        intro:
          'Select the <strong>recipients</strong> who will receive the reminder. ' +
          'Recipients can include users, fund teams, or deal teams.',
        position: 'top',
      },

      {
        element: '#alertPeriod',
        title: 'Reminder period',
        intro:
          'Define the <strong>start date</strong> and <strong>end date</strong> of the reminder. ' +
          'You can also optionally set a <strong>reminder</strong> to notify recipients before the alert end date.',
        position: 'top',
      },

      {
        element: '#alertDecription',
        title: 'Description',
        intro: 'Add an optional <strong>description</strong> to provide additional context about the reminder.',
        position: 'top',
      },

      {
        element: '#saveAlert',
        title: 'Save reminder',
        intro: 'Click here to <strong>save</strong> the reminder.',
        position: 'top',
      },
    ],
  },
  addUser: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Create a <strong>new user account</strong> and define their <strong>access permissions</strong> in Quest.',
        position: 'top',
      },
      {
        element: '#formAddUser',
        title: 'Add User Form',
        intro: 'Fill in the required information to <strong>create a new user</strong>.',
        position: 'top',
      },
      {
        element: '#userRolesSection',
        title: 'Roles',
        intro: 'Roles determine the <strong>permissions and actions</strong> the user can perform in the system.',
        position: 'top',
      },
      {
        element: '#userAccessOptions',
        title: 'Access Options',
        intro:
          '<strong>Temporary Access</strong>: limits access to a defined period.<br><br>' +
          '<strong>Back Office</strong>: grants additional back-office permissions.',
        position: 'top',
      },
      {
        element: '#temporaryAccessDates',
        title: 'Temporary Access',
        intro:
          'Define a <strong>start</strong> and <strong>end date</strong>.<br><br>' +
          'After the end date, the account is <strong>automatically blocked</strong>.',
        position: 'top',
      },
      {
        element: '#saveUser',
        title: 'Save User',
        intro:
          'Once created, the user receives their <strong>login credentials by email</strong>.<br><br>' +
          'The default password is valid for <strong>90 days</strong> and must be changed at first login.',
        position: 'top',
      },
    ],
  },
  editUser: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Edit the <strong>user account</strong> and manage their <strong>permissions, access, credentials</strong>, and <strong>related links</strong> in <strong>Quest</strong>.',
        position: 'top',
      },
      {
        element: '#editUserTabs',
        title: 'User Tabs',
        intro:
          'Switch between <strong>Edit User</strong> to manage account, permissions, and credentials,<br>' +
          'and <strong>Dynamic Link</strong> to manage user related links and relations.',
        position: 'top',
      },
      {
        element: '#formAddUser',
        title: 'User Form',
        intro: 'Update the <strong>user information</strong> and permissions.',
        position: 'top',
      },
      {
        element: '#userRolesSection',
        title: 'Roles',
        intro: 'Roles define the <strong>permissions and actions</strong> of the user.',
        position: 'top',
      },
      {
        element: '#userAccessOptions',
        title: 'Access Options',
        intro:
          '<strong>Temporary Access</strong>: limits access to a defined period.<br>' +
          '<strong>Back Office</strong>: grants additional permissions.',
        position: 'top',
      },
      {
        element: '#temporaryAccessDates',
        title: 'Temporary Access',
        intro: 'After the <strong>end date</strong>, the account is <strong>automatically blocked</strong>.',
        position: 'top',
      },
      {
        element: '#userCredentialsActions',
        title: 'Credentials Management',
        intro:
          'You can <strong>send new credentials</strong> or a <strong>password reset link</strong> if the user loses access.<br>' +
          'This action will <strong>replace the current password</strong>.',
        position: 'top',
      },
      {
        element: '#saveUser',
        title: 'Save Changes',
        intro: 'Save the <strong>updated user information</strong>.',
        position: 'top',
      },
      //dynamic link
      {
        element: '#userDynamicLinkFilter',
        title: 'Filter Links',
        intro:
          'Filter links by <strong>related entity</strong>, <strong>entity type</strong>, and <strong>relation type</strong> to quickly find the needed relations.',
        position: 'left',
      },
      {
        element: '#dynamicLinkSection',
        title: 'Dynamic Links List',
        intro:
          'This table displays the <strong>relations linked to the user</strong> with their entity name, type, relation type, and description.',
        position: 'top',
      },
      {
        element: '#userDynamicLinkActions',
        title: 'Link Actions',
        intro: 'Manage each relation with <strong>edit</strong> or access <strong>more options</strong> such as audit.',
        position: 'left',
      },
    ],
  },
  userHistory: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Track the <strong>user activity history</strong> including logs and email interactions in <strong>Quest</strong>.',
        position: 'top',
      },
      {
        element: '#userHistoryMenu',
        title: 'History Navigation',
        intro:
          'Switch between <strong>User Log</strong> to view connection history and <strong>Mail History</strong> to track sent emails.',
        position: 'right',
      },
      {
        element: '#userLogTable',
        title: 'User Log',
        intro: 'Displays <strong>login history</strong> with date and IP address.',
        position: 'top',
      },
      {
        element: '#userMailTable',
        title: 'Mail History',
        intro: 'Displays <strong>emails sent to the user</strong> with status and delivery information.',
        position: 'top',
      },
    ],
  },
  editrole: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for  edit role module in Quest',
        position: 'top',
      },
      {
        element: '#formaddrole',
        title: 'Add Role Form',
        intro: 'This is the form  of add role',
        position: 'top',
      },
      {
        element: '#saverole',
        title: 'Save Role',
        intro: 'Click to save the new role',
        position: 'top',
      },
    ],
  },
  addInvestorPortal: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Create a <strong>new investor portal user</strong> and define their <strong>access</strong> in <strong>Quest</strong>.',
        position: 'top',
      },
      {
        element: '#formaddInvestorPortal',
        title: 'Add Investor Portal Form',
        intro:
          'Fill in the required information to <strong>create the user</strong> and link them to <strong>investors</strong>.',
        position: 'top',
      },
      {
        element: '#investorPortalAccess',
        title: 'Access Options',
        intro: '<strong>Temporary Access</strong>: limits access to a defined period.',
        position: 'top',
      },
      {
        element: '#investorPortalTemporaryDates',
        title: 'Temporary Access',
        intro: 'After the <strong>end date</strong>, the account is <strong>automatically blocked</strong>.',
        position: 'top',
      },
      {
        element: '#saveaddInvestorPortal',
        title: 'Save Investor Portal User',
        intro: 'Click to <strong>create the user account</strong>.',
        position: 'top',
      },
    ],
  },
  addCompanyProfile: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for add  company profile  module in Quest',
        position: 'top',
      },
      {
        element: '#formaddCompanyProfile',
        title: 'Add Company Profile Form',
        intro: 'This is the form  of add company profile',
        position: 'top',
      },
      {
        element: '#saveaddCompanyProfile',
        title: 'Save Company Profile',
        intro: 'Click to save the new company profile',
        position: 'top',
      },
    ],
  },
  history: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for view history module in Quest',
        position: 'top',
      },
      {
        element: '#listhistory',
        title: 'List of history',
        intro: ' Here you can find the list of histories',
        position: 'top',
      },
      {
        element: '#search',
        title: ' History Search',
        intro: 'Use this search bar to find histories by entering any relevant detail about them.',
        position: 'top',
      },
    ],
  },
  addNode: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for add node module in Quest',
        position: 'top',
      },
      {
        element: '#Nodeform',
        title: 'Form of  Node',
        intro: 'This is the form of node',
        position: 'top',
      },
      {
        element: '#saveNode',
        title: 'Save Node',
        intro: 'Click to save the new node  ',
        position: 'top',
      },
    ],
  },
  addProcessBuilder: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for add process builder  module in Quest',
        position: 'top',
      },
      {
        element: '#addProcessBuilderform',
        title: 'Form of  Process Builder',
        intro: 'This is the form of process builder',
        position: 'top',
      },
      {
        element: '#configureStepsOrder',
        title: 'Add Configure Steps Order  ',
        intro: 'Click here to add configure steps order',
        position: 'top',
      },
      {
        element: '#saveaddProcessBuilder',
        title: 'Save Process Builder',
        intro: 'Click to save the new process builder  ',
        position: 'top',
      },
    ],
  },
  addotherTeame: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for add other team  module in Quest',
        position: 'top',
      },
      {
        element: '#addotherTeamform',
        title: 'Form Of Add Other Team',
        intro: 'This is the form of add other team ',
        position: 'top',
      },
      {
        element: '#saveaddotherTeam',
        title: 'Save Other team',
        intro: 'Click  to save the new other team  ',
        position: 'top',
      },
    ],
  },
};
