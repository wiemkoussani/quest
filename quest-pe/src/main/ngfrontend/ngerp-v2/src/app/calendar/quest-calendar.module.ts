import { CUSTOM_ELEMENTS_SCHEMA, NgModule } from '@angular/core';
import { CalendarComponent } from './components/calendar/calendar.component';
import { TranslateModule } from '@ngx-translate/core';
import { CommonModule } from '@angular/common';
import { CalendarModule } from 'angular-calendar';
import { defineElement } from '@lordicon/element';
import lottie from 'lottie-web';

@NgModule({
  imports: [TranslateModule, CommonModule, CalendarModule],
  declarations: [CalendarComponent],
  exports: [CalendarComponent],
  // entryComponents: [CalendarComponent],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class QuestCalendarModule {
  constructor() {
    defineElement(lottie.loadAnimation);
  }
}
