// Deprecated
export class ModulesComponentsMap {
  public static get MODULESCOMPONENTSMAP(): any {
    return {
      DealModule: ['DealsListComponent'],
      CompanyModule: ['CompaniesListComponent', 'CompanyStatusHistoryComponent', 'AddNewCompanyComponent'],
      TaskModule: [
        'TasksListComponent',
        'TaskValidationComponent',
        'TasksHistoryComponent',
        'TaskStatusDetailsComponent',
      ],
      TemplateModule: [
        'AlterTemplateComponent',
        'TemplateRendererComponent',
        'FieldsetTemplateElementComponent',
        'FieldsetEditWindowComponent',
        'SubmitTemplateDataComponent',
        'TemplateBuilderComponent',
        'AddFromCalculatedMetricComponent',
        'EditWrapperComponent',
        'DecimalEditWindowComponent',
        'DecimalComponent',
        'MetricTagComponent',
        'SelectionEditWindowComponent',
        'SelectionComponent',
        'TextEditWindowComponent',
        'TextComponent',
        'YesNoEditWindowComponent',
        'YesNoComponent',
        'UiMultiInputComponent',
      ],
    };
  }
}
