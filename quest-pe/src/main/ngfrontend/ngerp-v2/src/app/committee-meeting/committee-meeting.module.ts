import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CommitteeListComponent } from './components/committee-list/committee-list.component';
import { CommitteeMembershipComponent } from './components/committee-membership/committee-membership.component';
import { TableModule } from 'primeng/table';
import { CheckboxModule } from 'primeng/checkbox';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ToastModule } from 'primeng/toast';
import { ButtonModule } from 'primeng/button';
import { CommitteeAddComponent } from './components/committee-add/committee-add.component';
import { CommiteeDetailComponent } from './components/profile/commitee-detail/commitee-detail.component';
import {
  CountriesTreeDirectiveModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatDirectiveModule,
  SearchDirectiveModule,
  TextLimitPipeModule,
  UploadFileModule,
  QuestTableModule,
} from 'utils-lib';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { DialogModule } from 'primeng/dialog';
import { FollowUpListComponent } from './components/profile/follow-up-list/follow-up-list.component';
import { AddFollowUpComponent } from './components/profile/add-follow-up/add-follow-up.component';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { OverviewComponent } from './components/profile/overview/overview.component';
import { SignatureListComponent } from './components/profile/signature-list/signature-list.component';
import { SignatureAddComponent } from './components/profile/signature-add/signature-add.component';
import { InputSwitchModule } from 'primeng/inputswitch';
import { PresenceFormListComponent } from './components/profile/presence-form-list/presence-form-list.component';
import { PresenceFormAddComponent } from './components/profile/presence-form-add/presence-form-add.component';
import { FieldsetModule } from 'primeng/fieldset';
import { TranslateModule } from '@ngx-translate/core';
import { CalendarModule } from 'primeng/calendar';
import { MenubarModule } from 'primeng/menubar';
import { ToolbarModule } from 'primeng/toolbar';
import { AddTopicComponent } from './components/profile/add-topic/add-topic.component';
import { AddActionFollowupComponent } from './components/profile/add-action-followup/add-action-followup.component';
import { CommitteeFollowUpTopicComponent } from './components/committee-follow-up-topic/committee-follow-up-topic.component';
import { AddSummarizedTopicComponent } from './components/profile/add-summarized-topic/add-summarized-topic.component';
import { AddConditionFollowupComponent } from './components/profile/add-condition-followup/add-condition-followup.component';
import { PaginatorModule } from 'primeng/paginator';
import { TooltipModule } from 'primeng/tooltip';
import { CrmContactModule } from '../crm-contact/crm-contact.module';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { AccordionModule } from 'primeng/accordion';
import { SidebarModule } from 'primeng/sidebar';
import { SpeedDialModule } from 'primeng/speeddial';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { RippleModule } from 'primeng/ripple';
import { UtilsModule } from '../utils/utils.module';
import { AddCommitteeParticipantComponent } from './components/profile/add-committee-participant/add-committee-participant.component';

@NgModule({
  imports: [
    CommonModule,
    TableModule,
    CheckboxModule,
    FormsModule,
    ReactiveFormsModule,
    ToastModule,
    ButtonModule,
    AutoCompleteModule,
    CalendarModule,
    SearchDirectiveModule,
    UploadFileModule,
    DialogModule,
    CountriesTreeDirectiveModule,
    FroalaDirectiveModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    MultipleValuesGridColumnDirectiveModule,
    MenubarModule,
    TextLimitPipeModule,
    InputSwitchModule,
    FieldsetModule,
    ToolbarModule,
    TranslateModule,
    FeatureToggleDirectiveModule,
    NumberFormatDirectiveModule,
    QuestTableModule,
    PaginatorModule,
    TooltipModule,
    CrmContactModule,
    SavedSearchModule,
    AccordionModule,
    SidebarModule,
    SpeedDialModule,
    OverlayPanelModule,
    RippleModule,
    UtilsModule,
    GlobalSearchModule,
  ],

  declarations: [
    CommitteeListComponent,
    CommitteeMembershipComponent,
    CommitteeAddComponent,
    CommiteeDetailComponent,
    FollowUpListComponent,
    AddFollowUpComponent,
    OverviewComponent,
    SignatureAddComponent,
    SignatureListComponent,
    PresenceFormListComponent,
    PresenceFormAddComponent,
    AddTopicComponent,
    AddActionFollowupComponent,
    CommitteeFollowUpTopicComponent,
    AddSummarizedTopicComponent,
    AddConditionFollowupComponent,
    AddCommitteeParticipantComponent,
  ],
  // entryComponents: [
  //   CommitteeListComponent,
  //   CommitteeMembershipComponent,
  //   CommitteeAddComponent,
  //   OverviewComponent,
  //   CommiteeDetailComponent,
  //   SignatureListComponent,
  //   FollowUpListComponent,
  //   AddFollowUpComponent,
  //   SignatureAddComponent,
  //   PresenceFormListComponent,
  //   PresenceFormAddComponent,
  //   AddTopicComponent,
  //   AddActionFollowupComponent,
  //   CommitteeFollowUpTopicComponent,
  //   AddSummarizedTopicComponent,
  // ],
})
export class CommitteeMeetingModule {}
