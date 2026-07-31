import { CUSTOM_ELEMENTS_SCHEMA, NgModule } from '@angular/core';
import { CommonModule, TitleCasePipe } from '@angular/common';
import { TemplatesComponent } from './components/templates/templates.component';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { AlterTemplateComponent } from './components/templates/alter-template/alter-template.component';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  CountriesTreeDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  QuestTableModule,
  SearchDirectiveModule,
  SectorsTreeDirectiveModule,
  TranslatePipeModule,
  UploadFileModule,
} from 'utils-lib';

import { MenubarModule } from 'primeng/menubar';
import { InputSwitchModule } from 'primeng/inputswitch';
import { TemplateBuilderComponent } from './components/templates/template-builder/template-builder.component';
import { FieldsetTemplateElementComponent } from './components/templates/template-builder/elements/containers/fieldset-template-element/fieldset-template-element.component';
import { FieldsetEditWindowComponent } from './components/templates/template-builder/elements/containers/fieldset-template-element/fieldset-edit-window/fieldset-edit-window.component';
import { EditWrapperComponent } from './components/templates/template-builder/edit-wrapper/edit-wrapper.component';
import { AddMetricComponent } from './components/catalog/add-metric/add-metric.component';
import { CatalogListComponent } from './components/catalog/catalog-list/catalog-list.component';
import { AddSectionNameComponent } from './components/catalog/add-section-name/add-section-name.component';
import { DeliverableTasksListComponent } from './components/deliverable-tasks-list/deliverable-tasks-list.component';
import { MetricTagComponent } from './components/templates/template-builder/elements/leafs/metric-tag/metric-tag.component';
import { TextComponent } from './components/templates/template-builder/elements/leafs/text/text.component';
import { YesNoComponent } from './components/templates/template-builder/elements/leafs/yes-no/yes-no.component';
import { TextEditWindowComponent } from './components/templates/template-builder/elements/leafs/text/text-edit-window/text-edit-window.component';
import { YesNoEditWindowComponent } from './components/templates/template-builder/elements/leafs/yes-no/yes-no-edit-window/yes-no-edit-window.component';
import { TemplateRendererComponent } from './components/templates/template-renderer/template-renderer.component';
import { SelectionComponent } from './components/templates/template-builder/elements/leafs/selection/selection.component';
import { SelectionEditWindowComponent } from './components/templates/template-builder/elements/leafs/selection/selection-edit-window/selection-edit-window.component';
import { DecimalComponent } from './components/templates/template-builder/elements/leafs/decimal/decimal.component';
import { DecimalEditWindowComponent } from './components/templates/template-builder/elements/leafs/decimal/decimal-edit-window/decimal-edit-window.component';
import { AddFromCalculatedMetricComponent } from './components/templates/template-builder/add-from-calculated-metric/add-from-calculated-metric.component';
import { ScenarioPeriodModule } from './components/scenario-period/scenario-period.component';
import { SubmitTemplateDataComponent } from './components/templates/submit-template-data/submit-template-data.component';
import { MetricTemplateInstanceListComponent } from './components/metric-template-instance-list/metric-template-instance-list.component';
import { AddMetricTemplateInstanceComponent } from './components/add-metric-template-instance/add-metric-template-instance.component';
import { SelectButtonModule } from 'primeng/selectbutton';
import { UiMultiInputModule } from '../utils/components/ui-multi-input/ui-multi-input.component';
import { DateComponent } from './components/templates/template-builder/elements/leafs/date/date.component';
import { DateEditWindowComponent } from './components/templates/template-builder/elements/leafs/date/date-edit-window/date-edit-window.component';
import { TemplateMatchingListComponent } from './components/template-matcher/template-matching-list/template-matching-list.component';
import { TemplateMatcherComponent } from './components/template-matcher/template-matcher/template-matcher.component';
import { DeliverableComparatorComponent } from './components/comparator/deliverable-comparator.component';
import { ComparatorDirective } from './components/comparator/comparator.directive';
import { HighchartsChartModule } from 'highcharts-angular';
import { CompanyMetricsComponent } from './components/company-metrics/company-metrics.component';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { MetricPeriodAddComponent } from './components/metric-period-add/metric-period-add.component';
import { ToolbarModule } from 'primeng/toolbar';
import { MetricConfigAddComponent } from './components/metric-config-add/metric-config-add.component';
import { MetricGlobalConfigComponent } from './components/metric-global-config/metric-global-config.component';
import { MetricRulesComponent } from './components/metric-rules/metric-rules.component';
import { MetricRulesListComponent } from './components/metric-rules-list/metric-rules-list.component';
import { MultiSelectModule } from 'primeng/multiselect';
import { MatGridListModule } from '@angular/material/grid-list';
import { DragDropModule } from '@angular/cdk/drag-drop';
import { SplitButtonModule } from 'primeng/splitbutton';
import { CrossFormulaComponent } from './components/templates/template-builder/add-cross-formula/cross-formula.component';
import { CrossFormulaListComponent } from './components/templates/cross-formula-list/cross-formula-list.component';
import { PeriodIdentifierInputModule } from './components/period-identifier-input/period-identifier-input.component';
import { InvestorPortalConfigComponent } from './components/investor-portal-config/investor-portal-config.component';
import { SaveDialogComponent } from './components/comparator/components/save-dialog/save-dialog.component';
import { ConfigurationsListComponent } from './components/comparator/components/configurations-list/configurations-list.component';
import { MetricMapReadAtPipe } from './pipes/metric-map-read-at.pipe';
import { MetricReviewsListComponent } from './components/metric-reviews-list/metric-reviews-list.component';
import { ExcelLikeTableComponent } from './components/excel-like-table/excel-like-table.component';
import { ReviewDetailsComponent } from './components/review-details/review-details.component';
import { LimitToPipeModule } from 'window-lib';
import { CustomTreeDirectiveModule } from '../utils/directives/custom-tree.directive';
import { MetricsTreeDirectiveModule } from '../utils/directives/metrics-tree.directive';
import { AddTemplateGroupComponent } from './components/add-template-group/add-template-group.component';
import { InputTextModule } from 'primeng/inputtext';
import { DropdownModule } from 'primeng/dropdown';
import { FieldsetModule } from 'primeng/fieldset';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { PanelModule } from 'primeng/panel';
import { TreeModule } from 'primeng/tree';
import { DialogModule } from 'primeng/dialog';
import { CarouselModule } from 'primeng/carousel';
import { TreeTableModule } from 'primeng/treetable';
import { CheckboxModule } from 'primeng/checkbox';
import { PaginatorModule } from 'primeng/paginator';
import { RadioButtonModule } from 'primeng/radiobutton';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { CalendarModule } from 'primeng/calendar';
import { ProgressBarModule } from 'primeng/progressbar';
import { TooltipModule } from 'primeng/tooltip';
import { AccordionModule } from 'primeng/accordion';
import { ToggleButtonModule } from 'primeng/togglebutton';
import { TabViewModule } from 'primeng/tabview';
import { DomHandler } from 'primeng/dom';
import { TaskWizardComponent } from './components/task-wizard/task-wizard.component';
import { TaskMainInformationComponent } from './components/task-main-information/task-main-information.component';
import { TaskTemplateSelectionComponent } from './components/task-template-selection/task-template-selection.component';
import { TaskPeriodSelectionComponent } from './components/task-period-selection/task-period-selection.component';
import { TaskCompanySelectionComponent } from './components/task-company-selection/task-company-selection.component';
import { TaskPreSendingParamsComponent } from './components/task-pre-sending-params/task-pre-sending-params.component';
import { TaskValidationParamsComponent } from './components/task-validation-params/task-validation-params.component';
import { TaskWizardStepperComponent } from './components/task-wizard-stepper/task-wizard-stepper.component';
import { CompanyMetricResponsibleComponent } from './components/company-metric-responsible/company-metric-responsible.component';
import { DragDropSelectionModule } from '../utils/components/drag-drop-selection/drag-drop-selection.component';
import { CompanyTaskListComponent } from './components/company-task-list/company-task-list.component';
import { ArrayToStringPipeModule } from '../utils/pipes/array-to-string.pipe';
import { StepsModule } from 'primeng/steps';
import { ToastModule } from 'primeng/toast';
import { TranslateModule } from '@ngx-translate/core';
import { TemplateGroupsComponent } from './components/template-groups/template-groups.component';
import { TemplateAffectationRulesComponent } from './components/template-affectation-rules/template-affectation-rules.component';
import { TemplateAffRuleDetailsComponent } from './components/template-aff-rule-details/template-aff-rule-details.component';
import { TemplateAffectationComponent } from './components/template-affectation/template-affectation.component';
import { DefaultTemplateAffectationComponent } from './default-template-affectation/default-template-affectation.component';
import { TemplateGroupDetailsComponent } from './template-group-details/template-group-details.component';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { SpeedDialModule } from 'primeng/speeddial';
import { SidebarModule } from 'primeng/sidebar';
import { defineElement } from '@lordicon/element';
import lottie from 'lottie-web';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { CardModule } from 'primeng/card';
import { TreeSelectModule } from 'primeng/treeselect';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { ChartModule } from 'primeng/chart';
import { TextInputAutocompleteModule } from 'form-builder-lib';
import { UtilsModule } from '../utils/utils.module';

