import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CoInvestorsComponent } from 'src/app/co-investors/components/co-investors/co-investors.component';
import { CoInvestorService } from './services/co-investor.service';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CheckboxModule } from 'primeng/checkbox';
import { ToastModule } from 'primeng/toast';
import {
  FroalaDirectiveModule,
  SearchDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  InputValidationDirectiveModule,
  GlobalSearchModule,
} from 'utils-lib';
import { ButtonModule } from 'primeng/button';
import { AddCoInvestorComponent } from './components/add-co-investor/add-co-investor.component';
import { TranslateModule } from '@ngx-translate/core';
import { ContactService } from '../crm-contact/services/contact.service';
import { TooltipModule } from 'primeng/tooltip';
import { RippleModule } from 'primeng/ripple';

@NgModule({
  imports: [
    SearchDirectiveModule,
    CommonModule,
    TableModule,
    DialogModule,
    AutoCompleteModule,
    CheckboxModule,
    ToastModule,
    FormsModule,
    FroalaDirectiveModule,
    ButtonModule,
    NumberFormatDirectiveModule,
    NumberFormatPipeModule,
    InputValidationDirectiveModule,
    TranslateModule,
    TooltipModule,
    GlobalSearchModule,
    RippleModule,
  ],
  declarations: [CoInvestorsComponent, AddCoInvestorComponent],
  // entryComponents: [CoInvestorsComponent, AddCoInvestorComponent],
  providers: [CoInvestorService, ContactService],
})
export class CoInvestorModule {}
