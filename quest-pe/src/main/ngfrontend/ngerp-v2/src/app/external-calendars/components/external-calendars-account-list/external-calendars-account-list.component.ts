import { Component, OnInit } from '@angular/core';
import { EventAPIProvider, TableUtil } from 'models-lib';
import { ExternalCalendarsComponent } from '../external-calendars/external-calendars.component';
import { ADD_ACTIVITY_CONFIG } from 'src/app/crm-activity/crm-activity.config';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { TableDirective } from 'utils-lib';
import { ExternalCalendanrsService } from '../../services/external-calendanrs.service';
import { TableConfig } from '../../services/external-calendars-configurations-list.config';
import { EditExternalCalendarComponent } from '../edit-external-calendar/edit-external-calendar.component';
import { EditExternalAccountComponent } from '../edit-external-account/edit-external-account.component';

@Component({
  selector: 'app-external-calendars-account-list',
  templateUrl: './external-calendars-account-list.component.html',
  styleUrls: ['./external-calendars-account-list.component.css'],
})
export class ExternalCalendarsAccountListComponent implements OnInit {
  calendarAPIProvider: EventAPIProvider = EventAPIProvider.MICROSOFT;
  onlineMeetingTools: any[] = [
    {
      label: 'Google meet',
      value: EventAPIProvider.GOOGLE,
      img: 'assets/img/third_party_logos/google_logo.png',
    },
    {
      label: 'Teams',
      value: EventAPIProvider.MICROSOFT,
      img: 'assets/img/third_party_logos/teams_logo.png',
    },
  ];
  configurationsList: any[] = [];
  calendarsList: any[] = [];
  tableDirective: TableDirective;
  tableDirective2: TableDirective;
  tableUtil;
  tableUtil2;
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private externalCalendarsService: ExternalCalendanrsService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}

  ngOnInit(): void {
    this.externalCalendarsService.provider = this.calendarAPIProvider;
    this.getConfigurationsList();
    this.getPickdedCalendarsList();
  }
  chooseCalendarProvider(event) {
    this.calendarAPIProvider = event.value;
    this.externalCalendarsService.provider = this.calendarAPIProvider;
    this.getConfigurationsList();
    this.getPickdedCalendarsList();
    this.tableDirective.reloadTable();
    this.tableDirective2.reloadTable();
  }
  AddExternalCalendar() {
    this.windowService
      .openWindowDeprecated(
        ExternalCalendarsComponent,
        { provider: this.calendarAPIProvider },
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, 'Add external Calendar'),
      )
      .then((window) => {
        window.onDataChange.subscribe((res: any) => {
          this.tableDirective.reloadTable();
          this.tableDirective2.reloadTable();
        });
      });
  }

  getConfigurationsList() {
    this.tableUtil = new TableUtil(
      this.externalCalendarsService.getConfigurationsList,
      this.externalCalendarsService.getCalendarsConfigTableColumns,
      null,
      TableConfig.getFieldMapping(),
    );
  }

  getPickdedCalendarsList() {
    this.tableUtil2 = new TableUtil(
      this.externalCalendarsService.getPickdedCalendarsList,
      this.externalCalendarsService.getCalendarsTableColumns,
      null,
      TableConfig.getPickedCalendarsFieldMapping(),
    );
  }

  editExternalCalendar(item) {
    this.windowService
      .openWindowDeprecated(
        EditExternalCalendarComponent,
        { provider: this.calendarAPIProvider, externalCalendar: item },
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, 'Edit external Calendar'),
      )
      .then((window) => {
        window.onDataChange.subscribe((res: any) => {
          this.tableDirective.reloadTable();
          this.tableDirective2.reloadTable();
        });
      });
  }

  deleteExternalCalendar(item) {
    this.confirmationDialogService.displayConfirmModal('Are you sure you want to proceed delete ?').subscribe(() => {
      this.externalCalendarsService.deleteExternalCalendar(item.id).subscribe(() => {
        this.tableDirective.reloadTable();
        this.tableDirective2.reloadTable();
      });
    });
  }

  deleteExternalAccount(item) {
    this.confirmationDialogService.displayConfirmModal('Are you sure you want to proceed delete ?').subscribe(() => {
      this.externalCalendarsService.deleteExternalAccount(item.id).subscribe(() => {
        this.tableDirective.reloadTable();
        this.tableDirective2.reloadTable();
      });
    });
  }

  editExternalAccount(item) {
    this.windowService
      .openWindowDeprecated(
        EditExternalAccountComponent,
        { provider: this.calendarAPIProvider, externalAccount: item },
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, 'Edit external account'),
      )
      .then((window) => {
        window.onDataChange.subscribe((res: any) => {
          this.tableDirective.reloadTable();
          this.tableDirective2.reloadTable();
        });
      });
  }
}
