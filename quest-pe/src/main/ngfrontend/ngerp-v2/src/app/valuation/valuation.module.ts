import { NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ValuationsListComponent } from './components/valuations-list/valuations-list.component';
import { ValuationDialogComponent } from './components/valuation-dialog/valuation-dialog.component';
import { TableModule } from 'primeng/table';
import {
  NumberFormatPipeModule,
  QuestTableModule,
  NumberFormatDirectiveModule,
  FeatureToggleDirectiveModule,
} from 'utils-lib';
import { ButtonModule } from 'primeng/button';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { DialogModule } from 'primeng/dialog';
import { ToastModule } from 'primeng/toast';
import { ToolbarModule } from 'primeng/toolbar';
import { TooltipModule } from 'primeng/tooltip';
import { TranslateModule } from '@ngx-translate/core';
import { ValuationsListByDateComponent } from './components/valuations-list-by-date/valuations-list-by-date.component';
import { SpeedDialModule } from 'primeng/speeddial';
import { UtilsModule } from '../utils/utils.module';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { AccordionModule } from 'primeng/accordion';
import { OverlayPanelModule } from 'primeng/overlaypanel';
@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    TableModule,
    NumberFormatPipeModule,
    ButtonModule,
    calendarModule,
    DialogModule,
    NumberFormatDirectiveModule,
    ToastModule,
    ToolbarModule,
    TooltipModule,
    TranslateModule,
    FeatureToggleDirectiveModule,
    SpeedDialModule,
    QuestTableModule,
    UtilsModule,
    SpeedDialModule,
    ProgressSpinnerModule,
    AccordionModule,
    OverlayPanelModule,
  ],
  declarations: [ValuationsListComponent, ValuationDialogComponent, ValuationsListByDateComponent],
  // entryComponents: [ValuationsListComponent, ValuationDialogComponent],
})
export class ValuationModule {}
