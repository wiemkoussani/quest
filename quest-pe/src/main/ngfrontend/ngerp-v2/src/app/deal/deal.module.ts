import { NgModule } from '@angular/core';
import { DealService } from './services/deal.service';
import { DealsComponent } from './components/deals/deals.component';
import { AddDealComponent } from './components/add-deal/add-deal.component';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { TableModule as PrimeTableModule } from 'primeng/table';
import { ToolbarModule } from 'primeng/toolbar';
import { TooltipModule } from 'primeng/tooltip';
import { RadioButtonModule } from 'primeng/radiobutton';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { CheckboxModule } from 'primeng/checkbox';
import { FieldsetModule } from 'primeng/fieldset';
import { CalendarModule } from 'primeng/calendar';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ToastModule } from 'primeng/toast';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import {
  CountriesTreeDirectiveModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  InputValidationDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  SectorsTreeDirectiveModule,
  TextLimitPipeModule,
  TableIconsModule,
  QuestTableModule,
} from 'utils-lib';
import { SectorTreeModule } from '../utils/components/sectors-tree/sectors-tree.component';
import { CountryTreeModule } from '../utils/components/country-tree/country-tree.component';
import { LoadingBarModule } from '@ngx-loading-bar/core';
import { FirstLetterUppercasePipeModule } from '../utils/pipes/first-letter-upper-case.pipe';
import { TranslateModule } from '@ngx-translate/core';
import { PhoneModule } from '../utils/components/phone/phone.component';
import { ContactService } from '../crm-contact/services/contact.service';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { SafeStylePipeModule } from '../utils/pipes/safe-style.pipe';
import { CustomFormModule } from 'form-builder-lib';
import { CrmContactModule } from '../crm-contact/crm-contact.module';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { SpeedDialModule } from 'primeng/speeddial';
import { SidebarModule } from 'primeng/sidebar';
import { RippleModule } from 'primeng/ripple';
import { UtilsModule } from '../utils/utils.module';

@NgModule({
  declarations: [DealsComponent, AddDealComponent],
  imports: [
    LoadingBarModule,
    QuestTableModule,
    SectorTreeModule,
    ReactiveFormsModule,
    TableIconsModule,
    NumberFormatDirectiveModule,
    SearchDirectiveModule,
    CountriesTreeDirectiveModule,
    CommonModule,
    AutoCompleteModule,
    FormsModule,
    PrimeTableModule,
    ToolbarModule,
    TooltipModule,
    TextLimitPipeModule,
    NumberFormatPipeModule,
    RadioButtonModule,
    FieldsetModule,
    CalendarModule,
    ConfirmDialogModule,
    ToastModule,
    SectorsTreeDirectiveModule,
    OverlayPanelModule,
    FroalaViewModule.forRoot(),
    InputValidationDirectiveModule,
    CountryTreeModule,
    InputTextModule,
    FirstLetterUppercasePipeModule,
    DialogModule,
    TranslateModule,
    FeatureToggleDirectiveModule,
    FroalaDirectiveModule,
    CheckboxModule,
    PhoneModule,
    ImportFileDirectiveModule,
    GlobalDeleteDirectiveModule,
    SectorsTreeDirectiveModule,
    SafeStylePipeModule,
    CustomFormModule,
    CrmContactModule,
    SavedSearchModule,
    GlobalSearchModule,
    SpeedDialModule,
    SidebarModule,
    RippleModule,
    UtilsModule,
  ],
  exports: [],
  providers: [DealService, ContactService],
})
export class DealModule {}
