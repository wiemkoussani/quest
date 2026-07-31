import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ShareholdingGovernanceOverviewComponent } from './components/shareholding-governance-overview/shareholding-governance-overview.component';
import { AddAffiliateComponent } from './components/add-affiliate/add-affiliate.component';
import { AddGovernanceComponent } from './components/add-governance/add-governance.component';
import { GovernanceCommitteeComponent } from './components/governance-committee/governance-committee.component';
import { FieldsetModule } from 'primeng/fieldset';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { TabViewModule } from 'primeng/tabview';
import { PanelModule } from 'primeng/panel';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  TranslatePipeModule,
  UploadFileModule,
  QuestTableModule,
} from 'utils-lib';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CheckboxModule } from 'primeng/checkbox';
import { CalendarModule } from 'primeng/calendar';
import { DialogModule } from 'primeng/dialog';
import { AccordionModule } from 'primeng/accordion';
import { DocumentHistoryComponent } from './components/document-history/document-history.component';
import { AddDocumentHistoryComponent } from './components/add-document-history/add-document-history.component';
import { ToastModule } from 'primeng/toast';
import { ToolbarModule } from 'primeng/toolbar';
import { LimitToPipeModule } from 'window-lib';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { TranslateModule } from '@ngx-translate/core';
import { ContactService } from '../crm-contact/services/contact.service';
import { TooltipModule } from 'primeng/tooltip';
import { FileUploadModule } from 'primeng/fileupload';
import { SelectButtonModule } from 'primeng/selectbutton';
import { AddHeldHistoryComponent } from './components/add-held-history/add-held-history.component';
import { HeldHistoriesComponent } from './components/held-histories/held-histories.component';
import { RadioButtonModule } from 'primeng/radiobutton';
import { PipelineModule } from '../pipeline/pipeline.module';
import { CustomFormModule } from 'form-builder-lib';
import { RippleModule } from 'primeng/ripple';
import { CustomFormVisibilityService } from '../custom-form/services/custom-form-visiblity.service';
import { CommiteeMemberListComponent } from './components/commitee-member-list/commitee-member-list.component';
import { UtilsModule } from '../utils/utils.module';

@NgModule({
  imports: [
    RadioButtonModule,
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    TableModule,
    ButtonModule,
    ToastModule,
    FieldsetModule,
    TabViewModule,
    PanelModule,
    SearchDirectiveModule,
    AutoCompleteModule,
    NumberFormatDirectiveModule,
    CalendarModule,
    CheckboxModule,
    DialogModule,
    AccordionModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    FroalaDirectiveModule,
    UploadFileModule,
    ToolbarModule,
    CalendarModule,
    TooltipModule,
    DialogModule,
    FileUploadModule,
    LimitToPipeModule,
    FroalaViewModule,
    SelectButtonModule,
    TranslateModule,
    FeatureToggleDirectiveModule,
    MultipleValuesGridColumnDirectiveModule,
    NumberFormatDirectiveModule,
    NumberFormatPipeModule,
    PipelineModule,
    GlobalSearchModule,
    CustomFormModule,
    RippleModule,
    GlobalSearchModule,
    TranslatePipeModule,
    QuestTableModule,
    UtilsModule,
  ],
  declarations: [
    ShareholdingGovernanceOverviewComponent,
    AddAffiliateComponent,
    AddGovernanceComponent,
    GovernanceCommitteeComponent,
    DocumentHistoryComponent,
    AddDocumentHistoryComponent,
    AddHeldHistoryComponent,
    HeldHistoriesComponent,
    CommiteeMemberListComponent,
  ],
  // entryComponents: [
  //   ShareholdingGovernanceOverviewComponent,
  //   AddAffiliateComponent,
  //   AddGovernanceComponent,
  //   GovernanceCommitteeComponent,
  //   DocumentHistoryComponent,
  //   AddDocumentHistoryComponent,
  //   AddHeldHistoryComponent,
  //   HeldHistoriesComponent,
  // ],
  providers: [ContactService, CustomFormVisibilityService],
})
export class ShareholdersAndGovernanceModule {}
