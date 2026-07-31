export const INTRO_CONFIG_COMPLIANCE = {
  complianceRulesList: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to the <strong>Rules Engine</strong>.<br>' +
          'This feature allows you to <strong>define decision logic</strong> across Quest modules.<br>' +
          'Rules help you <strong>monitor data, control access, and trigger alerts</strong> based on your own criteria.',
        position: 'top',
      },
      {
        element: '#addComplianceRules',
        title: 'Add Rule',
        intro:
          'Click here to <strong>create and manage a rule</strong>.<br>' +
          'You will define a <strong>scope</strong> and configure <strong>criteria</strong> to control how data is evaluated.',
        position: 'left',
      },
      {
        element: '#complianceRulesSpeedDial',
        title: 'Access Rights Options',
        intro:
          'Use this menu to <strong>manage access rights</strong>.<br><br>' +
          'Choose to <strong>apply or not apply access rights</strong> for rules.',
        position: 'left',
      },
      {
        element: '#allComplianceRules',
        title: 'Rules List',
        intro:
          'This table displays all <strong>configured rules</strong>.<br>' +
          'Each rule defines how data is <strong>filtered, monitored, and evaluated</strong> within its selected scope.',
        position: 'top',
      },
      {
        element: '#complianceRulesActions',
        title: 'Rule Actions',
        intro:
          'From here you can <strong>manage each rule</strong>.<br>' +
          'You can <strong>edit, delete, or apply</strong> a rule to instantly see results based on its criteria.',
        position: 'left',
      },
    ],
  },

  complianceAlertsList: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to <strong>Compliance Alerts</strong>.<br>' +
          'This module allows you to <strong>monitor critical data automatically</strong> based on rules.<br>' +
          'You will be <strong>alerted</strong> when defined conditions are met.',
        position: 'top',
      },
      {
        element: '#addComplianceAlertBtn',
        title: 'Add Alert',
        intro:
          'Click here to <strong>create and manage an alert</strong>.<br>' +
          'You will link it to a <strong>rule</strong>, define its <strong>scope</strong>, and configure notifications.',
        position: 'left',
      },
      {
        element: '#complianceAlertsTable',
        title: 'Alerts List',
        intro:
          'This table shows all <strong>configured alerts</strong>.<br>' +
          'Each alert monitors data continuously based on its <strong>rule and scope</strong>.',
        position: 'top',
      },
      {
        element: '#complianceAlertActions',
        title: 'Alert Actions',
        intro:
          'From here you can <strong>manage each alert</strong>.<br>' +
          'You can <strong>activate, update, or remove</strong> alerts.',
        position: 'left',
      },
    ],
  },

  addComplianceRule: {
    steps: [
      {
        title: 'Welcome To Add Rule',
        intro:
          'Create a <strong>rule</strong> to define how data is <strong>filtered and evaluated</strong>.<br>' +
          'This rule will later be used to <strong>trigger alerts and enforce compliance logic</strong>.',
        position: 'top',
      },
      {
        element: '#ruleDefinition',
        title: 'Rule Definition',
        intro:
          'Start by defining the <strong>label</strong> and selecting the <strong>scope</strong>.<br>' +
          'The scope determines which <strong>fields and data</strong> will be available for your rule.',
        position: 'bottom',
      },
      {
        element: '#ruleCriteriaList',
        title: 'Criteria List',
        intro:
          'Once the scope is selected, this section becomes active.<br>' +
          'It represents the <strong>structure of your rule conditions</strong>.',
        position: 'bottom',
      },
      {
        element: '#ruleFooterActions',
        title: 'Save Rule',
        intro:
          'Click <strong>Save</strong> to confirm your rule.<br>' +
          'You can then <strong>apply it</strong> from the list to view matching results.',
        position: 'top',
      },
    ],
  },
  editComplianceRule: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to <strong>Edit Rule</strong>.<br><br>' +
          'Update an existing <strong>rule</strong> to refine how data is <strong>filtered and evaluated</strong>.<br><br>' +
          'Changes will impact <strong>alerts and compliance logic</strong> linked to this rule.',
        position: 'top',
      },

      {
        element: '#ruleDefinition',
        title: 'Rule Definition',
        intro:
          'Update the <strong>label</strong> or adjust the <strong>scope</strong>.<br><br>' +
          'The scope controls which <strong>fields and data</strong> are used.',
        position: 'bottom',
      },

      {
        element: '#ruleCriteriaList',
        title: 'Criteria List',
        intro:
          'Review existing <strong>criteria</strong>.<br><br>' +
          'You can <strong>modify or reorganize</strong> the rule conditions here.',
        position: 'bottom',
      },

      {
        element: '#ruleCriteriaBuilder',
        title: 'Edit Criteria',
        intro:
          'Adjust your <strong>criteria</strong>.<br>' +
          'Update <strong>fields</strong>, <strong>operations</strong>, or combine conditions using <strong>And</strong> or <strong>Or</strong>.',
        position: 'bottom',
      },

      {
        element: '#ruleFooterActions',
        title: 'Save Changes',
        intro:
          'Click <strong>Save</strong> to apply your updates.<br><br>' +
          'The rule will be updated and used in <strong>alerts and monitoring</strong>.',
        position: 'top',
      },
    ],
  },
  complianceAlert: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to the <strong>Alert configuration</strong>.<br>' +
          'Here you will create an alert based on a <strong>rule</strong> to <strong>monitor data and receive notifications</strong>.',
        position: 'top',
      },
      {
        element: '#complianceAlert',
        title: 'Manage Alert',
        intro:
          'This page allows you to <strong>manage a compliance alert</strong>.<br>' +
          'Alerts are built using rules and help you <strong>track important information</strong>.',
        position: 'right',
      },
      {
        element: '#complianceAlertSteps',
        title: 'Configuration Steps',
        intro: 'Follow these steps to <strong>configure your alert</strong> step by step.',
        position: 'right',
      },
      {
        element: '#complianceAlertBasicInfo',
        title: 'Basic Information',
        intro:
          'Define the <strong>alert name</strong> and select the <strong>alert scope</strong>.<br>' +
          'The scope determines which data will be monitored.',
        position: 'right',
      },
      {
        element: '#alertActiveToggle',
        title: 'Activation',
        intro: 'Enable or disable the alert.<br>' + 'Only <strong>active alerts</strong> are monitored and triggered.',
        position: 'right',
      },
      {
        element: '#complianceAlertTarget',
        title: 'Monitoring Target',
        intro:
          'Define what to monitor using:<br>' +
          '<strong>Exclude</strong> to remove specific data from monitoring<br>' +
          '<strong>Restrict to</strong> to focus only on selected data',
        position: 'right',
      },
      {
        element: '#addComplianceRule',
        title: 'Add Rule',
        intro:
          'Click here to <strong>create new rule</strong>.' +
          'Rules define the <strong>logic behind the alert</strong>.',
        position: 'right',
      },
      {
        element: '#complianceAlertRules',
        title: 'Alert Rule',
        intro:
          'Select the <strong>rule</strong> that will trigger the alert.<br>' +
          'Also define the <strong>severity level</strong>: Minor, Major, or Critical.',
        position: 'right',
      },

      {
        element: '#alertRange',
        title: 'Notification Range',
        intro:
          'Define the <strong>time range</strong> during which you want to receive alerts.<br>' +
          'Choose the <strong>notification channel</strong>: Email, application, or both.',
        position: 'right',
      },
      {
        element: '#alertTargets',
        title: 'Recipients',
        intro: 'Select the <strong>users or roles</strong> who will receive the alert.',
        position: 'right',
      },
      {
        element: '#alertFrequency',
        title: 'Frequency',
        intro:
          'Define how often the system <strong>checks the rule</strong>.<br>' +
          'You can choose minutes, hours, days, weeks, or months.',
        position: 'right',
      },
      {
        element: '#complianceAlertFooter',
        title: 'Finalize',
        intro:
          'Use <strong>Next</strong> and <strong>Back</strong> to navigate.<br>' +
          'Click <strong>Save</strong> to confirm the alert.<br>',
        position: 'right',
      },
    ],
  },
  criteriaManagement: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to <strong>Criteria Management</strong>.<br><br>' +
          'Here you define how your <strong>rule logic</strong> is built by selecting and organizing criterias.',
        position: 'top',
      },
      {
        element: '#availableCriteriaList',
        title: 'Available Criterias',
        intro:
          'This list contains all <strong>available fields</strong> based on the selected scope.<br><br>' +
          'Drag a field to start building your rule.',
        position: 'right',
      },
      {
        element: '#selectedCriteriaList',
        title: 'Selected Criterias',
        intro:
          'Drop fields here to <strong>build your rule</strong>.<br><br>' +
          'Each selected criteria becomes part of your <strong>decision logic</strong>.',
        position: 'left',
      },
      {
        element: '#selectedCriteriaActions',
        title: 'Manage Criteria',
        intro:
          'Remove a criteria if needed.<br><br>' +
          'This helps you <strong>refine and adjust</strong> your rule conditions.',
        position: 'left',
      },
      {
        element: '#ruleCriteriaFooter',
        title: 'Save Changes',
        intro:
          'Click <strong>Save</strong> to confirm your criteria.<br><br>' +
          'Or <strong>Cancel</strong> to discard changes.',
        position: 'top',
      },
    ],
  },
};
