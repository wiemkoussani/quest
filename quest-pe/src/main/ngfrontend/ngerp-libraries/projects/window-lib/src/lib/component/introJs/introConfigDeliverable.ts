export const INTRO_CONFIG_DELIVERABLE = {
  Catalog: {
    steps: [
      {
        title: 'Welcome to Metric Management',
        intro:
          'Manage your <strong>metric catalog</strong> in Quest: organize sections, edit structures, and prepare data for deliverables.',
        position: 'top',
      },
      {
        element: '#metricsCatalogAddSectionButton',
        title: 'Add a Section',
        intro: 'Click here to <strong>create a new section</strong> and start structuring your metrics.',
        position: 'left',
      },
      {
        element: '#metricsCatalogSearchSection',
        title: 'Search Metrics',
        intro: 'Search by <strong>metric name, description, or section</strong>.',
        position: 'bottom',
      },
      {
        element: '#metricsCatalogCarousel',
        title: 'Main Workspace',
        intro: 'This is your <strong>main working area</strong> where you can explore, edit, or select metrics.',
        position: 'top',
      },
      {
        element: '#metricsCatalogSectionCard',
        title: 'Section Card',
        intro:
          'Each card represents a <strong>metric section</strong> with its hierarchical structure. You can <strong>expand, add, edit, or delete metrics and subsections</strong> inside it.',
        position: 'top',
      },
      {
        element: '#metricsCatalogSectionHeader',
        title: 'Section Title',
        intro: 'This defines the <strong>group of metrics</strong> .',
        position: 'bottom',
      },

      {
        element: '#metricsCatalogSectionActions',
        title: 'Section Actions',
        intro: 'Here you can <strong>edit or delete the entire section</strong>.',
        position: 'left',
      },
      {
        element: '#metricsCatalogRowActions',
        title: 'Manage Items',
        intro: 'Use these actions to <strong>add, edit, or remove items</strong> inside the structure.',
        position: 'left',
      },
      // carrousel navigation
      {
        element: '#metricsCatalogCarousel .p-carousel-prev',
        title: 'Navigate Sections',
        intro: 'Use these arrows to switch between <strong>different metric groups</strong>.',
        position: 'right',
      },
      {
        element: '#metricsCatalogCarousel .p-carousel-next',
        title: 'Navigate Sections',
        intro: 'Continue browsing <strong>more sections</strong> here.',
        position: 'left',
      },
      {
        element: '#metricsCatalogCarousel .p-carousel-indicators',
        title: 'Quick Navigation',
        intro: 'Use these indicators to <strong>jump directly to a specific metric section</strong>.',
        position: 'top',
      },
      {
        element: '#metricsCatalogFooterActions',
        title: 'Finalize Action',
        intro: 'Use these buttons to <strong>save, cancel, or validate</strong> your changes or selection.',
        position: 'top',
      },
    ],
  },
  Task: {
    steps: [
      {
        title: 'Welcome To Deliverables Tasks List',
        intro:
          'Manage <strong>deliverable tasks</strong><br>' +
          'Track tasks, monitor status and control deliverable workflows',
        position: 'top',
      },
      {
        element: '#deliverableTasksSpeedDial',
        title: 'Options',
        intro: 'Access additional options<br>' + '<strong>Customize table columns</strong> and manage display settings',
        position: 'left',
      },
      {
        element: '#addDeliverableTask',
        title: 'Add Task',
        intro: 'Create a <strong>new deliverable task</strong><br>' + 'Define task details and workflow configuration',
        position: 'bottom',
      },

      {
        element: '#deliverableTasksFilter',
        title: 'Filter & Search',
        intro:
          'Refine the list using <strong>filters</strong><br>' + 'Filter by deal or date to focus on relevant tasks',
        position: 'left',
      },
      {
        element: '#deliverableTasksList',
        title: 'Tasks List',
        intro: 'View all <strong>deliverable tasks</strong><br>' + 'Monitor status, category, period and activation',
        position: 'top',
      },
      {
        element: '#deliverableTasksActions',
        title: 'Task Actions',
        intro: 'Manage each task<br>' + '<strong>View details or delete</strong> depending on your permissions',
        position: 'left',
      },
    ],
  },

  Metric: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to the <strong>Metrics module</strong> tutorial in Quest.<br>' +
          'Here you can <strong>create, track, and manage key performance metrics</strong> for your portfolio.',
        position: 'top',
      },
      {
        element: '#addMetric',
        title: 'Add Metric',
        intro:
          'Click here to <strong>create a new metric</strong>.<br>' +
          'You will define details like <strong>company, category, and period</strong>.',
        position: 'bottom',
      },
      {
        element: '#mertricsSpeedDialButton',
        title: 'Display Options',
        intro:
          'Click here to <strong>customize how data is displayed</strong>.<br>' +
          'Use the <strong>column modifier</strong> to show, hide, or reorder columns as you want.',
        position: 'left',
      },
      {
        element: '#filterButtonMetrics',
        title: 'Filters',
        intro:
          'Open filters to <strong>refine your metrics list</strong>.<br>' +
          'Filter by <strong>company or category</strong> to find specific data quickly.',
        position: 'bottom',
      },
      {
        element: '#allMetrics',
        title: 'Metrics Table',
        intro:
          'This table displays all your <strong>metrics</strong>.<br>' +
          'You can review key information like <strong>company, category, period, and documents</strong>.',
        position: 'top',
      },
      {
        element: '#actionButtonsMetrics',
        title: 'Row Actions',
        intro:
          'Each row has <strong>actions to manage the metric</strong>.<br>' +
          'You can <strong>edit the metric or access more options</strong> for it.',
        position: 'left',
      },
    ],
  },
  addMetric: {
    steps: [
      {
        title: 'Welcome to the Metric management',
        intro:
          'Here you can <strong>create or update a metric</strong>.<br>' +
          'Define its <strong>period, scenario, company, and associated data</strong>.',
        position: 'top',
      },

      {
        element: '#formMetric',
        title: 'Metric Form',
        intro:
          'Use this form to <strong>manage the metric information</strong>.<br>' +
          'Complete the required fields to ensure consistent data.',
        position: 'top',
      },

      {
        element: '#identifierInputSection',
        title: 'Period Identifier',
        intro:
          'Define the <strong>reporting period identifier</strong>.<br>' +
          'It links the metric to a <strong>specific reporting context</strong>.',
        position: 'bottom',
      },

      {
        element: '#datePeriodSelector',
        title: 'Date or Period',
        intro:
          'Choose whether the metric is linked to a <strong>specific date or a structured period</strong>.<br>' +
          'This determines how the data is organized over time.',
        position: 'bottom',
      },

      {
        element: '#periodTypeSelector',
        title: 'Period Configuration',
        intro:
          'Define the <strong>structure of the period</strong> such as month, quarter, or year.<br>' +
          'Complete the values to build the reporting period.',
        position: 'top',
      },

      {
        element: '#scenarioSelector',
        title: 'Scenario',
        intro:
          'Select the <strong>scenario</strong> associated with the metric.<br>' +
          'Examples include <strong>Reporting or Forecasted</strong>.',
        position: 'bottom',
      },

      {
        element: '#addidentifierr',
        title: 'Quick Identifier',
        intro: 'Quickly <strong>add or generate an identifier</strong>.<br>' + 'Useful when working in input mode.',
        position: 'bottom',
      },

      {
        element: '#companyTemplateFieldset',
        title: 'Company & Template',
        intro:
          'Manage the <strong>company and template</strong> of the metric.<br>' +
          'Select a company, choose a template, and optionally <strong>attach a document</strong>.',
        position: 'top',
      },
      {
        element: '#metricBasicInfo',
        title: 'Basic information',
        intro: '<strong>Enter metric name and identifier here</strong><br>Both fields are required.',
        position: 'top',
      },
      {
        element: '#metricConfiguration',
        title: 'Configuration',
        intro:
          '<strong>Select reporting format and definition</strong><br>Choose format and provide guidance if needed.',
        position: 'top',
      },
      {
        element: '#metricAdditionalSettings',
        title: 'Additional settings',
        intro: '<strong>Optional settings</strong><br>Define quantity type and level if needed.',
        position: 'top',
      },
      {
        element: '#saveMetric',
        title: 'Save Changes',
        intro: 'Save your <strong>metric changes</strong> or creation.',
        position: 'top',
      },
    ],
  },
  template: {
    steps: [
      {
        title: 'Welcome to the Template module',
        intro: 'Templates define the <strong>structure of metrics</strong> used in deliverables and reporting.',
        position: 'top',
      },
      {
        element: '#addTemplate',
        title: 'Add Template',
        intro:
          'Click here to <strong>create a new template</strong>.<br>This will define how metrics are organized and displayed.',
        position: 'bottom',
      },
      {
        element: '#search1',
        title: 'Search',
        intro: 'Use this field to <strong>find a template</strong>.<br>Filter by name or category.',
        position: 'top',
      },
      {
        element: '#allTemplates',
        title: 'Templates List',
        intro:
          'This table shows all <strong>available templates</strong>.<br>They are used to structure metrics in deliverables.',
        position: 'top',
      },
      {
        element: '#editTemplate',
        title: 'Edit Template',
        intro: 'Click here to <strong>update the selected template</strong>.<br>You can adjust its configuration.',
        position: 'top',
      },
      {
        element: '#cloneTemplate',
        title: 'Clone Template',
        intro: 'Click here to <strong>duplicate a template</strong>.<br>This helps reuse an existing structure.',
        position: 'top',
      },
      {
        element: '#showTemplate',
        title: 'Template Instance',
        intro:
          'Click here to <strong>open the template structure</strong>.<br>Metrics and groups can be viewed and organized here.',
        position: 'top',
      },
      {
        element: '#deleteTemplate',
        title: 'Delete Template',
        intro: 'Click to <strong>remove a template</strong>.<br>This action is permanent.',
        position: 'top',
      },
    ],
  },
  addTemplate: {
    steps: [
      {
        title: 'Welcome to add template',
        intro: 'A template defines how <strong>metrics are structured</strong> before being used in deliverables.',
        position: 'top',
      },
      {
        element: '#templateNameSection',
        title: 'Template name',
        intro: 'Provide a <strong>name for the template</strong>.<br>This will be used to identify it in the catalog.',
        position: 'top',
      },
      {
        element: '#templateCategorySection',
        title: 'Category',
        intro: 'A <strong>category can be assigned</strong> to organize templates and support selection logic.',
        position: 'top',
      },
      {
        element: '#templateDescriptionSection',
        title: 'Description',
        intro: 'A <strong>description can be added</strong> to explain the purpose of the template.',
        position: 'top',
      },
      {
        element: '#templateLayoutSection',
        title: 'Layout',
        intro:
          'Select a <strong>layout structure</strong>.<br>This defines how metric groups and values will be displayed.',
        position: 'top',
      },
      {
        element: '#templateActions',
        title: 'Actions',
        intro: 'Use this section to <strong>save the new template</strong> or cancel the creation.',
        position: 'top',
      },
    ],
  },
  addTemplateGroup: {
    steps: [
      {
        title: 'Welcome to add template group',
        intro:
          'A template group is used to <strong>organize multiple templates together</strong>.<br>It helps structure and manage template selection.',
        position: 'top',
      },
      {
        element: '#manageTemplateGroupNameSection',
        title: 'Group name',
        intro: 'Provide a <strong>name for the group</strong>.<br>This will identify it in the list.',
        position: 'top',
      },
      {
        element: '#manageTemplateGroupSection',
        title: 'Templates',
        intro: 'Templates can be <strong>selected and grouped here</strong>.<br>Multiple templates can be associated.',
        position: 'top',
      },
      {
        element: '#manageTemplateGroupActions',
        title: 'Actions',
        intro: 'Use this section to <strong>save the group</strong> or cancel.',
        position: 'top',
      },
    ],
  },

  editTemplateGroup: {
    steps: [
      {
        title: 'Welcome to edit template group',
        intro:
          'This form allows you to <strong>update an existing template group</strong>.<br>You can manage its name and associated templates.',
        position: 'top',
      },
      {
        element: '#manageTemplateGroupNameSection',
        title: 'Group name',
        intro: 'The <strong>group name can be updated</strong> if needed.',
        position: 'top',
      },
      {
        element: '#manageTemplateGroupSection',
        title: 'Templates',
        intro: 'Templates can be <strong>added or removed</strong> from the group.',
        position: 'top',
      },
      {
        element: '#manageTemplateGroupActions',
        title: 'Actions',
        intro: 'Use this section to <strong>save your changes</strong> or cancel.',
        position: 'top',
      },
    ],
  },
  editTemplate: {
    steps: [
      {
        title: 'Welcome to edit template',
        intro: 'Here you <strong>can review and update</strong> the existing template configuration.',
        position: 'top',
      },
      {
        element: '#templateNameSection',
        title: 'Template name',
        intro: 'The <strong>template name can be updated</strong> if needed.<br>It remains the main identifier.',
        position: 'top',
      },
      {
        element: '#templateCategorySection',
        title: 'Category',
        intro: 'The <strong>category can be adjusted</strong> to better organize the template.',
        position: 'top',
      },
      {
        element: '#templateDescriptionSection',
        title: 'Description',
        intro: 'The <strong>description can be refined</strong> to better reflect the template purpose.',
        position: 'top',
      },
      {
        element: '#templateLayoutSection',
        title: 'Layout',
        intro: 'The <strong>layout can be modified</strong> to reorganize how metrics are displayed.',
        position: 'top',
      },
      {
        element: '#templateActions',
        title: 'Actions',
        intro: 'Use this section to <strong>save your changes</strong> or cancel the update.',
        position: 'top',
      },
    ],
  },
  cloneTemplate: {
    steps: [
      {
        title: 'Welcome to clone template',
        intro: 'Here you can create a <strong>new template</strong> based on an existing one.',
        position: 'top',
      },
      {
        element: '#templateNameSection',
        title: 'Template name',
        intro: 'Provide a <strong>new name for the template</strong>.<br>This helps distinguish it from the original.',
        position: 'top',
      },
      {
        element: '#templateCategorySection',
        title: 'Category',
        intro: 'The <strong>category can be adjusted</strong> if needed.<br>It helps organize the new template.',
        position: 'top',
      },
      {
        element: '#templateDescriptionSection',
        title: 'Description',
        intro: 'The <strong>description can be updated</strong> to reflect the new usage.',
        position: 'top',
      },
      {
        element: '#templateLayoutSection',
        title: 'Layout',
        intro: 'The <strong>layout can be kept or adapted</strong> depending on your needs.',
        position: 'top',
      },
      {
        element: '#templateActions',
        title: 'Actions',
        intro: 'Use this section to <strong>save the new template</strong> or cancel.',
        position: 'top',
      },
    ],
  },
  templateWindow: {
    steps: [
      {
        title: 'Welcome to manage template content',
        intro: 'This is where the <strong>structure of metrics</strong> is defined.',
        position: 'top',
      },
      {
        element: '#overwriteVersionButton',
        title: 'Version overwrite',
        intro:
          'This option defines how <strong>previous versions are handled</strong>.<br>When enabled, existing data can be updated.',
        position: 'bottom',
      },
      {
        element: '#addIndicator',
        title: 'Add indicator group',
        intro:
          'This action allows you to <strong>add a new group of metrics</strong>.<br>Each group organizes related metrics.',
        position: 'bottom',
      },
      {
        element: '#templateContentSection',
        title: 'Template structure',
        intro:
          'The <strong>template content is displayed here</strong>.<br>It represents how metrics will appear and be grouped.',
        position: 'top',
      },
      {
        element: '#indicatorGroupList',
        title: 'Indicator groups',
        intro:
          'Groups can be <strong>reordered and adjusted</strong>.<br>They define how metrics are organized inside the template.',
        position: 'top',
      },
      {
        element: '#indicatorGroupActions',
        title: 'Group actions',
        intro:
          'These actions allow you to <strong>manage the group</strong>.<br>You can edit, add metrics or remove the group.',
        position: 'bottom',
      },
      {
        element: '#metricVisibilityControls',
        title: 'Visibility settings',
        intro:
          '<strong>Control where the metric is displayed</strong><br><br>' +
          '- Excel view (table display)<br>' +
          '- Deal overview<br>' +
          '- Investor portal<br>' +
          '- Investor key metric highlight<br>' +
          '- Company portal',
        position: 'bottom',
      },
      {
        element: '#addCalculatedMetric',
        title: 'Calculated metric',
        intro: 'A <strong>calculated metric can be created</strong>.<br>It is based on formulas using other metrics.',
        position: 'bottom',
      },
      {
        element: '#indicatorGroupContent',
        title: 'Metrics list',
        intro:
          'Metrics are displayed here and can be <strong>reordered</strong>.<br>This defines their position in the template.',
        position: 'top',
      },
      {
        element: '#templateContentFooter',
        title: 'Actions',
        intro: 'This section allows you to <strong>preview, save or cancel</strong> the template content.',
        position: 'top',
      },
    ],
  },
  addCalculatedMetric: {
    steps: [
      {
        title: 'Welcome',
        intro: 'This is a tutorial for the add calculated metric module in Quest',
        position: 'top',
      },
      {
        element: '#formSaddCalculatedMetric',
        title: 'Form Add Calculated Metric ',
        intro: 'This is the form of add calculated metric ',
        position: 'top',
      },
      {
        element: '#saveCalculatedMetric',
        title: 'Save Calculated Metric ',
        intro: 'Click to save the new  calculated metric',
        position: 'top',
      },
    ],
  },
  editCatalog: {
    steps: [
      {
        title: 'Welcome to indicator group management',
        intro: 'Indicator groups define how <strong>metrics are organized</strong> inside a template.',
        position: 'top',
      },
      {
        element: '#formeditcatalog',
        title: 'Indicator group',
        intro:
          'This form is used to <strong>manage the group label</strong>.<br>The label helps identify the group in the template.',
        position: 'top',
      },
      {
        element: '#saveeditcatalog',
        title: 'Save',
        intro: 'Save the <strong>updated group label</strong>.',
        position: 'top',
      },
    ],
  },
  crossFormula: {
    steps: [
      {
        title: 'Welcome to cross formula management',
        intro:
          'Cross formulas allow you to <strong>calculate metrics based on other metrics</strong>.<br>They help derive aggregated or comparative values across periods.',
        position: 'top',
      },
      {
        element: '#addCrossFormula',
        title: 'Add cross formula',
        intro:
          'Click to <strong>create a new cross formula</strong>.<br>You can define the metric, template and calculation logic.',
        position: 'bottom',
      },
      {
        element: '#allCrossFormula',
        title: 'Cross formulas list',
        intro:
          'This table shows all <strong>defined cross formulas</strong>.<br>Each row represents a calculation linked to a metric and a template.',
        position: 'top',
      },
      {
        element: '#crossFormulaActions',
        title: 'Manage formula',
        intro: 'Use these actions to <strong>update or remove a cross formula</strong>.',
        position: 'left',
      },
      //investor portal
      {
        element: '#investorPortalSection',
        title: 'Investor portal configuration',
        intro: 'This section is used to <strong>control how metrics are displayed</strong> in the investor portal.',
        position: 'top',
      },
      {
        element: '#investorPortalSettings',
        title: 'Display settings',
        intro:
          '<strong>Define visibility and display behavior</strong><br><br>' +
          '- Select which scenarios are visible<br>' +
          '- Control how period identifiers are displayed',
        position: 'top',
      },
      {
        element: '#saveinvestorportalconfig',
        title: 'Save',
        intro: 'Save the <strong>configuration changes</strong>.',
        position: 'top',
      },
      // template group
      {
        element: '#templateGroupSection',
        title: 'Template group management',
        intro:
          'Template groups allow you to <strong>organize templates together</strong>.<br>They can be used for configuration and assignment rules.',
        position: 'top',
      },
      {
        element: '#templateGroupCategory',
        title: 'Category',
        intro: 'Select a <strong>category</strong> to view related template groups.',
        position: 'bottom',
      },
      {
        element: '#addTemplateGroup',
        title: 'Add template group',
        intro:
          'Click to <strong>create a new template group</strong>.<br>You can define its name and associated templates.',
        position: 'bottom',
      },
      {
        element: '#templateGroupSearch',
        title: 'Search',
        intro: 'Use this field to <strong>filter template groups</strong>.',
        position: 'bottom',
      },
      {
        element: '#templateGroupList',
        title: 'Template groups list',
        intro: 'This table shows all <strong>template groups</strong>.<br>Each group contains a set of templates.',
        position: 'top',
      },
      {
        element: '#templateGroupActions',
        title: 'Manage group',
        intro: 'Use these actions to <strong>update or remove a template group</strong>.',
        position: 'left',
      },
      // template affectation
      {
        element: '#templateAffectationRulesSection',
        title: 'Template affectation',
        intro:
          'This section controls <strong>how templates are assigned</strong>.<br>Rules define which templates are applied depending on the context.',
        position: 'top',
      },
      {
        element: '#affectationCategory',
        title: 'Category',
        intro: 'Select a <strong>category</strong> to focus on a specific set of rules.',
        position: 'bottom',
      },
      {
        element: '#affectationRulesContainer',
        title: 'Rules',
        intro:
          'Each rule defines <strong>where and what to apply</strong>.<br>It links companies to the right templates.',
        position: 'top',
      },
      {
        element: '#addrule',
        title: 'Add rule',
        intro: 'Create a <strong>new rule</strong> to define a specific assignment of templates.',
        position: 'top',
      },
      {
        element: '#defaultAffectationContainer',
        title: 'Default behavior',
        intro:
          'This defines what happens when <strong>no rule applies</strong>.<br>It ensures templates are still assigned.',
        position: 'top',
      },
      {
        element: '#templateDefaultStrategy',
        title: 'Strategy',
        intro:
          'Choose the <strong>default assignment logic</strong>.<br>Apply all templates, none, or define a custom selection.',
        position: 'top',
      },
      {
        element: '#templateDefaultCustomSelection',
        title: 'Custom selection',
        intro:
          'Select the <strong>templates to apply</strong> when using the custom strategy.<br>This gives full control over the default behavior.',
        position: 'top',
      },
      {
        element: '#affectationActions',
        title: 'Apply changes',
        intro:
          'Apply the <strong>current configuration</strong>.<br>You can update all companies or only the new ones.',
        position: 'top',
      },
    ],
  },
  manageAffectationRule: {
    steps: [
      {
        title: 'Welcome to rule management',
        intro:
          'This form is used to <strong>manage template affectation rules</strong>.<br>Rules define which templates are applied to specific companies.',
        position: 'top',
      },
      {
        element: '#ruleCompaniesSection',
        title: 'Companies',
        intro:
          'Select <strong>company profiles or specific companies</strong>.<br>This defines where the rule will be applied.',
        position: 'top',
      },
      {
        element: '#ruleTemplatesSection',
        title: 'Templates',
        intro: 'Select <strong>template groups or individual templates</strong>.<br>This defines what will be applied.',
        position: 'top',
      },
      {
        element: '#ruleActions',
        title: 'Actions',
        intro: 'Use this section to <strong>save the rule</strong> or close the form.',
        position: 'top',
      },
    ],
  },
  addCrossFormula: {
    steps: [
      {
        title: 'Welcome to add cross formula',
        intro:
          'A cross formula is used to <strong>create a new calculated metric</strong> based on existing metrics.<br>This form defines how the calculation will be built.',
        position: 'top',
      },
      {
        element: '#crossFormulaIdentifier',
        title: 'Identifier',
        intro:
          'Provide a <strong>unique identifier</strong> for the new formula.<br>This will be used to reference it.',
        position: 'top',
      },
      {
        element: '#crossFormulaOperation',
        title: 'Operation',
        intro: 'Select the <strong>calculation type</strong>.<br>This defines how values will be aggregated.',
        position: 'top',
      },
      {
        element: '#crossFormulaMetric',
        title: 'Metric selection',
        intro:
          'Choose the <strong>template and metric</strong> used for the calculation.<br>This defines the source of the data.',
        position: 'top',
      },
      {
        element: '#crossFormulaPeriod',
        title: 'Period configuration',
        intro:
          'Define the <strong>calculation range</strong>.<br>The formula can include values before and after the current period.',
        position: 'top',
      },
      {
        element: '#manageCrossFormulaActions',
        title: 'Actions',
        intro: 'Use this section to <strong>save the new formula</strong> or cancel.',
        position: 'top',
      },
    ],
  },
  editCrossFormula: {
    steps: [
      {
        title: 'Welcome to edit cross formula',
        intro:
          'This form allows you to <strong>update an existing cross formula</strong>.<br>You can adjust how the calculation behaves.',
        position: 'top',
      },
      {
        element: '#crossFormulaIdentifier',
        title: 'Identifier',
        intro: 'The <strong>identifier can be updated</strong> if needed.<br>It uniquely represents the formula.',
        position: 'top',
      },
      {
        element: '#crossFormulaOperation',
        title: 'Operation',
        intro: 'The <strong>calculation method can be modified</strong>.<br>This impacts how values are computed.',
        position: 'top',
      },
      {
        element: '#crossFormulaMetric',
        title: 'Metric selection',
        intro:
          'The <strong>template and metric can be changed</strong>.<br>This updates the data source used in the formula.',
        position: 'top',
      },
      {
        element: '#crossFormulaPeriod',
        title: 'Period configuration',
        intro:
          'The <strong>period range can be adjusted</strong>.<br>This controls which values are included in the calculation.',
        position: 'top',
      },
      {
        element: '#manageCrossFormulaActions',
        title: 'Actions',
        intro: 'Use this section to <strong>save your updates</strong> or cancel.',
        position: 'top',
      },
    ],
  },
  metricsMonitoring: {
    steps: [
      {
        title: 'Welcome to query management',
        intro:
          'This section is used to <strong>build and analyze metric queries</strong>.<br>You can define parameters and view aggregated results.',
        position: 'top',
      },

      {
        element: '#queryParametersSection',
        title: 'Query parameters',
        intro:
          'This section allows you to <strong>manage the query configuration</strong>.<br>All selections define how results are calculated.',
        position: 'top',
      },

      {
        element: '#queryGroupBy',
        title: 'Group by',
        intro: 'Define how data should be <strong>grouped</strong>.<br>This impacts how results are structured.',
        position: 'top',
      },

      {
        element: '#queryAggregation',
        title: 'Aggregation',
        intro: 'Choose how values are <strong>aggregated</strong>.<br>This defines how results are calculated.',
        position: 'top',
      },

      {
        element: '#queryPeriods',
        title: 'Periods',
        intro:
          'Manage the <strong>selected periods</strong>.<br>You can update them to control the time scope of the query.',
        position: 'top',
      },

      {
        element: '#queryMetrics',
        title: 'Metrics',
        intro: 'Select the <strong>metrics to analyze</strong>.<br>These define the data displayed in results.',
        position: 'top',
      },

      {
        element: '#queryCompanies',
        title: 'Companies',
        intro:
          'Define the <strong>companies included or excluded</strong>.<br>This controls the scope of the analysis.',
        position: 'top',
      },

      {
        element: '#queryActions',
        title: 'Apply',
        intro: 'Run the query to <strong>generate results</strong> based on your configuration.',
        position: 'top',
      },

      {
        element: '#resultToolbar',
        title: 'Result actions',
        intro: 'Use this section to <strong>export results</strong> or return to query parameters.',
        position: 'bottom',
      },

      {
        element: '#queryResultTable',
        title: 'Results',
        intro:
          'This table displays the <strong>computed results</strong>.<br>Values are structured based on your configuration.',
        position: 'top',
      },
    ],
  },
  manageAssociatedPeriod: {
    steps: [
      {
        title: 'Welcome to period identifier management',
        intro:
          'This section is used to <strong>manage period identifiers</strong>.<br>They define how data is structured across periods and scenarios.',
        position: 'top',
      },
      {
        element: '#identifierAutoComplete',
        title: 'Identifier',
        intro:
          'Provide or manage the <strong>period identifier</strong>.<br>It uniquely represents the reporting period.',
        position: 'top',
      },
      {
        element: '#datePeriodSelector',
        title: 'Date or period',
        intro:
          'Choose how the identifier is <strong>structured</strong>.<br>You can use a specific date or a defined period.',
        position: 'top',
      },
      {
        element: '#periodTypeSelector',
        title: 'Period structure',
        intro: 'Define the <strong>type of period</strong>.<br>This controls how the identifier is built.',
        position: 'top',
      },
      {
        element: '#scenarioSelector',
        title: 'Scenarios',
        intro: 'Manage the <strong>associated scenarios</strong>.<br>This links the identifier to its context.',
        position: 'top',
      },
      {
        element: '#associatedPeriodActions',
        title: 'Actions',
        intro: 'Use this section to <strong>save your configuration</strong> or cancel.',
        position: 'top',
      },
    ],
  },
  manageMetricSelection: {
    steps: [
      {
        title: 'Welcome to metric selection',
        intro:
          'This section is used to <strong>manage metric selection</strong>.<br>Metrics are organized by template for easier navigation.',
        position: 'top',
      },
      {
        element: '#metricTreeContainer',
        title: 'Metrics structure',
        intro: 'Metrics are grouped by <strong>template</strong>.<br>You can expand each template to view its metrics.',
        position: 'top',
      },
      {
        element: '#metricSelectionActions',
        title: 'Actions',
        intro: 'Use this section to <strong>save your selection</strong> or cancel.',
        position: 'top',
      },
    ],
  },
  manageCompanySelection: {
    steps: [
      {
        title: 'Welcome to company selection',
        intro:
          'This section is used to <strong>manage company selection</strong>.<br>You can filter, explore and select companies.',
        position: 'top',
      },
      {
        element: '#companyFilterButton',
        title: 'Filter',
        intro:
          'Refine the companies list by <strong>office, fund, sector or region</strong>.<br>Use Filter to apply or Reset to clear.',
        position: 'bottom',
      },
      {
        element: '#companySelectionTable',
        title: 'Companies list',
        intro: 'This table shows the <strong>available companies</strong>.<br>You can select one or multiple entries.',
        position: 'top',
      },
      {
        element: '#companySelectionActions',
        title: 'Actions',
        intro: 'Use this section to <strong>confirm your selection</strong> or cancel.',
        position: 'top',
      },
    ],
  },
  addnewReview: {
    steps: [],
  },
  addSection: {
    steps: [
      {
        title: 'Welcome to add section',
        intro: '<strong>Here you identify the section name</strong><br>Enter the name and save.',
        position: 'top',
      },
      {
        element: '#nameSection',
        title: 'Name',
        intro: '<strong>Enter the section name here</strong><br>This field is required.',
        position: 'top',
      },
      {
        element: '#formActions',
        title: 'Actions',
        intro: '<strong>Save your section</strong><br>Click save to confirm.',
        position: 'top',
      },
    ],
  },

  editSection: {
    steps: [
      {
        title: 'Welcome to edit section',
        intro: '<strong>Here you can edit the section name</strong><br>Update and save your changes.',
        position: 'top',
      },
      {
        element: '#nameSection',
        title: 'Name',
        intro: '<strong>Edit the section name here</strong><br>Modify if needed.',
        position: 'top',
      },
      {
        element: '#formActions',
        title: 'Actions',
        intro: '<strong>Save your changes</strong><br>Click save to confirm.',
        position: 'top',
      },
    ],
  },

  addSubsection: {
    steps: [
      {
        title: 'Welcome to add subsection',
        intro: '<strong>Here you can add the subsection name</strong><br>Enter the name and save.',
        position: 'top',
      },
      {
        element: '#nameSection',
        title: 'Name',
        intro: '<strong>Enter the subsection name here</strong><br>This field is required.',
        position: 'top',
      },
      {
        element: '#formActions',
        title: 'Actions',
        intro: '<strong>Save your subsection</strong><br>Click save to confirm.',
        position: 'top',
      },
    ],
  },
  addTask: {
    steps: [
      {
        title: 'Welcome to Task Wizard',
        intro:
          'Welcome to <strong>Task Wizard</strong><br>' +
          'Manage a <strong>deliverable task</strong> step by step<br>' +
          'Define details, templates, periods, target companies and validations',
        position: 'top',
      },
      {
        element: '#taskWizardStepper',
        title: 'Steps Navigation',
        intro:
          'Track your progress through the <strong>task steps</strong><br>' +
          'Move across the workflow in a clear and structured way',
        position: 'bottom',
      },
      {
        element: '#taskDescriptionSection',
        title: 'Task Description',
        intro:
          'Define the <strong>main task information</strong><br>' +
          'Set the task name and choose how templates will be selected',
        position: 'top',
      },
      {
        element: '#taskNameGroup',
        title: 'Task Name',
        intro:
          'Enter a <strong>clear and meaningful name</strong><br>' +
          'This name helps identify the task in workflows and reporting',
        position: 'bottom',
      },
      {
        element: '#taskTemplateSelectionSection',
        title: 'Template Selection',
        intro:
          'Manage the <strong>deliverable templates</strong><br>' +
          'Use drag and drop to move templates from the available list to the selected list',
        position: 'top',
      },
      {
        element: '#templateSelectionModeGroup',
        title: 'Template Selection Mode',
        intro:
          'Choose how templates are assigned to the task:<br>' +
          '• <strong>Manual</strong> → Select templates yourself<br>' +
          '• <strong>Automatic</strong> → Use predefined configuration rules',
        position: 'top',
      },
      {
        element: '#taskPeriodSelectionSection',
        title: 'Period Selection',
        intro:
          'Manage the <strong>period identifiers</strong><br>' +
          'These periods define when the deliverable task applies',
        position: 'top',
      },
      {
        element: '#templateCategoryGroup',
        title: 'Template Categories',
        intro:
          'When using automatic selection,<br>' +
          'define the <strong>categories</strong> to determine which templates will be applied<br>' +
          'This ensures consistency and automation in task configuration',
        position: 'top',
      },
      {
        element: '#periodIdentifierHelperAction',
        title: 'Helper',
        intro:
          'Use this helper to <strong>add a new period identifier</strong><br>' +
          'when the required one is not already available',
        position: 'top',
      },
      {
        element: '#taskCompanySelectionSection',
        title: 'Company Selection',
        intro:
          'Manage the <strong>target companies and internal users</strong><br>' +
          'Select who is included, excluded or involved in the task',
        position: 'top',
      },
      {
        element: '#addCompanyProfileButton',
        title: 'Add Company Profile',
        intro:
          'Use this action to <strong>add a company profile</strong><br>' + 'and include it directly in the task setup',
        position: 'top',
      },
      {
        element: '#taskPreSendingSection',
        title: 'Pre-Sending Validation',
        intro:
          'Manage the <strong>validators before sending</strong><br>' +
          'These users approve the task before dispatching',
        position: 'top',
      },
      {
        element: '#taskValidationSection',
        title: 'Final Validation',
        intro: 'Manage the <strong>deliverable validators</strong><br>' + 'Define who is responsible after sending',
        position: 'top',
      },
      {
        element: '#taskWizardActions',
        title: 'Navigation Actions',
        intro:
          'Use <strong>Previous</strong> and <strong>Next</strong> to move between steps<br>' +
          'Click <strong>Save</strong> to confirm the task once everything is complete',
        position: 'top',
      },
    ],
  },
};
