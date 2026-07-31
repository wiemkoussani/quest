import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { CalendarModule } from 'primeng/calendar';
import { FormsModule } from '@angular/forms';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { InputTextModule } from 'primeng/inputtext';
import { CustomStepsComponent } from './components/custom-steps.component';
import { KeyDateModule } from '../key-date/key-date.module';
import { PickListModule } from 'primeng/picklist';

@NgModule({
  imports: [
    CommonModule,
    RouterModule,
    CalendarModule,
    FormsModule,
    OverlayPanelModule,
    InputTextModule,
    KeyDateModule,
    PickListModule,
  ],
  exports: [CustomStepsComponent, RouterModule],
  declarations: [CustomStepsComponent],
})
export class CustomStepsModule {}
