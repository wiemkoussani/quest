import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ImportWizardComponent } from './components/import-wizard/import-wizard.component';

import { ImportMatchingComponent } from './components/import-matching/import-matching.component';
import { ImportPreviewComponent } from './components/import-preview/import-preview.component';
import { ImportValidationComponent } from './components/import-validation/import-validation.component';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { InputTextModule } from 'primeng/inputtext';
import { StepsModule } from 'primeng/steps';
import { DropdownModule } from 'primeng/dropdown';
import { ToastModule } from 'primeng/toast';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { RadioButtonModule } from 'primeng/radiobutton';
import { TranslateModule } from '@ngx-translate/core';
import { HighchartsChartModule } from 'highcharts-angular';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  CountriesTreeDirectiveModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatPipeModule,
  SectorsTreeDirectiveModule,
  TextLimitPipeModule,
  QuestTableModule,
} from 'utils-lib';
import { DragDropModule } from '@angular/cdk/drag-drop';
import { PanelModule } from 'primeng/panel';
import { TreeModule } from 'primeng/tree';
import { DialogModule } from 'primeng/dialog';
import { CarouselModule } from 'primeng/carousel';
import { TreeTableModule } from 'primeng/treetable';
import { CheckboxModule } from 'primeng/checkbox';
import { PaginatorModule } from 'primeng/paginator';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { InputSwitchModule } from 'primeng/inputswitch';
import { SelectButtonModule } from 'primeng/selectbutton';
import { UiMultiInputModule } from '../../components/ui-multi-input/ui-multi-input.component';
import { ProgressBarModule } from 'primeng/progressbar';
import { ImportFileDirectiveModule } from '../../directives/import-file.directive';
import { ToolbarModule } from 'primeng/toolbar';
import { MenubarModule } from 'primeng/menubar';
import { MultiSelectModule } from 'primeng/multiselect';
import { SplitButtonModule } from 'primeng/splitbutton';
import { ToggleButtonModule } from 'primeng/togglebutton';
import { TabViewModule } from 'primeng/tabview';
import { AccordionModule } from 'primeng/accordion';
import { CustomTreeDirectiveModule } from '../../directives/custom-tree.directive';
import { MetricsTreeDirectiveModule } from '../../directives/metrics-tree.directive';
import { ImportWizardStepperComponent } from './components/import-wizard-stepper/import-wizard-stepper.component';
import { IgxExcelModule } from 'igniteui-angular-excel';
import { IgxSpreadsheetModule } from 'igniteui-angular-spreadsheet';
import { TooltipModule } from 'primeng/tooltip';
import { ImportSaveComponent } from './components/import-save/import-save.component';
import { ImportTasksComponent } from './components/import-tasks/import-tasks.component';
import { FieldsetModule } from 'primeng/fieldset';

@NgModule({
  declarations: [
    ImportWizardComponent,
    ImportWizardStepperComponent,
    ImportMatchingComponent,
    ImportPreviewComponent,
    ImportValidationComponent,
    ImportSaveComponent,
    ImportTasksComponent,
  ],
  imports: [
    HighchartsChartModule,
    SectorsTreeDirectiveModule,
    CountriesTreeDirectiveModule,
    CommonModule,
    ButtonModule,
    TableModule,
    FormsModule,
    InputTextModule,
    DropdownModule,
    DragDropModule,
    ReactiveFormsModule,
    ToastModule,
    AutoCompleteModule,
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
    InputSwitchModule,
    SelectButtonModule,
    UiMultiInputModule,
    MultipleValuesGridColumnDirectiveModule,
    ProgressBarModule,
    ImportFileDirectiveModule,
    ToolbarModule,
    NumberFormatPipeModule,
    MenubarModule,
    MultiSelectModule,
    DragDropModule,
    SplitButtonModule,
    QuestTableModule,
    ToggleButtonModule,
    TabViewModule,
    AccordionModule,
    CustomTreeDirectiveModule,
    MetricsTreeDirectiveModule,
    StepsModule,
    TranslateModule,
    IgxExcelModule,
    IgxSpreadsheetModule,
    TextLimitPipeModule,
    TooltipModule,
    FieldsetModule,
  ],
})
export class DynamicFileImportModule {}
