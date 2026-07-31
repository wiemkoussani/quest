import { NgModule } from '@angular/core';
import { ActivitiesWindowComponent } from 'src/app/crm-activity/components/activities-window/activities-window.component';
import { AddActivityComponent } from 'src/app/crm-activity/components/add-activity/add-activity.component';
import { ToastModule } from 'primeng/toast';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActivityService } from './services/activity.service';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { FileUploadModule } from 'ng2-file-upload';
import { TooltipModule } from 'primeng/tooltip';
import { PaginatorModule } from 'primeng/paginator';
import { PanelModule } from 'primeng/panel';
import { FieldsetModule } from 'primeng/fieldset';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { ToolbarModule } from 'primeng/toolbar';
import { CheckboxModule } from 'primeng/checkbox';
import { RadioButtonModule } from 'primeng/radiobutton';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { InputTextModule } from 'primeng/inputtext';
import { LimitToPipeModule } from 'window-lib';
import { CardModule } from 'primeng/card';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { TabViewModule } from 'primeng/tabview';
import { DialogModule } from 'primeng/dialog';
import { ChipsModule } from 'primeng/chips';
import { TreeModule } from 'primeng/tree';
import { FundRaisingActivitiesComponent } from './components/fund-raising-activities/fund-raising-activities.component';
import { InvestorActivitiesComponent } from './components/investor-activities/investor-activities.component';
import { SelectButtonModule } from 'primeng/selectbutton';
import { ContactActivitesComponent } from './components/contact-activites/contact-activites.component';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  SearchDirectiveModule,
  TextLimitPipeModule,
  UploadFileModule,
  TableFilterDirectiveModule,
  TableIconsModule,
  QuestTableModule,
  GlobalSearchModule,
} from 'utils-lib';
import { TableModule } from 'primeng/table';
import { ContactService } from '../crm-contact/services/contact.service';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { TranslateModule } from '@ngx-translate/core';
import { ToggleButtonModule } from 'primeng/togglebutton';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { MissionService } from '../mission-request/services/mission.service';
import { SidebarModule } from 'primeng/sidebar';
import { RippleModule } from 'primeng/ripple';
import { FundActivitiesComponent } from './components/fund-activities/fund-activities.component';
import { UtilsModule } from '../utils/utils.module';
import { SpeedDialModule } from 'primeng/speeddial';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { AddParticipantsComponent } from './components/add-participants/add-participants.component';
import { GenerateExternalLinkComponent } from './components/generate-external-link/generate-external-link.component';
import { ProgressBarModule } from 'primeng/progressbar';
import { FollowUpModule } from '../follow-up/follow-up.module';

@NgModule({
  imports: [
    QuestTableModule,
    TableModule,
    TableIconsModule,
    CommonModule,
    ReactiveFormsModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    FormsModule,
    FileUploadModule,
    TooltipModule,
    PaginatorModule,
    PanelModule,
    FieldsetModule,
    OverlayPanelModule,
    ToastModule,
    ToolbarModule,
    CheckboxModule,
    RadioButtonModule,
    AutoCompleteModule,
    InputTextModule,
    CardModule,
    ConfirmDialogModule,
    calendarModule,
    TabViewModule,
    DialogModule,
    ChipsModule,
    TreeModule,
    LimitToPipeModule,
    SelectButtonModule,
    TextLimitPipeModule,
    FroalaDirectiveModule,
    SearchDirectiveModule,
    UploadFileModule,
    MultipleValuesGridColumnDirectiveModule,
    TooltipModule,
    InputValidationDirectiveModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    TableFilterDirectiveModule,
    GlobalDeleteDirectiveModule,
    FeatureToggleDirectiveModule,
    TranslateModule,
    ToggleButtonModule,
    ProgressSpinnerModule,
    SidebarModule,
    RippleModule,
    UtilsModule,
    SpeedDialModule,
    SavedSearchModule,
    ProgressBarModule,
    FollowUpModule,
    GlobalSearchModule,
  ],
  declarations: [
    ActivitiesWindowComponent,
    AddActivityComponent,
    FundRaisingActivitiesComponent,
    InvestorActivitiesComponent,
    ContactActivitesComponent,
    FundActivitiesComponent,
    AddParticipantsComponent,
    GenerateExternalLinkComponent,
  ],
  providers: [ActivityService, ContactService, MissionService],
  // entryComponents: [
  //   ActivitiesWindowComponent,
  //   AddActivityComponent,
  //   FundRaisingActivitiesComponent,
  //   InvestorActivitiesComponent,
  //   ContactActivitesComponent,
  // ],
})
export class CrmActivityModule {}
