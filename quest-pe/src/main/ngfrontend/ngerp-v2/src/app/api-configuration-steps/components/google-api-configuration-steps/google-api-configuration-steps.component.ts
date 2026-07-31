import { Component, OnInit } from '@angular/core';
import { MenuItem, MessageService } from 'primeng/api';
import { Window, ConfirmationDialogService } from 'window-lib';
import { ApiConfigurationStepsService } from '../../services/api-configuration-steps.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'src/app/utils/models/NotificationStatusEnum';

@Component({
  selector: 'app-google-api-configuration-steps',
  templateUrl: './google-api-configuration-steps.component.html',
  styleUrls: ['./google-api-configuration-steps.component.css'],
})
export class GoogleApiConfigurationStepsComponent extends Window implements OnInit {
  activeIndex: number = 0;
  fileUploaded: boolean = false;
  fileSelected: File;
  clientGoogleCalendarUrl: string;
  clientGoogleRefreshUrl: string;
  clientGoogleDriveUrl: string;
  clientGoogleContact: string;
  steps: MenuItem[] = [
    {
      label: 'Create a project',
    },
    {
      label: 'Enable Calendar API',
    },
    {
      label: 'OAuth Consent Screen',
    },
    {
      label: 'Creating credentials',
    },
    {
      label: 'Publishing',
    },
  ];
  availableConfigs = [
    { value: 'googleCalendar', label: 'Google Calendar Configuration' },
    { value: 'googleDrive', label: 'Google Drive Configuration' },
  ];

  selectedConfigs: string[] = [];
  countdownValue: number = 10;
  isactivationButtonEnabled = false;
  configName: string;
  copiedInput: string | null = null;

  constructor(
    private apiConfigurationService: ApiConfigurationStepsService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
  ) {
    super();
  }

  ngOnInit(): void {
    this.countdownValue = 10;
  }

  nextStep() {
    if (this.activeIndex < this.steps.length - 1) {
      this.activeIndex++;
    }
    if (this.activeIndex == 3) {
      this.apiConfigurationService.getGoogleCalendarsUrl().subscribe((res) => {
        console.log(res);
        this.clientGoogleCalendarUrl = res.clientUrl;
        this.clientGoogleRefreshUrl = res.refreshUrl;
        this.clientGoogleDriveUrl = res.driveUrl;
        this.clientGoogleContact = res.clientContactUrl;
      });
    }
  }

  previousStep() {
    if (this.activeIndex > 0) {
      this.activeIndex--;
    }
  }

  closeWindow() {
    this.dataChangeEvent.emit(true);
    this.closeEvent.emit();
  }

  onFileSelected(event) {
    this.fileSelected = event.target.files[0];
  }

  upload() {
    if (this.fileSelected) {
      this.apiConfigurationService.uploadGoogleCredentialsJSONFile(this.fileSelected).subscribe((res) => {
        this.fileUploaded = true;
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Uploaded succesfully!',
          'Success',
        );
      });
    }
  }
  save() {
    if (this.fileSelected) {
      this.apiConfigurationService.saveGoogleCredentials(this.fileSelected, this.configName).subscribe((res) => {
        this.fileUploaded = true;
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Uploaded succesfully!',
          'Success',
        );
      });
      this.closeEvent.emit();
    }
  }
  checkConfigNameExists(name: string): void {
    this.apiConfigurationService.checkConfigNameExists(name).subscribe((exists) => {
      if (exists) {
        this.confirmationDialogService.displayAlertModal('Un Compte dejà existe avec ce nom');
      }
    });
  }
  copyToClipboard(inputId: string): void {
    const inputElement = document.getElementById(inputId) as HTMLInputElement;
    if (inputElement) {
      inputElement.select();
      document.execCommand('copy');
      this.copiedInput = inputId;

      // Reset "Copied!" message after 2 seconds
      setTimeout(() => {
        this.copiedInput = null;
      }, 2000);
    }
  }
}
