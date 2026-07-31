import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { EventAPIProvider, NotificationStatusEnum } from 'models-lib';
import { ApiConfigurationStepsService } from 'src/app/api-configuration-steps/services/api-configuration-steps.service';
import { CommonCalendar } from 'src/app/external-event/models/CommonCalendar';
import { ExternalCalendar } from 'src/app/external-event/models/ExternalCalendar';
import { ExternalCalendanrsService } from '../../services/external-calendanrs.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ConfirmationDialogService } from 'window-lib';

@Component({
  selector: 'app-edit-external-calendar',
  templateUrl: './edit-external-calendar.component.html',
  styleUrls: ['./edit-external-calendar.component.css'],
})
export class EditExternalCalendarComponent implements OnInit {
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
    this.selectedCalendar = this.data.externalCalendar;
    this.calendarConfiguration = this.data.externalCalendar.thirdPartyConfiguration;
    this.configurationsOptions.push(this.calendarConfiguration);
  }
  initializeImgPath() {
    const matchingProvider = this.onlineMeetingTools.find((tool) => tool.value === this.calendarAPIProvider);
    this.imgPath = matchingProvider ? matchingProvider.img : null;
  }

  save() {
    this.externalCaldendarsService.updatePickedCalendar(this.selectedCalendar).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Saved succesfully!',
        'Success',
      );
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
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
