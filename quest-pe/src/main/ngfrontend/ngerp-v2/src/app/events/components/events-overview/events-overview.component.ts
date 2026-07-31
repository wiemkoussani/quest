import {
  Component,
  OnInit,
  ViewChild,
  ViewContainerRef,
  ComponentFactoryResolver,
  Renderer2,
  ElementRef,
  AfterViewInit,
} from '@angular/core';
import { EventsListComponent } from 'src/app/events/components/events-list/events-list.component';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { CalendarComponent } from 'src/app/calendar/components/calendar/calendar.component';
import { FundRaisingEvent } from '../../models/fund-raising-event';

@Component({
  selector: 'app-events-overview',
  templateUrl: './events-overview.component.html',
  styleUrls: ['./events-overview.component.css'],
})
export class EventsOverviewComponent implements OnInit, AfterViewInit {
  @ViewChild('EventsList', { read: ViewContainerRef, static: false }) eventsListContainer: ViewContainerRef;
  @ViewChild('EventsCalendar', { read: ViewContainerRef, static: false }) eventsCalendarContainer: ViewContainerRef;
  eventsListComponent: EventsListComponent;
  eventsCalendarComponent: CalendarComponent;
  fund: any;
  data: any;

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private permissionService: PermissionService,
    private moduleLoadService: ModuleLoadService,
  ) {}
  activeIndex = 0;
  ngOnInit() {
    this.activeIndex = 0;
  }
  ngAfterViewInit() {
    this.loadTab(0);
  }
  onTabChange(event: any) {
    this.activeIndex = event.index;
    this.loadTab(event.index);
  }
  loadTab(index: number) {
    setTimeout(() => {
      if (index === 0) {
        this.insertEventsListComponent();
      }
      if (index === 1) {
        this.insertEventsCalendarComponent();
      }
    });
  }
  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }
  insertEventsListComponent() {
    this.moduleLoadService.loadModule(EventsListComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(EventsListComponent);
      const component = factory.create(this.eventsListContainer.parentInjector);
      component.instance.fund = this.fund;
      component.instance.data = this.data;
      this.eventsListComponent = component.instance;
      this.eventsListContainer.insert(component.hostView);
      this.eventsListComponent.onEventAdd.subscribe((res) => this.eventsCalendarComponent.loadFundRaisingEvents());
    });
  }
  insertEventsCalendarComponent() {
    const factory = this.componentFactoryResolver.resolveComponentFactory(CalendarComponent);
    const component = factory.create(this.eventsCalendarContainer.parentInjector);
    component.instance.fundRaisingRelated = true;
    this.eventsCalendarComponent = component.instance;
    this.eventsCalendarContainer.insert(component.hostView);
  }
  addFundRaisingEvent() {
    this.eventsListComponent.addFundRaisingEvent();
  }
}
