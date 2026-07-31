import { ModuleWithProviders, NgModule } from '@angular/core';
import { TableModule as PrimeTableModule } from 'primeng/table';
import {CommonModule, NgForOf, NgIf } from '@angular/common';
import { InputTextModule } from 'primeng/inputtext';
import { ButtonDirective, ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { TooltipModule } from 'primeng/tooltip';
import { FormsModule } from '@angular/forms';

import { SpeedDialModule } from 'primeng/speeddial';
import { TableIconsModule } from '../table-icons/table-icons.module';
import { SharedModule } from 'primeng/api';
import { DataCellTemplate, TableDirective, TableHeaderDirective, TableSearchDirective } from './directives';
import { TableColumnEditorWindowComponent, TableComponent } from './components';
import { TableButtonsDirective } from './components/table-buttons.directive';
import { StaticTableComponent } from './components/static-table/static-table.component';
import { SpinnerComponent } from './components/spinner/spinner.component';
import { NgxSpinnerModule } from 'ngx-spinner';
import { SafeStylePipeModule } from '../pipes/safe-style.pipe';
import { TranslatePipeModule } from '../pipes/translate.pipe';
import { NumberFormatPipeModule } from '../pipes/number-format.pipe';
import { ClickableColumnComponent } from './components/clickable-column/clickable-column.component';
import { AccordionModule } from 'primeng/accordion';
import { FieldsetModule } from 'primeng/fieldset';
import { PaginatorModule } from 'primeng/paginator';

@NgModule({
  declarations: [
    ClickableColumnComponent,
    DataCellTemplate,
    TableDirective,
    TableSearchDirective,
    TableColumnEditorWindowComponent,
    TableComponent,
    TableHeaderDirective,
    SpinnerComponent,
    StaticTableComponent,
    TableButtonsDirective,
  ],
  imports: [
    NgxSpinnerModule,
    TableIconsModule,
    PrimeTableModule,
    CommonModule,
    InputTextModule,
    ButtonModule,
    DropdownModule,
    SafeStylePipeModule,
    TranslatePipeModule,
    NumberFormatPipeModule,
    TooltipModule,
    FormsModule,
    SpeedDialModule,
    SharedModule,
    NgForOf,
    AccordionModule,
    ButtonDirective,
    FieldsetModule,
    InputTextModule,
    PaginatorModule,
    NgIf,
  ],
  exports: [
    ClickableColumnComponent,
    TableComponent,
    TableHeaderDirective,
    TableHeaderDirective,
    DataCellTemplate,
    TableDirective,
    TableSearchDirective,
    StaticTableComponent,
    TableButtonsDirective,
  ],
})
export class QuestTableModule {
  public static forRoot(TranslatePipe, TranslateService, FeatureToggleService): ModuleWithProviders<any> {
    return {
      ngModule: QuestTableModule,
      providers: [
        { provide: 'TranslatePipe', useClass: TranslatePipe },
        { provide: 'TranslateService', useClass: TranslateService },
        { provide: 'FeatureToggleService', useClass: FeatureToggleService },
      ],
    };
  }
}
