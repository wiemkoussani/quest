import { Component, OnInit, Input, ViewChild, ChangeDetectorRef } from '@angular/core';
import { CalendarService } from '../../services/calendar.service';
import moment from 'moment';
import { isSameDay, isSameMonth } from 'date-fns';
import {
  CalendarEvent,
  CalendarView,
  CalendarMonthViewComponent,
  CalendarWeekViewComponent,
  CalendarDayViewComponent,
} from 'angular-calendar';
import { Observable, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Component({
  selector: 'app-calendar',
  templateUrl: './calendar.component.html',
  styleUrls: ['./calendar.component.css'],
})
export class CalendarComponent implements OnInit {
  @ViewChild('monthViewCalendar', { static: false }) monthCalendar: CalendarMonthViewComponent;
  @ViewChild('weekViewCalendar', { static: false }) weekCalendar: CalendarWeekViewComponent;
  @ViewChild('dayViewCalendar', { static: false }) dayCalendar: CalendarDayViewComponent;

  @Input() fundRaisingRelated: boolean = false;
  @Input() alertRelated: boolean = false;
  @Input() receivableRelated: boolean = false;
  @Input() taskRelated: boolean = false;
  @Input() missionRelated: boolean = false;
  events: CalendarEvent[] = [];
  date: Date = new Date();
  view: CalendarView = CalendarView.Month;
  CalendarView = CalendarView;
  viewDate: Date = new Date();
  activeDayIsOpen: boolean = true;
  data: any;
  protected onDataSubscription: Subject<void> = new Subject<void>();
  start = '1483228800000';
  end = '2215036800000';

  constructor(private Calendarservice: CalendarService, private cd: ChangeDetectorRef) {}

  loadFundRaisingEvents() {
    this.Calendarservice.getFundRaisingEvents(this.start, this.end).subscribe((res) => {
      this.events = [];
      res.map((calendarList) => {
        calendarList.start = moment(calendarList.start).toDate();
        calendarList.end = moment(calendarList.end).toDate();
        calendarList.title = calendarList.title;

        calendarList.color = {
          primary: '#49c8d2',
          secondary: '#49c8d2',
        };

        this.events.push(calendarList);
      });
    });
  }
  ngOnInit() {
    var start = '1483228800000';
    var end = '2215036800000';
    let from: Date = new Date();
    let to: Date = new Date();
    to.setMonth(from.getMonth() + 1);
    to.setDate(0);
    to.setMonth(from.getMonth());
    from.setDate(1);
    if (this.fundRaisingRelated) {
      this.loadFundRaisingEvents();
    } else if (this.alertRelated) {
      this.getCalendarAlerts().subscribe((res) => {
        this.events = [];
        res.map((calendarList) => {
          calendarList.start = moment(calendarList.start).toDate();
          calendarList.end = moment(calendarList.end).toDate();
          calendarList.title = calendarList.title;

          calendarList.color = {
            primary: '#49c8d2',
            secondary: '#49c8d2',
          };

          this.events.push(calendarList);
        });
      });
    } else if (this.receivableRelated) {
      this.Calendarservice.getEventReceivables(start, end).subscribe((res) => {
        this.events = [];
        res.map((calendarList) => {
          calendarList.start = moment(calendarList.start).toDate();
          calendarList.end = moment(calendarList.end).toDate();
          calendarList.title = calendarList.title;

          calendarList.color = {
            primary: '#49c8d2',
            secondary: '#49c8d2',
          };

          this.events.push(calendarList);
        });
      });
    } else if (this.taskRelated) {
      this.Calendarservice.getEventTasks(start, end).subscribe((res) => {
        this.events = [];
        res.map((calendarList) => {
          calendarList.start = moment(calendarList.start).toDate();
          calendarList.end = moment(calendarList.end).toDate();
          calendarList.title = calendarList.title;
          if (calendarList.type == 'MANUAL') {
            calendarList.color = {
              primary: '#091428',
              secondary: '#091428',
            };
          } else if (calendarList.type == 'WORKFLOW') {
            calendarList.color = {
              primary: '#3399cc',
              secondary: '#3399cc',
            };
          } else if (calendarList.type == 'DELIVERABLE_TASK') {
            calendarList.color = {
              primary: '#b05317',
              secondary: '#b05317',
            };
          } else if (calendarList.type == 'PROCESS_TASK') {
            calendarList.color = {
              primary: '#e00d0d',
              secondary: '#e00d0d',
            };
          }

          this.events.push(calendarList);
        });
      });
    } else if (this.missionRelated) {
      this.Calendarservice.getWorkEvent(start, end, this.data.id).subscribe((res) => {
        this.events = [];
        res.map((calendarList) => {
          calendarList.start = moment(calendarList.start).toDate();
          calendarList.end = moment(calendarList.end).toDate();
          calendarList.title = calendarList.title;

          calendarList.color = {
            primary: '#49c8d2',
            secondary: '#49c8d2',
          };

          this.events.push(calendarList);
        });
      });
    } else {
      this.Calendarservice.getEvents(from.getTime().toString(), to.getTime().toString()).subscribe((res) => {
        this.events = [];
        res.map((calendarList) => {
          calendarList.start = moment(calendarList.start).toDate();
          calendarList.end = moment(calendarList.end).toDate();
          calendarList.title = calendarList.title;
          if (calendarList.type === 'EVENT' || calendarList.type === 'FUND_DATE') {
            calendarList.color = {
              primary: '#3399cc',
              secondary: '#3399cc',
            };
          }
          if (calendarList.type === 'ALERT' || calendarList.type === 'RECEIVABLE' || calendarList.type === 'AGM') {
            calendarList.color = {
              primary: '#162837',
              secondary: '#162837',
            };
          }
          if (calendarList.type == 'MANUAL') {
            calendarList.color = {
              primary: '#091428',
              secondary: '#091428',
            };
          } else if (calendarList.type == 'WORKFLOW') {
            calendarList.color = {
              primary: '#3399cc',
              secondary: '#3399cc',
            };
          } else if (calendarList.type == 'DELIVERABLE_TASK') {
            calendarList.color = {
              primary: '#b05317',
              secondary: '#b05317',
            };
          } else if (calendarList.type == 'PROCESS_TASK') {
            calendarList.color = {
              primary: '#e00d0d',
              secondary: '#e00d0d',
            };
          } else if (calendarList.type == 'ACTIVITY') {
            calendarList.color = {
              primary: '#1cff9d',
              secondary: '#1cff9d',
            };
          }
          this.events.push(calendarList);
        });
      });
    }
  }
  dayClicked({ date, events }: { date: Date; events: CalendarEvent[] }): void {
    if (isSameMonth(date, this.viewDate)) {
      //this.viewDate = date;

      if ((isSameDay(this.viewDate, date) && this.activeDayIsOpen === true) || events.length === 0) {
        this.activeDayIsOpen = false;
      } else {
        this.activeDayIsOpen = true;
      }
      this.viewDate = date;
    }
  }

  getEvents(event?: Date) {
    if (!this.fundRaisingRelated && !this.alertRelated && !this.receivableRelated && !this.taskRelated) {
      switch (this.view) {
        case CalendarView.Month: {
          let finalDate: Date = new Date();
          finalDate.setMonth(event.getMonth() + 1);
          finalDate.setDate(0);
          finalDate.setMonth(event.getMonth());
          finalDate.setFullYear(event.getFullYear());
          event.setDate(1);
          this.getEventsPerPeriod(event, finalDate);
          break;
        }
        case CalendarView.Week: {
          this.cd.detectChanges();
          this.getEventsPerPeriod(
            this.weekCalendar.days[0].date,
            this.weekCalendar.days[this.weekCalendar.days.length - 1].date,
          );
          break;
        }
        case CalendarView.Day: {
          this.getEventsPerPeriod(this.viewDate, this.viewDate);
        }
      }
    }
  }

  getEventsPerPeriod(startDate: Date, endDate: Date) {
    // this.events = [];
    console.log(this.missionRelated);
    this.onDataSubscription.next();
    if (this.missionRelated) {
      console.log('ok');
      this.Calendarservice.getWorkEvent(startDate.getTime().toString(), endDate.getTime().toString(), this.data.id)
        .pipe(takeUntil(this.onDataSubscription))
        .subscribe((res) => {
          this.events = [];
          res.map((calendarList) => {
            calendarList.start = moment(calendarList.start).toDate();
            calendarList.end = moment(calendarList.end).toDate();
            calendarList.title = calendarList.title;
            calendarList.color = {
              primary: '#49c8d2',
              secondary: '#49c8d2',
            };
            this.events.push(calendarList);
          });
        });
    } else {
      this.Calendarservice.getEvents(startDate.getTime().toString(), endDate.getTime().toString())
        .pipe(takeUntil(this.onDataSubscription))
        .subscribe((res) => {
          this.events = [];
          res.map((calendarList) => {
            calendarList.start = moment(calendarList.start).toDate();
            calendarList.end = moment(calendarList.end).toDate();
            calendarList.title = calendarList.title;
            if (calendarList.type === 'EVENT' || calendarList.type === 'FUND_DATE') {
              calendarList.color = {
                primary: '#3399cc',
                secondary: '#3399cc',
              };
            }
            if (calendarList.type === 'ALERT' || calendarList.type === 'RECEIVABLE' || calendarList.type === 'AGM') {
              calendarList.color = {
                primary: '#162837',
                secondary: '#162837',
              };
            }
            if (calendarList.type == 'MANUAL') {
              calendarList.color = {
                primary: '#091428',
                secondary: '#091428',
              };
            } else if (calendarList.type == 'WORKFLOW') {
              calendarList.color = {
                primary: '#3399cc',
                secondary: '#3399cc',
              };
            } else if (calendarList.type == 'DELIVERABLE_TASK') {
              calendarList.color = {
                primary: '#b05317',
                secondary: '#b05317',
              };
            } else if (calendarList.type == 'PROCESS_TASK') {
              calendarList.color = {
                primary: '#e00d0d',
                secondary: '#e00d0d',
              };
            } else if (calendarList.type == 'ACTIVITY') {
              calendarList.color = {
                primary: '#1cff9d',
                secondary: '#1cff9d',
              };
            }

            this.events.push(calendarList);
          });
        });
    }
  }

  onFilterChange(period: string) {
    switch (period) {
      case 'Month': {
        this.view = CalendarView.Month;
        this.cd.detectChanges();
        if (!this.fundRaisingRelated) {
          this.getEvents(this.viewDate);
        }
        break;
      }
      case 'Week': {
        this.view = CalendarView.Week;
        this.cd.detectChanges();
        if (!this.fundRaisingRelated) {
          this.getEvents();
        }
        break;
      }
      case 'Day': {
        this.view = CalendarView.Day;
        this.cd.detectChanges();
        if (!this.fundRaisingRelated) {
          this.getEvents();
        }
        break;
      }
    }
  }

  getCalendarAlerts(): Observable<any> {
    if (this.data.relatedTo != null) {
      return this.Calendarservice.getEventAlertsByRelatedTo(this.start, this.end, [this.data.relatedTo]);
    }
    return this.Calendarservice.getEventAlerts(this.start, this.end);
  }
}
