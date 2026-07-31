import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { FundRaisingListComponent } from './components/fund-raising-list/fund-raising-list.component';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ToastModule } from 'primeng/toast';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { ToolbarModule } from 'primeng/toolbar';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  TableFilterDirectiveModule,
  TextLimitPipeModule,
  QuestTableModule,
} from 'utils-lib';
import { FundRaisingDialogComponent } from './components/fund-raising-dialog/fund-raising-dialog.component';
import { FundRaisingProfileComponent } from './components/fund-raising-profile/fund-raising-profile.component';
import { FundRaisingOverviewComponent } from './components/fund-raising-overview/fund-raising-overview.component';
import { TabViewModule } from 'primeng/tabview';
import { FieldsetModule } from 'primeng/fieldset';
import { FundRaisingOpportunityService } from './services/fund-raising-opportunity.service';
import { TranslateModule } from '@ngx-translate/core';
import { TooltipModule } from 'primeng/tooltip';
import { CrmContactModule } from '../crm-contact/crm-contact.module';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { SidebarModule } from 'primeng/sidebar';
import { SpeedDialModule } from 'primeng/speeddial';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { RippleModule } from 'primeng/ripple';
import { UtilsModule } from '../utils/utils.module';

@NgModule({
  imports: [
    CommonModule,
    ConfirmDialogModule,
    ToastModule,
    FormsModule,
    DialogModule,
    AutoCompleteModule,
    ButtonModule,
    TableModule,
    ToolbarModule,
    TooltipModule,
    NumberFormatPipeModule,
    TextLimitPipeModule,
    TabViewModule,
    FieldsetModule,
    NumberFormatDirectiveModule,
    FroalaDirectiveModule,
    SearchDirectiveModule,
    MultipleValuesGridColumnDirectiveModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    TableFilterDirectiveModule,
    ReactiveFormsModule,
    QuestTableModule,
    TranslateModule,
    CrmContactModule,
    SavedSearchModule,
    GlobalSearchModule,
    SidebarModule,
    SpeedDialModule,
    OverlayPanelModule,
    RippleModule,
    UtilsModule,
  ],
  declarations: [
    FundRaisingListComponent,
    FundRaisingDialogComponent,
    FundRaisingProfileComponent,
    FundRaisingOverviewComponent,
  ],
  providers: [FundRaisingOpportunityService],
  // entryComponents: [
  //   FundRaisingListComponent,
  //   FundRaisingDialogComponent,
  //   FundRaisingProfileComponent,
  //   FundRaisingOverviewComponent,
  // ],
})
export class FundRaisingOpportunityModule {}
