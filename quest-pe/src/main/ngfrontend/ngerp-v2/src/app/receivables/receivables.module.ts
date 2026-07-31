import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReceivablesComponent } from './components/receivables/receivables.component';
import { ReceivablesService } from './services/receivables.service';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { SelectButtonModule } from 'primeng/selectbutton';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CalendarModule } from 'primeng/calendar';
import { TableModule } from 'primeng/table';
import {
  CountriesTreeDirectiveModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  TextLimitPipeModule,
  QuestTableModule,
} from 'utils-lib';
import { CardModule } from 'primeng/card';
import { DialogModule } from 'primeng/dialog';
import { ToastModule } from 'primeng/toast';
import { ToolbarModule } from 'primeng/toolbar';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { CheckboxModule } from 'primeng/checkbox';
import { AddReceivableComponent } from './components/add-receivable/add-receivable.component';
import { CountryTreeModule } from '../utils/components/country-tree/country-tree.component';
import { TranslateModule } from '@ngx-translate/core';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { RadioButtonModule } from 'primeng/radiobutton';
import { TabViewModule } from 'primeng/tabview';
import { CrmContactModule } from '../crm-contact/crm-contact.module';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { SidebarModule } from 'primeng/sidebar';
import { FieldsetModule } from 'primeng/fieldset';
import { SpeedDialModule } from 'primeng/speeddial';
import { TooltipModule } from 'primeng/tooltip';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { RippleModule } from 'primeng/ripple';
import { UtilsModule } from '../utils/utils.module';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    SelectButtonModule,
    AutoCompleteModule,
    CalendarModule,
    TableModule,
    NumberFormatPipeModule,
    TextLimitPipeModule,
    CardModule,
    DialogModule,
    ToastModule,
    ToolbarModule,
    FroalaEditorModule,
    FroalaViewModule,
    CheckboxModule,
    FroalaDirectiveModule,
    SearchDirectiveModule,
    CountriesTreeDirectiveModule,
    NumberFormatDirectiveModule,
    QuestTableModule,
    ReactiveFormsModule,
    CountryTreeModule,
    TranslateModule,
    FeatureToggleDirectiveModule,
    RadioButtonModule,
    TabViewModule,
    GlobalDeleteDirectiveModule,
    CrmContactModule,
    SavedSearchModule,
    SidebarModule,
    FieldsetModule,
    SpeedDialModule,
    TooltipModule,
    OverlayPanelModule,
    RippleModule,
    UtilsModule,
  ],
  declarations: [ReceivablesComponent, AddReceivableComponent],
  providers: [ReceivablesService],
  // entryComponents: [ReceivablesComponent, AddReceivableComponent],
})
export class ReceivablesModule {}