@NgModule({
  imports: [
    HighchartsChartModule,
    SectorsTreeDirectiveModule,
    CountriesTreeDirectiveModule,
    CommonModule,
    ButtonModule,
    TableModule,
    FroalaViewModule,
    FormsModule,
    FroalaDirectiveModule,
    InputTextModule,
    DropdownModule,
    FieldsetModule,
    DragDropModule,
    ReactiveFormsModule,
    ToastModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    PanelModule,
    TreeModule,
    DialogModule,
    CarouselModule,
    TreeTableModule,
    CheckboxModule,
    InputValidationDirectiveModule,
    PaginatorModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    RadioButtonModule,
    OverlayPanelModule,
    NumberFormatDirectiveModule,
    TextInputAutocompleteModule,
    CalendarModule,
    NumberFormatDirectiveModule,
    InputSwitchModule,
    SelectButtonModule,
    UiMultiInputModule,
    MultipleValuesGridColumnDirectiveModule,
    ProgressBarModule,
    TooltipModule,
    ImportFileDirectiveModule,
    ToolbarModule,
    NumberFormatPipeModule,
    MenubarModule,
    MultiSelectModule,
    MatGridListModule,
    ScenarioPeriodModule,
    DragDropModule,
    UploadFileModule,
    SplitButtonModule,
    QuestTableModule,
    ToggleButtonModule,
    TabViewModule,
    PeriodIdentifierInputModule,
    AccordionModule,
    LimitToPipeModule,
    CustomTreeDirectiveModule,
    MetricsTreeDirectiveModule,
    StepsModule,
    DragDropSelectionModule,
    ArrayToStringPipeModule,
    TranslateModule,
    SavedSearchModule,
    SpeedDialModule,
    SidebarModule,
    CardModule,
    TreeSelectModule,
    TranslatePipeModule,
    ProgressSpinnerModule,
    GlobalDeleteDirectiveModule,
    ChartModule,
    GlobalDeleteDirectiveModule,
    SidebarModule,
    GlobalSearchModule,
    UtilsModule,
  ],
  declarations: [
    TemplatesComponent,
    AlterTemplateComponent,
    TemplateBuilderComponent,
    FieldsetTemplateElementComponent,
    FieldsetEditWindowComponent,
    AddMetricComponent,
    CatalogListComponent,
    AddSectionNameComponent,
    DeliverableTasksListComponent,
    EditWrapperComponent,
    MetricTagComponent,
    TextComponent,
    YesNoComponent,
    TextEditWindowComponent,
    YesNoEditWindowComponent,
    TemplateRendererComponent,
    SelectionComponent,
    SelectionEditWindowComponent,
    DecimalComponent,
    DecimalEditWindowComponent,
    AddFromCalculatedMetricComponent,
    SubmitTemplateDataComponent,
    MetricTemplateInstanceListComponent,
    AddMetricTemplateInstanceComponent,
    DateComponent,
    DateEditWindowComponent,
    TemplateMatchingListComponent,
    TemplateMatcherComponent,
    DeliverableComparatorComponent,
    ComparatorDirective,
    CompanyMetricsComponent,
    MetricPeriodAddComponent,
    MetricConfigAddComponent,
    MetricGlobalConfigComponent,
    MetricRulesComponent,
    MetricRulesListComponent,
    CrossFormulaComponent,
    CrossFormulaListComponent,
    InvestorPortalConfigComponent,
    SaveDialogComponent,
    ConfigurationsListComponent,
    MetricMapReadAtPipe,
    MetricReviewsListComponent,
    ExcelLikeTableComponent,
    ReviewDetailsComponent,
    AddTemplateGroupComponent,
    TaskWizardComponent,
    TaskMainInformationComponent,
    TaskTemplateSelectionComponent,
    TaskPeriodSelectionComponent,
    TaskCompanySelectionComponent,
    TaskPreSendingParamsComponent,
    TaskValidationParamsComponent,
    TaskWizardStepperComponent,
    CompanyMetricResponsibleComponent,
    CompanyTaskListComponent,
    TemplateGroupsComponent,
    TemplateAffectationRulesComponent,
    TemplateAffRuleDetailsComponent,
    TemplateAffectationComponent,
    DefaultTemplateAffectationComponent,
    TemplateGroupDetailsComponent,
  ],
  providers: [TitleCasePipe, MetricMapReadAtPipe, DomHandler],
  exports: [MetricMapReadAtPipe, CompanyMetricsComponent],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class DeliverablesModule {
  constructor() {
    defineElement(lottie.loadAnimation);
  }
}
