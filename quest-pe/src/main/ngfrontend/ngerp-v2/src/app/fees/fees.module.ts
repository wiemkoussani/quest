import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AddFeesComponent } from './components/add-fees/add-fees.component';
import { FeesComponent } from './components/fees/fees.component';
import { AddFeesHistoryComponent } from './components/add-fees-history/add-fees-history.component';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import {
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  UploadFileModule,
  QuestTableModule,
} from 'utils-lib';
import { FeesHistoryComponent } from './components/fees-history/fees-history.component';
import { FeesService } from './services/fees.service';
import { TranslateModule } from '@ngx-translate/core';
import { ButtonModule } from 'primeng/button';
import { TooltipModule } from 'primeng/tooltip';
import { PaginatorModule } from 'primeng/paginator';
import { ToolbarModule } from 'primeng/toolbar';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { InputTextModule } from 'primeng/inputtext';
import { CalendarModule } from 'primeng/calendar';
import { InputTextareaModule } from 'primeng/inputtextarea';
import { RadioButtonModule } from 'primeng/radiobutton';
import { CrmContactModule } from '../crm-contact/crm-contact.module';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { SpeedDialModule } from 'primeng/speeddial';
import { SidebarModule } from 'primeng/sidebar';
import { FieldsetModule } from 'primeng/fieldset';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { RippleModule } from 'primeng/ripple';
import { UtilsModule } from '../utils/utils.module';

@NgModule({
  imports: [
    CommonModule,
    ReactiveFormsModule,
    ButtonModule,
    FormsModule,
    TooltipModule,
    PaginatorModule,
    ToastModule,
    ToolbarModule,
    AutoCompleteModule,
    InputTextModule,
    TableModule,
    SearchDirectiveModule,
    UploadFileModule,
    TooltipModule,
    CalendarModule,
    NumberFormatDirectiveModule,
    InputTextareaModule,
    RadioButtonModule,
    NumberFormatDirectiveModule,
    NumberFormatPipeModule,
    FroalaDirectiveModule,
    QuestTableModule,
    TranslateModule,
    FeatureToggleDirectiveModule,
    CrmContactModule,
    GlobalSearchModule,
    SavedSearchModule,
    SpeedDialModule,
    SidebarModule,
    FieldsetModule,
    OverlayPanelModule,
    RippleModule,
    UtilsModule,
    MultipleValuesGridColumnDirectiveModule,
  ],
  declarations: [AddFeesComponent, FeesComponent, AddFeesHistoryComponent, FeesHistoryComponent],
  providers: [FeesService],
  // entryComponents: [AddFeesComponent, FeesComponent, AddFeesHistoryComponent, FeesHistoryComponent],
})
export class FeesModule {}
