import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { ToastModule } from 'primeng/toast';
import {
  SearchDirectiveModule,
  NumberFormatDirectiveModule,
  FroalaDirectiveModule,
  NumberFormatPipeModule,
  QuestTableModule,
} from 'utils-lib';
import { TableModule } from 'primeng/table';
import { LoansListComponent } from './components/loans-list/loans-list.component';
import { LoansDialogComponent } from './components/loans-dialog/loans-dialog.component';
import { LoanSimulationComponent } from './components/loan-simulation/loan-simulation.component';
import { FieldsetModule } from 'primeng/fieldset';
import { LoanPortionSelectComponent } from './components/loan-portion-select/loan-portion-select.component';
import { CheckboxModule } from 'primeng/checkbox';
import { ValuationComponent } from './components/valuation/valuation.component';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { LoansConfigurationComponent } from './components/loans-configuration/loans-configuration.component';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { RadioButtonModule } from 'primeng/radiobutton';
import { TooltipModule } from 'primeng/tooltip';
import { DomHandler } from 'primeng/dom';
import { TranslateModule } from '@ngx-translate/core';
import { SpeedDialModule } from 'primeng/speeddial';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { RippleModule } from 'primeng/ripple';
import { ToolbarModule } from 'primeng/toolbar';
import { TabViewModule } from 'primeng/tabview';
import { InvestorsLoansConfigurationComponent } from './components/loans-configuration/investors-loans-configuration/investors-loans-configuration.component';
import { PortfolioLoansConfigurationComponent } from './components/loans-configuration/portfolio-loans-configuration/portfolio-loans-configuration.component';
import { SelectButtonModule } from 'primeng/selectbutton';
import { CustomFormModule } from 'form-builder-lib';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    DialogModule,
    AutoCompleteModule,
    calendarModule,
    ToastModule,
    SearchDirectiveModule,
    TableModule,
    QuestTableModule,
    NumberFormatDirectiveModule,
    FroalaDirectiveModule,
    FieldsetModule,
    NumberFormatPipeModule,
    RadioButtonModule,
    CheckboxModule,
    TooltipModule,
    TranslateModule,
    ImportFileDirectiveModule,
    GlobalDeleteDirectiveModule,
    SpeedDialModule,
    OverlayPanelModule,
    RippleModule,
    ToolbarModule,
    TabViewModule,
    SelectButtonModule,
    CustomFormModule,
  ],
  providers: [DomHandler],
  declarations: [
    LoansListComponent,
    LoansDialogComponent,
    LoanSimulationComponent,
    LoanPortionSelectComponent,
    ValuationComponent,
    LoansConfigurationComponent,
    InvestorsLoansConfigurationComponent,
    PortfolioLoansConfigurationComponent,
  ],
  // entryComponents: [
  //   LoansListComponent,
  //   LoansDialogComponent,
  //   LoanSimulationComponent,
  //   LoanPortionSelectComponent,
  //   ValuationComponent,
  //   LoansConfigurationComponent,
  //   InvestorsLoansConfigurationComponent,
  //   PortfolioLoansConfigurationComponent,
  // ],
})
export class LoansModule {}
