import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { FinancialsComponent } from './components/financials/financials.component';
import { FinancialService } from './services/financial.service';
import { ToolbarModule } from 'primeng/toolbar';
import { ProgressBarModule } from 'primeng/progressbar';
import { TableModule } from 'primeng/table';
import { AccordionModule } from 'primeng/accordion';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CheckboxModule } from 'primeng/checkbox';
import { FileUploadModule } from 'ng2-file-upload';
import { TooltipModule } from 'primeng/tooltip';
import { BankingFinancialSectorComponent } from './components/financials/banking-financial-sector/banking-financial-sector.component';
import { ToastModule } from 'primeng/toast';
import { ClassicFinancialSectorComponent } from 'src/app/financials/components/financials/classic-financial-sector/classic-financial-sector.component';
import { InsuranceFinancialSectorComponent } from './components/financials/insurance-financial-sector/insurance-financial-sector.component';
import { ReducedClassicFinancialSectorComponent } from './components/financials/reduced-classic-financial-sector/reduced-classic-financial-sector.component';
import { ButtonModule } from 'primeng/button';
import { AddFinancialComponent } from './components/financials/add-financial/add-financial.component';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { InputSwitchModule } from 'primeng/inputswitch';
import { RadioButtonModule } from 'primeng/radiobutton';
import { TranslateModule } from '@ngx-translate/core';
import {
  FroalaDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  TextLimitPipeModule,
  UploadFileModule,
} from 'utils-lib';
import { RippleModule } from 'primeng/ripple';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ToolbarModule,
    ProgressBarModule,
    TableModule,
    AccordionModule,
    AutoCompleteModule,
    CheckboxModule,
    InputSwitchModule,
    RadioButtonModule,
    FileUploadModule,
    TooltipModule,
    NumberFormatPipeModule,
    TextLimitPipeModule,
    ToastModule,
    NumberFormatDirectiveModule,
    FroalaDirectiveModule,
    ButtonModule,
    SearchDirectiveModule,
    UploadFileModule,
    ImportFileDirectiveModule,
    TranslateModule,
    RippleModule,
  ],
  declarations: [
    AddFinancialComponent,
    FinancialsComponent,
    BankingFinancialSectorComponent,
    ClassicFinancialSectorComponent,
    InsuranceFinancialSectorComponent,
    ReducedClassicFinancialSectorComponent,
  ],
  providers: [FinancialService],
  // entryComponents: [
  //   AddFinancialComponent,
  //   BankingFinancialSectorComponent,
  //   ClassicFinancialSectorComponent,
  //   InsuranceFinancialSectorComponent,
  //   ReducedClassicFinancialSectorComponent,
  //   FinancialsComponent,
  // ],
})
export class FinancialsModule {}
