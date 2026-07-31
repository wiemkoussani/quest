import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { ContactWindowComponent } from 'src/app/crm-contact/components/contact-window/contact-window.component';
import { AddContactComponent } from 'src/app/crm-contact/components/add-contact/add-contact.component';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { ActivityService } from 'src/app/crm-activity/services/activity.service';
import { ToastModule } from 'primeng/toast';
import { ToolbarModule } from 'primeng/toolbar';
import { CheckboxModule } from 'primeng/checkbox';
import { RadioButtonModule } from 'primeng/radiobutton';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { InputTextModule } from 'primeng/inputtext';
import { TableModule } from 'primeng/table';
import { LimitToPipeModule } from 'window-lib';
import { CardModule } from 'primeng/card';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { TabViewModule } from 'primeng/tabview';
import { DialogModule } from 'primeng/dialog';
import { ChipsModule } from 'primeng/chips';
import { TreeModule } from 'primeng/tree';
import { PhoneModule } from '../utils/components/phone/phone.component';
import {
  CategoriesTreeDirectiveModule,
  ContactOtherCompanyWindowDisplayDirectiveModule,
  CountriesTreeDirectiveModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  ImageCropResizeModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatPipeModule,
  QuestTableModule,
  SearchDirectiveModule,
  TableFilterDirectiveModule,
  TableIconsModule,
  TextLimitPipeModule,
  UploadFileModule,
} from 'utils-lib';
import { AccordionModule } from 'primeng/accordion';
import { CountryTreeModule } from '../utils/components/country-tree/country-tree.component';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { MailModule } from '../utils/components/mail/mail.component';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { SendEmailComponent } from './components/send-email/send-email.component';
import { FileUploadModule } from 'primeng/fileupload';
import { TooltipModule } from 'primeng/tooltip';
import { PaginatorModule } from 'primeng/paginator';
import { PanelModule } from 'primeng/panel';
import { FieldsetModule } from 'primeng/fieldset';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { ContactRotateCardComponent } from './components/contact-rotate-card/contact-rotate-card.component';
import { TranslateModule } from '@ngx-translate/core';
import { CustomTreeDirectiveModule } from '../utils/directives/custom-tree.directive';
import { ContactTypeTreeDirectiveModule } from '../utils/directives/contact-type-tree.directive';
import { ContactTypeTreeModule } from '../utils/components/contact-type/contact-type.component';
import { ContactDetailsComponent } from './components/contact-details/contact-details.component';
import { MenubarModule } from 'primeng/menubar';
import { ContactDocumentComponent } from './components/contact-details/contact-document/contact-document.component';
import { ActivityDetailsComponent } from './components/activity-details/activity-details.component';
import { DropdownModule } from 'primeng/dropdown';
import { HighchartsChartModule } from 'highcharts-angular';
import { ContactActivitiesComponent } from './components/contact-details/contact-activities/contact-activities.component';
import { FirstLetterUppercasePipeModule } from '../utils/pipes/first-letter-upper-case.pipe';
import { AddOtherDetailsComponent } from './components/add-other-details/add-other-details.component';
import { KycDetailsComponent } from './components/kyc-details/kyc-details.component';
import { ContactLinksComponentComponent } from './components/contact-details/contact-links-component/contact-links-component.component';
import { CustomFormModule } from 'form-builder-lib';
import { OtherEmailsComponent } from './components/other-emails/other-emails.component';
import { OtherPhonesComponent } from './components/other-phones/other-phones.component';
import { OtherAddressesComponent } from './components/other-addresses/other-addresses.component';
import { ContactHistoryComponent } from './components/contact-history/contact-history.component';
import { PipelineModule } from '../pipeline/pipeline.module';
import { DividerModule } from 'primeng/divider';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { SpeedDialModule } from 'primeng/speeddial';
import { SidebarModule } from 'primeng/sidebar';
import { ContactGrantsDetailsComponent } from './components/contact-grants/contact-grants-details/contact-grants-details.component';
import { AddContactCategoryComponent } from './components/add-contact-category/add-contact-category.component';
import { AddRelationComponent } from '../investors/components/add-relation/add-relation.component';
import { RippleModule } from 'primeng/ripple';
import { TreeSelectModule } from 'primeng/treeselect';
import { UtilsModule } from '../utils/utils.module';
import { ContactOverviewComponent } from './components/contact-overview/contact-overview.component';
import { ContactDashboardComponent } from './components/contact-dashboard/contact-dashboard.component';
import { TimelineModule } from 'primeng/timeline';
import { ContactMainInformationComponent } from './components/contact-main-information/contact-main-information.component';
import { ContactOtherDetailsComponent } from './components/contact-other-details/contact-other-details.component';
import { TagModule } from 'primeng/tag';
import { CustomInputComponent } from 'international-phone-number-input-wgh';
import {CategoryTreeModule} from "../utils/components/category-tree/category-tree.component";

@NgModule({
  imports: [
    QuestTableModule,
    TableModule,
    CountryTreeModule,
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
    FroalaDirectiveModule,
    AccordionModule,
    SearchDirectiveModule,
    CountriesTreeDirectiveModule,
    InputValidationDirectiveModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    ImportFileDirectiveModule,
    TableFilterDirectiveModule,
    UploadFileModule,
    ImageCropResizeModule,
    PhoneModule,
    MailModule,
    GlobalDeleteDirectiveModule,
    FeatureToggleDirectiveModule,
    CustomTreeDirectiveModule,
    ContactTypeTreeDirectiveModule,
    ContactTypeTreeModule,
    FirstLetterUppercasePipeModule,
    NumberFormatPipeModule,
    MenubarModule,
    DropdownModule,
    DropdownModule,
    DropdownModule,
    DropdownModule,
    DropdownModule,
    DropdownModule,
    PaginatorModule,
    HighchartsChartModule,
    TranslateModule,
    ContactTypeTreeModule,
    CustomFormModule,
    DividerModule,
    PipelineModule,
    SavedSearchModule,
    GlobalSearchModule,
    SpeedDialModule,
    SidebarModule,
    RippleModule,
    TreeSelectModule,
    CategoriesTreeDirectiveModule,
    UtilsModule,
    MultipleValuesGridColumnDirectiveModule,
    TimelineModule,
    TextLimitPipeModule,
    TagModule,
    CustomInputComponent,
    CategoryTreeModule,
  ],
  declarations: [
    ContactWindowComponent,
    AddContactComponent,
    SendEmailComponent,
    ContactRotateCardComponent,
    ContactDetailsComponent,
    ContactDocumentComponent,
    ActivityDetailsComponent,
    ContactActivitiesComponent,
    OtherAddressesComponent,
    AddOtherDetailsComponent,
    KycDetailsComponent,
    ContactLinksComponentComponent,
    OtherEmailsComponent,
    OtherPhonesComponent,
    ContactHistoryComponent,
    ContactGrantsDetailsComponent,
    AddContactCategoryComponent,
    ContactOverviewComponent,
    ContactDashboardComponent,
    ContactMainInformationComponent,
    ContactOtherDetailsComponent,
  ],
  providers: [ContactService, ActivityService],
})
export class CrmContactModule {}
