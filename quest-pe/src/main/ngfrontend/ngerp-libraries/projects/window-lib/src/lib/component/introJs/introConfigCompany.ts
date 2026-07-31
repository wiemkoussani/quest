export const INTRO_CONFIG_COMPANY = {
  listCompanies: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to the <strong>Companies module</strong> tutorial in Quest.<br>This guide will help you understand how to manage companies, apply filters and perform actions on each company.',
        position: 'bottom',
      },
      {
        element: '#addCompanyButton',
        title: 'Create a Company',
        intro: 'Click this button to <strong>create a new company</strong>.',
        position: 'left',
      },
      {
        element: '#companyListSpeedDial',
        title: 'Quick Actions',
        intro:
          'Access <strong>quick actions</strong> for the companies list.<br>You can modify the display, <strong>export</strong> or <strong>import data</strong>.',
        position: 'left',
      },
      {
        element: '#companyFilterButton',
        title: 'Filter Companies',
        intro:
          'Use this filter to <strong>refine the companies list</strong>.<br>You can search by <strong>country, category, linked entities or office in charge</strong>.',
        position: 'left',
      },
      {
        element: '#companyListTable',
        title: 'Companies List',
        intro:
          'This table displays <strong>all registered companies</strong> in the system.<br>You can view key information and quickly access each company profile.',
        position: 'top',
      },
      {
        element: '#companyActionsButtons',
        title: 'Company Actions',
        intro:
          'These buttons allow you to <strong>manage a company</strong>.<br>You can <strong>edit it, open additional options, view audit history or delete it</strong> depending on your permissions.',
        position: 'left',
      },
    ],
  },
  editcompany: {
    steps: [
      {
        title: 'Welcome To The Company Overview Page',
        intro:
          'Here you can <strong>view and edit company details</strong>, manage activities, contacts, documents, follow-ups and relations.<br>',
        position: 'top',
      },
      {
        element: '#companySideBar',
        title: 'Company Navigation',
        intro:
          'Use this menu to navigate through the <strong>company sections</strong>.<br>' +
          'You can access the profile, activities, contacts, documents, follow-ups and relations.<br>' +
          'Some sections may appear depending on your <strong>permissions and access rights</strong>.',
        position: 'right',
      },
      {
        element: '#companyViewSwitcherTabs',
        title: 'Company Views',
        intro:
          'Use these tabs to switch between the <strong>company dashboard</strong> and the <strong>edit company view</strong>.<br>This allows you to either review company information or update its details.',
        position: 'top',
      },
      //dashboard
      {
        element: '#companyProfileOverview',
        title: 'Company Profile',
        intro:
          'This page displays the <strong>complete profile of a company</strong>.<br>You can review its main information, sectors, timeline, relations and recent activities.',
        position: 'top',
      },
      {
        element: '#companyProfileHeader',
        title: 'Company Overview',
        intro:
          'This section displays the <strong>main company information</strong> including logo, name, category, description and website.<br>It provides a quick overview of the company identity.',
        position: 'bottom',
      },

      {
        element: '#companyMainInformationSection',
        title: 'Main Information',
        intro:
          'Here you can see the <strong>main information about the company</strong> including its official name, category, description and website.',
        position: 'right',
      },
      {
        element: '#companyDetailsSection',
        title: 'Company Details',
        intro:
          'This section contains additional company details such as <strong>primary sector, secondary sectors, main contact and company owner</strong>.',
        position: 'left',
      },
      {
        element: '#companyTimelineSection',
        title: 'Company Timeline',
        intro:
          'This timeline displays the <strong>key milestones of the company</strong> such as identification date, investment events or other important stages.',
        position: 'left',
      },
      {
        element: '#companyRelationsSection',
        title: 'Company Relations',
        intro:
          'This section visualizes the <strong>relationships between this company and other entities</strong> in the system.',
        position: 'top',
      },
      {
        element: '#companyActivitiesSection',
        title: 'Recent Activities',
        intro:
          'Here you can see the <strong>latest activities related to the company</strong> such as meetings, calls or interactions recorded in the CRM.',
        position: 'top',
      },
      //edit company profile
      {
        element: '#companyProfileFormSection',
        title: 'Edit Company',
        intro:
          'Welcome to the <strong>Edit Company</strong> page.<br>This form is organized into <strong>sections</strong> to help you update company information, contacts, activity and other related details.',
        position: 'top',
      },
      {
        element: '#companyEditMainInformationSection',
        title: 'Main Information',
        intro:
          'Edit the <strong>main company details</strong> here.<br>You can update the logo, name, contacts, category, type and other key information.',
        position: 'right',
      },

      {
        element: '#companyProfileAccordion',
        title: 'Company Sections',
        intro:
          'This page is organized into <strong>structured sections</strong> to make company management easier.<br>You can scroll through them to complete all company information.',
        position: 'bottom',
      },

      {
        element: '#companyInternalContactsSection',
        title: 'Internal Contacts',
        intro:
          'Assign the <strong>company owner and internal responsible users</strong> who manage this company inside the system.',
        position: 'left',
      },
      {
        element: '#companyRegionSection',
        title: 'Location & Region',
        intro:
          'Define the <strong>geographical information</strong> of the company including region, country and operational location.',
        position: 'left',
      },
      {
        element: '#companyAdditionalInformationSection',
        title: 'Additional Information',
        intro:
          'Add <strong>extra company data</strong> such as external links, additional identifiers or complementary information.',
        position: 'top',
      },
      {
        element: '#companyActivitySectorSection',
        title: 'Activity & Sector',
        intro: 'Describe the <strong>business activity and sector classification</strong> of the company.',
        position: 'top',
      },
      {
        element: '#companyKeyFiguresSection',
        title: 'Key Figures',
        intro:
          'This section stores <strong>important financial or operational indicators</strong> related to the company.',
        position: 'top',
      },
      {
        element: '#companyMainTermsSection',
        title: 'Main Terms',
        intro: 'Define the <strong>main contractual or operational terms</strong> associated with this company.',
        position: 'top',
      },
      {
        element: '#companyKeyDatesSection',
        title: 'Key Dates',
        intro: 'Track the <strong>important milestones and lifecycle dates</strong> of the company.',
        position: 'top',
      },
      {
        element: '#companyAssociatedDealsSection',
        title: 'Associated Deals',
        intro:
          'This section displays <strong>all deals related to this company</strong> and allows you to navigate between them.',
        position: 'top',
      },
      {
        element: '#editCompanyFooter',
        title: 'Finalize',
        intro: 'click <strong>Save</strong> to apply the changes or <strong>Cancel</strong> to discard them.',
        position: 'top',
      },
      //activities
      {
        element: '#activitiesSection',
        title: 'Activities & Meetings',
        intro:
          'This section allows you to manage <strong>meetings, actions and activities</strong> related to the company.<br>' +
          'Use the <strong>+</strong> button to quickly add new items when you have the required permissions.',
        position: 'top',
      },
      {
        element: '#companyGovernanceMeetingsAccordion',
        title: 'Meetings',
        intro:
          'This accordion groups the <strong>governance meetings</strong> related to the company.<br>You can review discussions and decisions for each meeting category.',
        position: 'top',
      },
      {
        element: '#addGovernanceMeetingButton',
        title: 'Add Meeting',
        intro: 'Click this button to <strong>add a new meeting</strong> to the selected category.',
        position: 'left',
      },
      {
        element: '#companyActionsNextStepsAccordion',
        title: 'Actions & Next Steps',
        intro:
          'This section tracks the <strong>actions and next steps</strong> decided during meetings or company follow-ups.',
        position: 'top',
      },
      {
        element: '#companyActivitiesAccordion',
        title: 'Activities',
        intro:
          'This section records the <strong>activities related to the company</strong> such as meetings, calls or interactions.',
        position: 'top',
      },
      //key contacts
      {
        element: '#companyKeyContactsTabs',
        title: 'Key Contacts',
        intro:
          'Use these tabs to switch between <strong>all contacts, main contacts and operational contacts</strong>.<br>Select a tab to quickly view the corresponding contact list.',
        position: 'top',
      }, // contacts
      {
        element: '#contactsWindow',
        title: 'Key Contacts',
        intro:
          'This section allows you to manage the <strong>key contacts of the company</strong>.<br>Contacts are organized into <strong>Main Contacts</strong> and <strong>Operational Contacts</strong> depending on their role in the company.',
        position: 'top',
      },
      {
        element: '#addContact',
        title: 'Add Contact',
        intro: 'Click here to <strong>add a new contact</strong> associated with this company.',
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
          'Use these filters to <strong>search and refine the company contact list</strong>.<br>You can filter by <strong>name, type, country, organization or tags</strong> to quickly find a contact.',
        position: 'top',
      },
      {
        element: '#allContacts',
        title: 'Contacts List',
        intro:
          'This table displays the <strong>contacts linked to this company</strong> along with their main information.',
        position: 'top',
      },
      {
        element: '#actionsContact',
        title: 'Contact Actions',
        intro:
          'Use these <strong>action buttons</strong> to manage contacts, such as <strong>editing, auditing or deleting</strong>, depending on your access rights.',
        position: 'top',
      }, // Documents
      {
        element: '#documentsWelcome',
        title: 'Company Documents',
        intro: 'This section allows you to <strong>upload and manage documents related to the company</strong>.',
        position: 'left',
      },
      {
        element: '#addDocument',
        title: 'Add Document',
        intro: 'Click here to <strong>upload a new document</strong> associated with this company.',
        position: 'top',
      },
      {
        element: '#documentsFilterButton',
        title: 'Search & Filter',
        intro:
          'Use these filters to <strong>quickly find company documents</strong>.<br>You can filter by <strong>category, type, date or related information</strong>.',
        position: 'top',
      },
      {
        element: '#allDocuments',
        title: 'Documents List',
        intro:
          'This table displays <strong>all documents linked to the company</strong>.<br>You can browse the list or use the search bar to locate a specific document.',
        position: 'top',
      },
      {
        element: '#documentsActions',
        title: 'Document Actions',
        intro:
          'Use these <strong>action buttons</strong> to manage documents, such as <strong>viewing, editing, checking history or deleting</strong>, depending on your access rights.',
        position: 'left',
      },
      // Follow Ups
      {
        element: '#followUpSection',
        title: 'Follow Ups',
        intro:
          'This section allows you to manage <strong>follow-up actions related to the company</strong>.<br>You can track tasks, deadlines and progress to ensure proper follow-up.',
        position: 'top',
      },
      {
        element: '#addFollowUpBtn',
        title: 'Add Follow Up',
        intro:
          'Click here to <strong>create a new follow-up</strong> and track an action or task related to the company.',
        position: 'left',
      },
      {
        element: '#followUpTable',
        title: 'Follow Up List',
        intro:
          'This table displays <strong>all follow-ups associated with the company</strong> including their description, due date and status.',
        position: 'top',
      },
      {
        element: '#followUpActions',
        title: 'Follow Up Actions',
        intro:
          'Use these <strong>action buttons</strong> to <strong>edit, delete or view the history</strong> of a follow-up depending on your permissions.',
        position: 'left',
      }, // Relations
      {
        element: '#relationsWelcome',
        title: 'Relations',
        intro:
          'This section allows you to manage the <strong>relations linked to the company</strong>.<br>Relations connect the company with other entities and define how they are related.',
        position: 'top',
      },
      {
        element: '#addRelationBtn',
        title: 'Add Relation',
        intro: 'Click here to <strong>create a new relation</strong> between this company and another entity.',
        position: 'left',
      },
      {
        element: '#relationsFilter',
        title: 'Search & Filter',
        intro:
          'Use this filter to <strong>search and refine the relations list</strong>.<br>You can filter by <strong>entity, entity type or relation type</strong>.',
        position: 'top',
      },
      {
        element: '#relationsTable',
        title: 'Relations List',
        intro: 'This table displays <strong>all relations associated with the company</strong> and their main details.',
        position: 'top',
      },
      {
        element: '#relationsActions',
        title: 'Relation Actions',
        intro:
          'Use these <strong>action buttons</strong> to manage relations, such as <strong>editing, deleting or viewing the audit history</strong> depending on your permissions.',
        position: 'left',
      },
      {
        element: '#committeeSection',
        title: 'Company Committees',
        intro:
          'This section allows you to <strong>manage committees related to the company</strong>.<br>You can view existing committees, create new ones and track their activities.',
        position: 'bottom',
      },
      {
        element: '#addCommitteeButton',
        title: 'Create a Committee',
        intro: 'Click this button to <strong>create a new committee</strong> associated with the company.',
        position: 'left',
      },
      {
        element: '#committeeListSpeedDial',
        title: 'Quick Actions',
        intro:
          'Click this button to open the <strong>quick actions menu</strong>.<br>' +
          'It provides additional tools such as <strong>exporting data</strong> or <strong>customizing the table view</strong>.',
        position: 'left',
      },
      {
        element: '#committeeFilterButton',
        title: 'Filter Committees',
        intro:
          'Use these filters to <strong>quickly find company committees</strong>.<br>You can search by <strong>type, date, location or participants</strong>.',
        position: 'left',
      },
      {
        element: '#committeeListTable',
        title: 'Committees List',
        intro:
          'This table displays <strong>all committees linked to the company</strong>.<br>It provides key information such as the <strong>type, date, location and related details</strong>.',
        position: 'top',
      },
      {
        element: '#committeeActionsButtons',
        title: 'Committee Actions',
        intro:
          'Use these <strong>action buttons</strong> to manage committees.<br>You can <strong>edit, view history or delete</strong> a committee depending on your permissions.',
        position: 'left',
      },
    ],
  },
  addcompany: {
    steps: [
      {
        title: 'Welcome to Company Creation',
        intro:
          'This guide will help you <strong>create a new company</strong> by providing the main identification, classification, ownership, and contact information.',
        position: 'top',
      },
      {
        element: '#formcompany',
        title: 'Company Information',
        intro:
          'Start by entering the <strong>basic company details</strong> such as the name, short name, identifier, and category.',
        position: 'top',
      },
      {
        element: '#companyCategory',
        title: 'Company Classification',
        intro: 'Select the <strong>category and type</strong> to classify the company within the system.',
        position: 'top',
      },
      {
        element: '#companyOwners',
        title: 'Company Owners',
        intro:
          'Assign one or more <strong>owners responsible for this company</strong>. These users will manage the relationship.',
        position: 'top',
      },
      {
        element: '#companyMainContacts',
        title: 'Main Contacts',
        intro:
          'Associate <strong>key contacts related to the company</strong> to maintain communication and relationship tracking.',
        position: 'top',
      },
      {
        element: '#companyTags',
        title: 'Tags',
        intro: 'Add <strong>tags</strong> to categorize the company and make it easier to search and organize.',
        position: 'top',
      },
      {
        element: '#companyProfileName',
        title: 'Name',
        intro: 'Provide the <strong>company name</strong>.<br>This is required to identify the profile.',
        position: 'top',
      },
      {
        element: '#companyProfileLocation',
        title: 'Location',
        intro: 'Define the <strong>country and office</strong>.<br>This determines where the company is managed.',
        position: 'top',
      },
      {
        element: '#companyProfileClassification',
        title: 'Classification',
        intro: 'Define the <strong>sector classification</strong>.<br>This helps categorize the company activity.',
        position: 'top',
      },
      {
        element: '#companyProfileFunds',
        title: 'Funds',
        intro: 'Associate the <strong>relevant funds</strong>.<br>This links the company to investments.',
        position: 'top',
      },
      {
        element: '#companyProfileDescription',
        title: 'Description',
        intro: 'Provide additional <strong>information about the company</strong>.',
        position: 'top',
      },
      {
        element: '#companyProfileActions',
        title: 'Actions',
        intro: 'Use this section to <strong>save your changes</strong> or cancel.',
        position: 'top',
      },
      {
        element: '#savecompany',
        title: 'Save Company',
        intro: 'Click <strong>Save</strong> to create the company and store the information.',
        position: 'top',
      },
    ],
  },
  companyProfileMetricConfiguration: {
    steps: [],
  },
};
