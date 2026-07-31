import { NgModule } from '@angular/core';
import { CommonModule, TitleCasePipe } from '@angular/common';
import { MainTableComponent } from './components/main-table/main-table.component';
import { ButtonModule } from 'primeng/button';
import { CompaniesSelectionComponent } from './components/companies-selection/companies-selection.component';
import { MetricSelectionComponent } from './components/metric-period-selection/metric-selection.component';
import { ToastModule } from 'primeng/toast';
import { ScenarioPeriodModule } from '../deliverables/components/scenario-period/scenario-period.component';
import { FormsModule, NgForm, ReactiveFormsModule } from '@angular/forms';
import { FirstLetterUppercasePipeModule } from '../utils/pipes/first-letter-upper-case.pipe';
import { TableModule } from 'primeng/table';
import { DisplayMetricValuePipe } from './pipes/display-metric-value.pipe';
import { CriteriaLabelPipe } from './pipes/criteria-label.pipe';
import { OperationLabelPipe } from './pipes/operation-label.pipe';
import { PeriodSelectionComponent } from './components/period-selection/period-selection.component';
import { SectorTreeModule } from '../utils/components/sectors-tree/sectors-tree.component';
import { CountryTreeModule } from '../utils/components/country-tree/country-tree.component';
import { TranslateModule } from '@ngx-translate/core';
import { ToolbarModule } from 'primeng/toolbar';
import { FieldsetModule } from 'primeng/fieldset';
import { TreeModule } from 'primeng/tree';
import { TooltipModule } from 'primeng/tooltip';
import { CheckboxModule } from 'primeng/checkbox';
import { RadioButtonModule } from 'primeng/radiobutton';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { SharedModule } from 'primeng/api';
import {
  QuestTableModule,
  FeatureToggleDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  TextLimitPipeModule,
} from 'utils-lib';
@NgModule({
  imports: [
    CommonModule,
    ButtonModule,
    ToolbarModule,
    ToastModule,
    FieldsetModule,
    TreeModule,
    TooltipModule,
    ScenarioPeriodModule,
    QuestTableModule,
    FirstLetterUppercasePipeModule,
    TextLimitPipeModule,
    TableModule,
    CheckboxModule,
    FormsModule,
    RadioButtonModule,
    NumberFormatPipeModule,
    SectorTreeModule,
    AutoCompleteModule,
    CountryTreeModule,
    TranslateModule,
    FeatureToggleDirectiveModule,
    ReactiveFormsModule,
    SearchDirectiveModule,
    SharedModule,
  ],
  providers: [TitleCasePipe, NgForm],
  declarations: [
    MainTableComponent,
    CompaniesSelectionComponent,
    MetricSelectionComponent,
    DisplayMetricValuePipe,
    CriteriaLabelPipe,
    OperationLabelPipe,
    PeriodSelectionComponent,
  ],
})
export class MetricsMonitoringModule {}
