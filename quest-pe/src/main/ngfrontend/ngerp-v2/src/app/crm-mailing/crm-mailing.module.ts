import { NgModule } from '@angular/core';

import {
  EmailEditorModule,
  CategoriesTreeDirectiveModule,
  ContactOtherCompanyWindowDisplayDirectiveModule,
  CountriesTreeDirectiveModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  ImageCropResizeModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  TableFilterDirectiveModule,
  UploadFileModule,
  TableIconsModule,
  QuestTableModule,
  CustomSpinnerModule,
} from 'utils-lib';

import { FormsModule, ReactiveFormsModule } from '@angular/forms';
//import { NgxPaginationModule } from "ngx-pagination";
//import { AppRoutingModule } from "../app-routing.module";
import { TemplateEditorComponent } from './components/template-editor/template-editor.component';
import { TemplateListComponent } from './components/template-list/template-list.component';
import { TemplateGalleryComponent } from './components/template-gallery/template-gallery.component';
import { TemplateService } from './services/template/template.service';
import { AccordionModule } from 'primeng/accordion';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CalendarModule } from 'primeng/calendar';
import { CardModule } from 'primeng/card';
import { ChipsModule } from 'primeng/chips';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { DialogModule } from 'primeng/dialog';
import { DropdownModule } from 'primeng/dropdown';
import { FieldsetModule } from 'primeng/fieldset';
import { InputTextModule } from 'primeng/inputtext';
import { MenubarModule } from 'primeng/menubar';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { PaginatorModule } from 'primeng/paginator';
import { PanelModule } from 'primeng/panel';
import { RadioButtonModule } from 'primeng/radiobutton';
import { StepsModule } from 'primeng/steps';
import { TabViewModule } from 'primeng/tabview';
import { ToastModule } from 'primeng/toast';
import { ToolbarModule } from 'primeng/toolbar';
import { TooltipModule } from 'primeng/tooltip';
import { TreeModule } from 'primeng/tree';
import { CheckboxModule } from 'primeng/checkbox';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { TranslateModule } from '@ngx-translate/core';
import { ContactMailingListComponent } from './components/contact-mailing-list/contact-mailing-list.component';
import { MailConfigComponent } from './components/mail-config/mail-config.component';
import { ContactTypeTreeModule } from '../utils/components/contact-type/contact-type.component';
import { CountryTreeModule } from '../utils/components/country-tree/country-tree.component';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { LimitToPipeModule } from 'window-lib';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { PhoneModule } from '../utils/components/phone/phone.component';
import { MailModule } from '../utils/components/mail/mail.component';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { CustomTreeDirectiveModule } from '../utils/directives/custom-tree.directive';
import { ContactTypeTreeDirectiveModule } from '../utils/directives/contact-type-tree.directive';
import { FirstLetterUppercasePipeModule } from '../utils/pipes/first-letter-upper-case.pipe';
import { HighchartsChartModule } from 'highcharts-angular';
import { CustomFormModule } from 'form-builder-lib';
import { TemplatePreviewComponent } from './components/template-preview/template-preview.component';
import { MassMailingWizardComponent } from './components/mass-mailing-wizard/mass-mailing-wizard.component';
import { MassMailingWizardStepperComponent } from './components/mass-mailing-wizard-stepper/mass-mailing-wizard-stepper.component';
import { MailJobDisplayComponent } from './components/mail-job-display/mail-job-display.component';
import { MassMailInfoDisplayComponent } from './components/mass-mail-info-display/mass-mail-info-display.component';
import { CommonModule } from '@angular/common';
import { TreeSelectModule } from 'primeng/treeselect';
import { SidebarModule } from 'primeng/sidebar';
import { CustomizedEmailsTemplateGalleryComponent } from './components/template-gallery/customized-emails-template-gallery/customized-emails-template-gallery.component';
import { NotificationEmailsTemplateGalleryComponent } from './components/template-gallery/notification-emails-template-gallery/notification-emails-template-gallery.component';
import { UtilsModule } from '../utils/utils.module';
import { UnlayerConfigurationStepsComponent } from './components/unlayer-configuration-steps/unlayer-configuration-steps.component';
import { UnlayerTemplateGalleryComponent } from './components/template-gallery/unlayer-template-gallery/unlayer-template-gallery.component';
import { UnlayerTemplateImportStepsComponent } from './components/template-gallery/unlayer-template-import-steps/unlayer-template-import-steps.component';
import { ImapConfigurationsComponent } from './components/imap-configurations/imap-configurations.component';
import { AddImapConfigurationComponent } from './components/add-imap-configuration/add-imap-configuration.component';
import { InputSwitchModule } from 'primeng/inputswitch';

@NgModule({
  declarations: [
    TemplateEditorComponent,
    TemplateListComponent,
    TemplateGalleryComponent,
    ContactMailingListComponent,
    MailConfigComponent,
    TemplatePreviewComponent,
    MassMailingWizardComponent,
    MassMailingWizardStepperComponent,
    MailJobDisplayComponent,
    MassMailInfoDisplayComponent,
    CustomizedEmailsTemplateGalleryComponent,
    NotificationEmailsTemplateGalleryComponent,
    UnlayerConfigurationStepsComponent,
    UnlayerTemplateGalleryComponent,
    UnlayerTemplateImportStepsComponent,
    ImapConfigurationsComponent,
    AddImapConfigurationComponent,
  ],
  imports: [
    CommonModule,
    EmailEditorModule,
    FormsModule,
    PaginatorModule,
    TooltipModule,
    ButtonModule,
    CheckboxModule,
    TableModule,
    TranslateModule,
    QuestTableModule,
    ToastModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    ReactiveFormsModule,
    FormsModule,
    ContactTypeTreeModule,
    QuestTableModule,
    TableModule,
    CountryTreeModule,
    TableIconsModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    PanelModule,
    FieldsetModule,
    OverlayPanelModule,
    ToolbarModule,
    RadioButtonModule,
    InputTextModule,
    CardModule,
    ConfirmDialogModule,
    CalendarModule,
    TabViewModule,
    DialogModule,
    ChipsModule,
    TreeModule,
    LimitToPipeModule,
    FroalaDirectiveModule,
    AccordionModule,
    CountriesTreeDirectiveModule,
    MultipleValuesGridColumnDirectiveModule,
    InputValidationDirectiveModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    ImportFileDirectiveModule,
    TableFilterDirectiveModule,
    PhoneModule,
    MailModule,
    ContactTypeTreeDirectiveModule,
    FirstLetterUppercasePipeModule,
    NumberFormatPipeModule,
    MenubarModule,
    DropdownModule,
    CustomFormModule,
    HighchartsChartModule,
    UploadFileModule,
    ImageCropResizeModule,
    GlobalDeleteDirectiveModule,
    FeatureToggleDirectiveModule,
    CustomTreeDirectiveModule,
    StepsModule,
    TreeSelectModule,
    CategoriesTreeDirectiveModule,
    SidebarModule,
    UtilsModule,
    CustomSpinnerModule,
    InputSwitchModule,
  ],
  providers: [TemplateService],
})
export class CrmMailingModule {}
