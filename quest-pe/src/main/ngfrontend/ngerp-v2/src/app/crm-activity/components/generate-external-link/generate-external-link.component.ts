import { Component, OnInit } from '@angular/core';
import { EventAPIProvider, WindowDisplayConfiguration } from 'models-lib';
import { ApiConfigurationStepsService } from 'src/app/api-configuration-steps/services/api-configuration-steps.service';
import { ExternalCalendanrsService } from 'src/app/external-calendars/services/external-calendanrs.service';
import { CommonCalendar } from 'src/app/external-event/models/CommonCalendar';
import { GoogleCalendarService } from 'src/app/external-event/services/google-calendar.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-generate-external-link',
  templateUrl: './generate-external-link.component.html',
  styleUrls: ['./generate-external-link.component.css'],
})
export class GenerateExternalLinkComponent extends AuditComponent implements OnInit {
  windowDisplayConfig: WindowDisplayConfiguration;
  calendarAPIProvider: EventAPIProvider = EventAPIProvider.GOOGLE;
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
    {
      label: 'Zoom Meeting',
      value: EventAPIProvider.ZOOM,
      img: 'assets/img/third_party_logos/zoom_logo.png',
    },
  ];
  calendarOptions: CommonCalendar[] = [];
  configurationsOptions: any[] = [];
  isOnlineEventAndPickedCalendarExists: boolean = true;
  pickedCalendar: CommonCalendar;
  generatedLink: string;
  googleAuthUrl: string | null = null;
  isValidClient = true;
  pickedConfiguraiton: any;
  isLoading: boolean = false;
  constructor(
    private externalCaldendarsService: ExternalCalendanrsService,
    private sharedAuditService: SharedAuditService,
    private googleCalendarService: GoogleCalendarService,
    private apiConfigService: ApiConfigurationStepsService,
  ) {
    super(sharedAuditService);
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngOnInit(): void {
    this.getConfigurationsOptionsList();
  }

  chooseConfiguration(event) {
    this.pickedConfiguraiton = event.value;
    if (this.pickedConfiguraiton.provider == EventAPIProvider.GOOGLE) {
      this.authorizeGoogleCalendar();
    }
  }

  cancel() {
    this.closeEvent.emit();
  }
  save() {
    this.getConfigurationsPrimaryCalendar();
  }

  getConfigurationsOptionsList() {
    this.externalCaldendarsService.getConfigurationsOptionsList().subscribe((res) => {
      this.convertConfigurationListOptionToDropdownItemsList(res);
    });
  }
  convertConfigurationListOptionToDropdownItemsList(res) {
    this.configurationsOptions = res.map((config) => {
      const tool = this.onlineMeetingTools.find((tool) => tool.value === config.provider);
      return {
        label: config.name,
        value: config,
        img: tool ? tool.img : null,
      };
    });
    if (this.configurationsOptions.length == 1) {
      this.pickedConfiguraiton = this.configurationsOptions[0]?.value;
      if (this.pickedConfiguraiton.provider == EventAPIProvider.GOOGLE) {
        this.authorizeGoogleCalendar();
      }
    }
  }
  getConfigurationsPrimaryCalendar() {
    this.isLoading = true;
    this.googleCalendarService
      .getConfigurationsPrimaryCalendar(this.pickedConfiguraiton, null)
      .subscribe((res: CommonCalendar) => {
        this.pickedConfiguraiton.primaryCalendar = res;
        this.generateExternalLink();
      });
  }
  generateExternalLink() {
    this.googleCalendarService.generateGoogleMeetLink(this.pickedConfiguraiton).subscribe((res) => {
      this.generatedLink = res?.meetLink;
      let data = {
        generatedLink: this.generatedLink,
        calendarAPIProvider: this.calendarAPIProvider,
        pickedCalendar: this.pickedCalendar,
      };
      this.dataChangeEvent.emit(data);
      this.closeEvent.emit();
    });
  }
  openGoogleAuthWindow(url: string): void {
    window.open(url, '_blank', 'width=600,height=400');
  }
  authorizeGoogleCalendar() {
    this.apiConfigService.authorizeGoogleCalendar(this.pickedConfiguraiton).subscribe({
      next: (res) => {
        this.googleAuthUrl = res.httpLink;
        this.openGoogleAuthWindow(this.googleAuthUrl);
      },
      error: (err) => {},
    });
  }

  checkValidGoogleClient() {
    this.googleCalendarService.checkValidGoogleClient().subscribe((res) => {
      this.isValidClient = res?.validClient;
      if (!this.isValidClient) {
        this.authorizeGoogleCalendar();
      }
    });
  }
}
