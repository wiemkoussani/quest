import { NgModule } from '@angular/core';
import { DealsListComponent } from './components/deals-list/deals-list.component';
import { TableModule } from 'primeng/table';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { TooltipModule } from 'primeng/tooltip';
import { TextLimitPipeModule } from '../utils/pipes/text-limit.pipe';
import { DealStatusHistoryComponent } from './components/deal-status-history/deal-status-history.component';
import { PaginatorModule } from 'primeng/paginator';
import { CustomAboutDealComponent } from './components/custom-about-deal/custom-about-deal.component';
import { CompanyAndDealModule } from 'company-deal-lib';
import { TranslateModule } from '@ngx-translate/core';
import { SharedModule } from 'primeng/api';
import { AutoCompleteModule } from 'primeng/autocomplete';
import {
  FeatureToggleDirectiveModule,
  GlobalSearchModule,
  TranslatePipeModule,
  SearchDirectiveModule,
} from 'utils-lib';

@NgModule({
  imports: [
    TableModule,
    CommonModule,
    ButtonModule,
    CommonModule,
    TooltipModule,
    TextLimitPipeModule,
    PaginatorModule,
    CompanyAndDealModule,
    TranslateModule,
    ButtonModule,
    CommonModule,
    SharedModule,
    TranslateModule,
    AutoCompleteModule,
    CommonModule,
    GlobalSearchModule,
    TranslatePipeModule,
    AutoCompleteModule,
    CommonModule,
    FeatureToggleDirectiveModule,
    TranslatePipeModule,
    SearchDirectiveModule,
    AutoCompleteModule,
    AutoCompleteModule,
  ],
  declarations: [DealsListComponent, DealStatusHistoryComponent, CustomAboutDealComponent],
})
export class DealModule {}
