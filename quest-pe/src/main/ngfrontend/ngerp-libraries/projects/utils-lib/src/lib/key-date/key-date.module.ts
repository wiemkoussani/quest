import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { CalendarModule } from 'primeng/calendar';
import { FormsModule } from '@angular/forms';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { InputTextModule } from 'primeng/inputtext';
import { TooltipModule } from 'primeng/tooltip';
import { TranslateModule } from '@ngx-translate/core';
import { KeyDateComponent } from './components/key-date.component';
import { TranslatePipeModule } from '../pipes/translate.pipe';

@NgModule({
  imports: [
    CommonModule,
    RouterModule,
    CalendarModule,
    FormsModule,
    OverlayPanelModule,
    InputTextModule,
    TooltipModule,
    TranslateModule,
    TranslatePipeModule,
  ],
  exports: [KeyDateComponent, RouterModule],
  declarations: [KeyDateComponent],
})
export class KeyDateModule {}
