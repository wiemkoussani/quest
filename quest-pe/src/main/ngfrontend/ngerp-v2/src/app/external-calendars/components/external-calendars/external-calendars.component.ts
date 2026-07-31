import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { EventAPIProvider, NotificationStatusEnum } from 'models-lib';
import { CommonCalendar } from 'src/app/external-event/models/CommonCalendar';
import { ExternalCalendanrsService } from '../../services/external-calendanrs.service';
import { ApiConfigurationStepsService } from 'src/app/api-configuration-steps/services/api-configuration-steps.service';
import { ExternalCalendar } from 'src/app/external-event/models/ExternalCalendar';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ConfirmationDialogService } from 'window-lib';
@Component({
  selector: 'app-external-calendars',
  templateUrl: './external-calendars.component.html',
  styleUrls: ['./external-calendars.component.css'],
})
export class ExternalCalendarsComponent implements OnInit {
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  calendarAPIProvider: EventAPIProvider = EventAPIProvider.MICROSOFT;
  calendarConfiguration: any = null;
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
  calendarOptions: CommonCalendar[] = [];
  configurationsOptions: any[] = [];
  selectedCalendar: any;

  isOnlineEventAndPickedCalendarExists: boolean = true;
  pickedCalendar: CommonCalendar;
  generatedLink: string;
  googleAuthUrl: string | null = null;
  isValidClient = true;
  authInProgress = false;

  name;
  description;
  specificCalendar;
  imgPath: string;
  constructor(
    private apiConfigService: ApiConfigurationStepsService,
    private externalCaldendarsService: ExternalCalendanrsService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}

  ngOnInit(): void {
    this.calendarAPIProvider = this.data.provider;
    this.initializeImgPath();
    this.getRelatedProviderConfigurations();
  }
  initializeImgPath() {
    const matchingProvider = this.onlineMeetingTools.find((tool) => tool.value === this.calendarAPIProvider);
    this.imgPath = matchingProvider ? matchingProvider.img : null;
  }

  getRelatedProviderConfigurations() {
    this.externalCaldendarsService.getConfigurationsListPerProvider(this.calendarAPIProvider).subscribe((res) => {
      this.configurationsOptions = res;
    });
  }

  chooseCalendarConfiguration(event) {
    this.calendarConfiguration = event.value;
    if (this.calendarConfiguration.provider == 'MICROSOFT') {
      this.getCalendarsOptionsPerConfiguration();
    } else if (this.calendarConfiguration.provider == 'GOOGLE') {
      this.authorizeGoogleCalendar();
    }
  }
  onCalendarSelectionChange(event) {
    this.selectedCalendar = event.value;
  }

  getCalendarsOptionsPerConfiguration() {
    this.apiConfigService
      .getCalendarsOptionsPerConfiguration(this.calendarConfiguration, this.calendarAPIProvider)
      .subscribe(
        (calendars) => {
          this.calendarOptions = [...calendars];
        },
        (error) => {
          this.calendarOptions = [];
        },
      );
  }

  save() {
    this.calendarConfiguration.externalCalendars.push(this.setPickedCalendarDetails());

    this.externalCaldendarsService.savePickedCalendar(this.calendarConfiguration).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Saved succesfully!',
        'Success',
      );
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }
  setPickedCalendarDetails() {
    let convertedCalendar = ExternalCalendar.toExternalCalendar(
      this.name,
      this.calendarAPIProvider,
      this.selectedCalendar.name,
      this.description,
      this.selectedCalendar.id,
    );
    return convertedCalendar;
  }

  openGoogleAuthWindow(url: string) {
    return window.open(url, '_blank', 'width=600,height=400');
  }
  authorizeGoogleCalendar() {
    this.apiConfigService.authorizeGoogleCalendar(this.calendarConfiguration).subscribe({
      next: (res) => {
        this.googleAuthUrl = res.httpLink;
        const authWindow = this.openGoogleAuthWindow(this.googleAuthUrl);
        this.authInProgress = true;
        const checkWindowClosed = setInterval(() => {
          if (authWindow.closed) {
            clearInterval(checkWindowClosed);
            this.getCalendarsOptionsPerConfiguration();
          }
        }, 1000);
      },
      error: (err) => {},
    });
  }
  checkNameExists(name: string): void {
    this.externalCaldendarsService.checkCalendarNameExists(name).subscribe((exists) => {
      if (exists) {
        this.confirmationDialogService.displayAlertModal('Une calendrier externe dejà existe avec ce nom');
      }
    });
  }
}
