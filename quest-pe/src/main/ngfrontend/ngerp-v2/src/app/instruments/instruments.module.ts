import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import { TooltipModule } from 'primeng/tooltip';
import { ToolbarModule } from 'primeng/toolbar';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ProgressBarModule } from 'primeng/progressbar';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { DropdownModule } from 'primeng/dropdown';
import { FileUploadModule } from 'ng2-file-upload';
import {
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  InputValidationDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  TextLimitPipeModule,
  UploadFileModule,
  QuestTableModule,
} from 'utils-lib';
import { CheckboxModule } from 'primeng/checkbox';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { TranslateModule } from '@ngx-translate/core';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { FieldsetModule } from 'primeng/fieldset';
import { InputTextModule } from 'primeng/inputtext';
import { TimelineModule } from 'primeng/timeline';
import { CardModule } from 'primeng/card';
import { CrmContactModule } from '../crm-contact/crm-contact.module';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { SpeedDialModule } from 'primeng/speeddial';
import { SidebarModule } from 'primeng/sidebar';
import { RippleModule } from 'primeng/ripple';
import { UtilsModule } from '../utils/utils.module';
import { AddInstrumentComponent } from './components/add-instrument/add-instrument.component';
import { InstrumentListComponent } from './components/instrument-list/instrument-list.component';
import { SpecificCharacteristicsComponent } from './components/specific-characteristics/specific-characteristics.component';
import { RadioButtonModule } from 'primeng/radiobutton';
import { NominalValueComponent } from './components/standard-characteristic/nominal-value/nominal-value.component';
import { VotingRightComponent } from './components/standard-characteristic/voting-right/voting-right.component';
import { OptionComponent } from './components/standard-characteristic/option/option.component';
import { InterestDueDateComponent } from './components/standard-characteristic/interest-due-date/interest-due-date.component';
import { RepaymentDateComponent } from './components/standard-characteristic/repayment-date/repayment-date.component';
import { InputNumberModule } from 'primeng/inputnumber';

import { InstrumentEditComponent } from './components/instrument-edit/instrument-edit.component';
import { TabViewModule } from 'primeng/tabview';
import { AccordionModule } from 'primeng/accordion';
import { ConversionTermsComponent } from './components/standard-characteristic/conversion-terms/conversion-terms.component';
import { InstrumentTermsComponent } from './components/standard-characteristic/instrument-terms/instrument-terms.component';
import { InvestVehiculeVotingRightsComponent } from './components/standard-characteristic/invest-vehicule-voting-rights/invest-vehicule-voting-rights.component';
import { SpecialRightsAndTermsComponent } from './components/standard-characteristic/special-rights-and-terms/special-rights-and-terms.component';
import { GrantCharacteristicsComponent } from './components/standard-characteristic/grant-characteristics/grant-characteristics.component';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ToastModule,
    TableModule,
    NumberFormatPipeModule,
    TooltipModule,
    ToolbarModule,
    FieldsetModule,
    DialogModule,
    AutoCompleteModule,
    ProgressBarModule,
    TextLimitPipeModule,
    calendarModule,
    FroalaEditorModule,
    FroalaViewModule,
    DropdownModule,
    FileUploadModule,
    NumberFormatDirectiveModule,
    FroalaDirectiveModule,
    SearchDirectiveModule,
    UploadFileModule,
    CheckboxModule,
    ImportFileDirectiveModule,
    InputTextModule,
    QuestTableModule,
    ReactiveFormsModule,
    FeatureToggleDirectiveModule,
    InputValidationDirectiveModule,
    TranslateModule,
    OverlayPanelModule,
    TimelineModule,
    CardModule,
    CrmContactModule,
    SavedSearchModule,
    SpeedDialModule,
    SidebarModule,
    RippleModule,
    UtilsModule,
    RadioButtonModule,
    GlobalSearchModule,
    InputNumberModule,
    UtilsModule,
    TabViewModule,
    AccordionModule,
    GlobalDeleteDirectiveModule,
  ],
  declarations: [
    AddInstrumentComponent,
    InstrumentListComponent,
    InstrumentEditComponent,
    SpecificCharacteristicsComponent,
    NominalValueComponent,
    VotingRightComponent,
    OptionComponent,
    InterestDueDateComponent,
    RepaymentDateComponent,
    ConversionTermsComponent,
    InstrumentTermsComponent,
    InvestVehiculeVotingRightsComponent,
    SpecialRightsAndTermsComponent,
    GrantCharacteristicsComponent,
  ],
})
export class InstrumentsModule {}
