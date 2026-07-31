import { NgModule } from '@angular/core';
import { CommonModule, NgIf} from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CapitalCallsDistributionsComponent } from './components/capital-calls-distributions/capital-calls-distributions.component';
import { CapitalCallsAndDistributionsService } from './services/capital-calls-and-distributions.service';
import {
  FroalaDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  NumberFormatDirectiveModule,
  QuestTableModule,
  GlobalSearchModule, TranslatePipeModule,
} from 'utils-lib';
import { ToastModule } from 'primeng/toast';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { ProgressBarModule } from 'primeng/progressbar';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ToolbarModule } from 'primeng/toolbar';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { CheckboxModule } from 'primeng/checkbox';
import { AddCapitalCallsDistComponent } from './components/add-capital-calls-dist/add-capital-calls-dist.component';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { TranslateModule, TranslatePipe} from '@ngx-translate/core';
import { TooltipModule } from 'primeng/tooltip';
import { CrmContactModule } from '../crm-contact/crm-contact.module';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { HTTP_INTERCEPTORS } from '@angular/common/http';
import { DateTransformerInterceptor } from '../utils/interceptors/date-transformer.interceptor';
import { SpeedDialModule } from 'primeng/speeddial';
import { SidebarModule } from 'primeng/sidebar';
import { FieldsetModule } from 'primeng/fieldset';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { RippleModule } from 'primeng/ripple';
import { AccordionModule } from 'primeng/accordion';
import { UtilsModule } from '../utils/utils.module';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ProgressBarModule,
    ProgressSpinnerModule,
    FroalaDirectiveModule,
    ToastModule,
    AutoCompleteModule,
    ToolbarModule,
    TooltipModule,
    calendarModule,
    TableModule,
    NumberFormatPipeModule,
    DialogModule,
    FroalaEditorModule,
    FroalaViewModule,
    SearchDirectiveModule,
    NumberFormatDirectiveModule,
    CheckboxModule,
    ImportFileDirectiveModule,
    QuestTableModule,
    ReactiveFormsModule,
    TranslateModule,
    CrmContactModule,
    SavedSearchModule,
    SpeedDialModule,
    SidebarModule,
    FieldsetModule,
    OverlayPanelModule,
    RippleModule,
    UtilsModule,
    AccordionModule,
    GlobalSearchModule,
    AutoCompleteModule,
    AutoCompleteModule,
    NgIf,
    NgIf,
    NgIf,
    NgIf,
    NgIf,
    NgIf,
    NgIf,
    NgIf,
    NgIf,
    SearchDirectiveModule,
    TranslatePipe,
    TranslatePipeModule,
    TranslatePipeModule,
    TranslatePipeModule,
    TranslatePipeModule,
    TranslatePipeModule,
    TranslatePipeModule,
  ],
  declarations: [CapitalCallsDistributionsComponent, AddCapitalCallsDistComponent],
  providers: [
    CapitalCallsAndDistributionsService,
    {
      provide: HTTP_INTERCEPTORS,
      useClass: DateTransformerInterceptor,
      multi: true,
    },
  ],
  // entryComponents: [CapitalCallsDistributionsComponent, AddCapitalCallsDistComponent],
})
export class CapitalCallsDistributionsModule {}
