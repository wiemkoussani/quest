export const INTRO_CONFIG_FUNDRAISING = {
  listFundRaising: {
    steps: [
      {
        title: 'Welcome to FundRaising',
        intro:
          'Here you can <strong>manage all fundraising opportunities</strong>, track investors, and monitor progress',
        position: 'top',
      },
      {
        element: '#addFundRaising',
        title: 'Create Opportunity',
        intro:
          'Click here to <strong>add a new fundraising opportunity</strong><br>Define fund, investor and target amount',
        position: 'bottom',
      },
      {
        element: '#speedDialFundRaising',
        title: 'Quick Actions',
        intro: 'Use this menu to <strong>customize columns</strong> and <strong>export fundraising data</strong>',
        position: 'left',
      },
      {
        element: '#filterFundRaising',
        title: 'Filter & Search',
        intro: 'Use filters to <strong>quickly find opportunities</strong><br>by fund, investor, status or temperature',
        position: 'left',
      },
      {
        element: '#allFundRaisings',
        title: 'FundRaising List',
        intro: 'This table shows all <strong>fundraising opportunities</strong><br>Click on names to explore details',
        position: 'top',
      },
      {
        element: '#CommandsbuttonsFR',
        title: 'Actions',
        intro: 'Manage each opportunity:<br><strong>Edit, view history or delete</strong>',
        position: 'left',
      },
    ],
  },
  listFundRaisingActivities: {
    steps: [
      {
        title: 'Welcome To Fundraising Activities',
        intro:
          'Track <strong>all activities related to fundraising</strong><br>' +
          'Includes <strong>meetings, calls and investor interactions</strong>',
        position: 'top',
      },
      {
        element: '#fundRaisingAddActivityBtn',
        title: 'Add Activity',
        intro:
          'Create a new <strong>fundraising activity</strong><br>' +
          'Record <strong>interactions with investors</strong>',
        position: 'left',
      },
      {
        element: '#fundRaisingActivitiesSpeedDial',
        title: 'Quick Actions',
        intro: 'Use this menu to <strong>customize the table columns</strong>',
        position: 'left',
      },
      {
        element: '#fundRaisingActivitiesTableMenu',
        title: 'Options & Filter',
        intro: 'Access <strong>table options</strong><br>' + 'Filter and customize <strong>activity data</strong>',
        position: 'left',
      },
      {
        element: '#fundRaisingActivitiesFilter',
        title: 'Filter Activities',
        intro: 'Refine activities using <strong>filters</strong><br>' + 'By <strong>investor, fund or date</strong>',
        position: 'left',
      },
      {
        element: '#fundRaisingActivitiesTable',
        title: 'Activities List',
        intro:
          'View all <strong>fundraising activities</strong><br>' +
          'Includes <strong>fund, investor, type and date</strong>',
        position: 'top',
      },
      {
        element: '#fundRaisingActivityActions',
        title: 'Actions',
        intro: 'Manage activities<br>' + '<strong>Edit, delete or view history</strong>',
        position: 'left',
      },
    ],
  },
  listFundRaisingEvents: {
    steps: [
      {
        title: 'Welcome To FundRaising Module',
        intro:
          'Manage <strong>fundraising activities, events and financing</strong><br>' +
          'Track interactions, opportunities and fund operations in one place',
        position: 'top',
      },
      {
        element: '#eventViewTabs',
        title: 'Views',
        intro: 'Switch between <strong>table and calendar views</strong><br>' + 'Explore events in different formats',
        position: 'bottom',
      },
      {
        element: '#addFundRaisingEvent',
        title: 'Add Event',
        intro: 'Create a <strong>new fundraising event</strong><br>' + 'Record meetings and investor interactions',
        position: 'left',
      },
      {
        element: '#eventListWelcome',
        title: 'FundRaising Events',
        intro:
          'View and manage <strong>all fundraising events</strong><br>' + 'Track meetings and investor interactions',
        position: 'top',
      },
      {
        element: '#eventFilterSection',
        title: 'Filter Events',
        intro:
          'Filter events to <strong>focus on relevant timelines</strong><br>' + 'View all, past or upcoming events',
        position: 'bottom',
      },
      {
        element: '#eventTableOptions',
        title: 'Options',
        intro: 'Customize your view and access <strong>additional actions</strong>',
        position: 'left',
      },
      {
        element: '#eventListTable',
        title: 'Events List',
        intro: 'See all <strong>fundraising events</strong><br>' + 'Including dates, participants and details',
        position: 'top',
      },
      {
        element: '#eventActionButtons',
        title: 'Actions',
        intro: 'Manage events<br><strong>Edit or access more options</strong>',
        position: 'left',
      },
      {
        element: '#fundraisingCalendarWelcome',
        title: 'Calendar View',
        intro: 'Visualize <strong>events over time</strong><br>' + 'Track upcoming and past activities',
        position: 'bottom',
      },
      {
        element: '#calendarNavigation',
        title: 'Navigation',
        intro: 'Navigate between <strong>dates</strong> to explore events',
        position: 'bottom',
      },
      {
        element: '#calendarViewSelector',
        title: 'View Mode',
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
  snapshotFundraising: {
    steps: [
      {
        title: 'Welcome To FundRaising Overview',
        intro:
          'This dashboard helps you <strong>track fundraising opportunities</strong> and understand their progression',
        position: 'top',
      },
      {
        element: '#FundbasedFilter',
        title: 'Filter by Fund',
        intro: 'Start by selecting a fund to <strong>focus on its fundraising activities</strong>',
        position: 'bottom',
      },
      {
        element: '#snapShotFilter',
        title: 'Filter by Investor',
        intro: 'You can refine your view by selecting investors to <strong>narrow down opportunities</strong>',
        position: 'bottom',
      },
      {
        element: '#dashboards',
        title: 'FundRaising Pipeline',
        intro:
          'Here you can see all opportunities organized by stage to <strong>monitor progress in real time</strong>',
        position: 'top',
      },
      {
        element: '#stageWorkflow',
        title: 'Opportunity Details',
        intro:
          'Each card represents an opportunity with key information like <strong>investor, amount and vehicle</strong><br><br>Double click to explore more details',
        position: 'top',
      },
    ],
  },
  addFROpportunity: {
    steps: [
      {
        title: 'Welcome To Fundraising Management',
        intro:
          'Create or update a <strong>fundraising opportunity</strong><br>' +
          'Define <strong>investor interest, status and expected amount</strong>',
        position: 'top',
      },
      {
        element: '#fundraisingMainInfo',
        title: 'Fund & Investor',
        intro:
          'Select the <strong>fund and investor</strong><br>' +
          'These define the <strong>fundraising opportunity</strong>',
        position: 'top',
      },
      {
        element: '#fundraisingStatusSection',
        title: 'Status',
        intro:
          'Define the <strong>fundraising status and temperature</strong><br>' +
          'Represents <strong>progress and investor engagement</strong>',
        position: 'top',
      },
      {
        element: '#fundraisingContactsSection',
        title: 'Contacts',
        intro:
          'Add <strong>internal leads and key contacts</strong><br>' +
          'Used to track <strong>interactions and responsibilities</strong>',
        position: 'top',
      },
      {
        element: '#fundraisingAmountSection',
        title: 'Amount',
        intro:
          'Enter the <strong>target fundraising amount</strong><br>' +
          'Optionally define a <strong>range (high / low)</strong>',
        position: 'top',
      },
      {
        element: '#fundraisingActionsFooter',
        title: 'Finalize',
        intro:
          'Complete your <strong>fundraising</strong><br>' +
          '<strong>Save</strong> to confirm or <strong>Cancel</strong> to discard',
        position: 'top',
      },
    ],
  },
  EditFundRaising: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Manage a <strong>fundraising opportunity</strong><br>' +
          'Track <strong>investor interest, interactions and progress</strong> from first contact to commitment',
        position: 'top',
      },
      {
        element: '#fundRaisingTabView',
        title: 'Fundraising Overview',
        intro:
          'Navigate between <strong>Profile</strong> and <strong>Activities</strong><br>' +
          '<strong>Profile</strong> = define the opportunity<br>' +
          '<strong>Activities</strong> = track interactions with investors',
        position: 'top',
      },

      // PROFILE
      {
        element: '#fundRaisingProfileSection',
        title: 'Fundraising Profile',
        intro:
          'Define the <strong>fundraising opportunity</strong><br>' +
          'Set key information: <strong>fund, investor, target amount and status</strong><br>' +
          'This represents the <strong>investment opportunity lifecycle</strong>',
        position: 'top',
      },
      {
        element: '#fundRaisingActionsFieldset',
        title: 'Next Steps',
        intro:
          'Plan and track <strong>follow-up actions</strong><br>' +
          'Ensure <strong>no investor interaction or commitment is missed</strong>',
        position: 'top',
      },

      // ACTIONS (tasks)
      {
        element: '#addFundRaisingActionBtn',
        title: 'Add Action',
        intro: 'Create a new <strong>action</strong>',
        position: 'left',
      },
      {
        element: '#fundRaisingActionsSearch',
        title: 'Search Actions',
        intro:
          'Quickly find actions using <strong>keywords</strong><br>' +
          'Useful when managing multiple investor interactions',
        position: 'top',
      },
      {
        element: '#fundRaisingActionsTable',
        title: 'Actions Tracking',
        intro:
          'Monitor all <strong>fundraising actions</strong><br>' +
          'Includes <strong>owners, progress, deadlines and comments</strong>',
        position: 'top',
      },
      {
        element: '#fundRaisingActionButtons',
        title: 'Manage Actions',
        intro: 'Update each action<br>' + '<strong>Edit progress, review history or delete</strong>',
        position: 'left',
      },
      {
        element: '#fundRaisingFooterActions',
        title: 'Save Changes',
        intro:
          'Click <strong>Save</strong> to confirm your fundraising setup<br>' +
          'or <strong>Cancel</strong> to discard changes',
        position: 'top',
      },
      // ACTIVITIES (business core)
      {
        element: '#fundRaisingAddActivityBtn',
        title: 'Add Activity',
        intro: 'Record a <strong>new interaction with investors</strong>',
        position: 'left',
      },
      {
        element: '#fundRaisingActivitiesSpeedDial',
        title: 'Customize View',
        intro:
          'Click here to customize the table<br>' +
          'Use the <strong>column modifier</strong> to show or hide key information',
        position: 'left',
      },
      {
        element: '#fundRaisingActivitiesFilter',
        title: 'Filter Activities',
        intro:
          'Refine results by <strong>investor, fund or date</strong><br>' + 'Focus on the most relevant interactions',
        position: 'left',
      },
      {
        element: '#fundRaisingActivitiesTable',
        title: 'Activities Tracking',
        intro:
          'View all <strong>fundraising activities</strong><br>' +
          'Track <strong>who, when and what was discussed</strong>',
        position: 'top',
      },
      {
        element: '#fundRaisingActivityActions',
        title: 'Manage Activities',
        intro: 'Update each activity<br>' + '<strong>Edit or access more options</strong>',
        position: 'left',
      },
      {
        element: '#fundRaisingActivityOverlay',
        title: 'More Options',
        intro: 'Access additional controls<br>' + '<strong>Audit history or delete the activity</strong>',
        position: 'left',
      },
    ],
  },
  editActivity: {
    steps: [
      {
        title: 'Welcome',
        intro: 'this is a tutorial for the edit activity module in Quest',
        position: 'top',
      },
      {
        element: '#form',
        title: ' Form List',
        intro: 'This is the form for edit fundRaising activity ',
        position: 'top',
      },
      {
        element: '#addContact',
        title: ' Add Contact  ',
        intro: "If the contact isn't registered, you can add it quickly from here.  ",
        position: 'top',
      },
      {
        element: '#addContact',
        title: ' Add Contact',
        intro: "If the contact isn't registered, you can add it quickly from here.  ",
        position: 'top',
      },
    ],
  },
  editFundRaisingEvents: {
    steps: [
      {
        title: 'Welcome To FundRaising Event Management',
        intro:
          'Manage <strong>fundraising events</strong><br>' + 'Create or update events and track investor interactions',
        position: 'top',
      },
      {
        element: '#eventBasicInfoSection',
        title: 'Event Information',
        intro:
          'Define the <strong>type and name</strong> of the event<br>' +
          'These details describe the purpose of the activity',
        position: 'bottom',
      },
      {
        element: '#eventDatesSection',
        title: 'Dates Management',
        intro: 'Set or update the <strong>start and end dates</strong><br>' + 'Ensure proper scheduling of the event',
        position: 'bottom',
      },
      {
        element: '#eventDetailsSection',
        title: 'Event Details',
        intro:
          'Manage <strong>location and related funds</strong><br>' + 'Link the event to relevant fundraising context',
        position: 'right',
      },
      {
        element: '#eventParticipantsSection',
        title: 'Participants Management',
        intro:
          'Add or update <strong>participants and target investors</strong><br>' +
          'Define who is involved in the event',
        position: 'left',
      },
      {
        element: '#eventDocumentsSection',
        title: 'Documents Management',
        intro: 'Attach or update <strong>event documents</strong><br>' + 'Keep all related files organized',
        position: 'top',
      },
      {
        element: '#uploadDocumentsActions',
        title: 'Documents Actions',
        intro:
          'Manage each <strong>document</strong><br>' +
          'Edit details, upload a new version, download, view or delete files',
        position: 'left',
      },
      {
        element: '#save',
        title: 'Save Changes',
        intro: 'Click here to <strong>save or update the event</strong>',
        position: 'top',
      },
    ],
  },
  viewhistory: {
    steps: [
      {
        title: 'Welcome to Audit History',
        intro:
          'This section allows you to <strong>track all changes</strong>.<br><br>' +
          'View who made updates, when they occurred, and what was modified.',
        position: 'top',
      },

      {
        element: '#auditHistoryTable',
        title: 'Revision History',
        intro: 'This table displays all <strong>recorded revisions</strong>.',
        position: 'top',
      },

      {
        element: '#auditHistoryActions',
        title: 'View Changes',
        intro:
          'Access the <strong>state of an item at a specific revision</strong>.<br><br>' +
          'View full details or inspect specific values.',
        position: 'left',
      },

      {
        element: '#auditDetailPanel',
        title: 'Details Panel',
        intro: 'This panel displays <strong>specific values or parameters</strong><br>' + 'for the selected revision.',
        position: 'left',
      },
    ],
  },
};
